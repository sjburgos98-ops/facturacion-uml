package ec.edu.uees.ucom304.facturacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RF07 / RF08 - Descuento sobre el límite con autorización del gerente (CU01 + CU04)")
class ServicioFacturacionDescuentoTest {

    private SecuenciaNumeracion secuencia;
    private InMemoryFacturaRepository repositorio;
    private ServicioFacturacion servicio;
    private Usuario vendedor;
    private Usuario gerente;
    private Factura factura;

    @BeforeEach
    void prepararVentaDe100() {
        PoliticaDescuento politica = new PoliticaDescuento(new BigDecimal("10"), LocalDateTime.of(2026, 1, 1, 0, 0));
        secuencia = new SecuenciaNumeracion("001", "001", 123);
        repositorio = new InMemoryFacturaRepository();
        Clock reloj = Clock.fixed(Instant.parse("2026-12-07T15:00:00Z"), ZoneId.of("America/Guayaquil"));
        servicio = new ServicioFacturacion(politica, secuencia, repositorio, reloj);

        vendedor = new Usuario("mperez", "María Pérez", Rol.VENDEDOR);
        gerente = new Usuario("jgarcia", "Jorge García", Rol.GERENTE);

        // Venta base: subtotal 100.00 (2 x 30.00 + 1 x 40.00)
        factura = servicio.iniciarFactura(vendedor);
        servicio.asignarCliente(factura, new Cliente("0912345678", "Comercial Andrade"));
        servicio.agregarProducto(factura, new Producto("P-001", "Resma de papel A4", new BigDecimal("30.00"), true), 2);
        servicio.agregarProducto(factura, new Producto("P-002", "Tóner negro", new BigDecimal("40.00"), true), 1);
    }

    @Test
    @DisplayName("CP-01 (CA-01) 10 % con motivo se emite y guarda porcentaje, motivo y vendedor")
    void cp01_descuento_en_el_limite_se_emite() {
        // Act
        servicio.aplicarDescuento(factura, new BigDecimal("10"), "Cliente frecuente");
        String numero = servicio.emitirFactura(factura);

        // Assert
        Descuento d = factura.getDescuento();
        assertAll(
                () -> assertEquals("001-001-000000124", numero),
                () -> assertEquals(EstadoFactura.EMITIDA, factura.getEstado()),
                () -> assertEquals(0, new BigDecimal("10").compareTo(d.getPorcentaje())),
                () -> assertEquals("Cliente frecuente", d.getMotivo()),
                () -> assertSame(vendedor, d.getAplicadoPor()),
                () -> assertNull(d.getAutorizadoPor()),
                () -> assertEquals(new BigDecimal("90.00"), factura.getTotal())
        );
    }

    @Test
    @DisplayName("CP-02 (CA-02) 15 % sin gerente: se bloquea y la factura no se emite")
    void cp02_descuento_sobre_limite_sin_gerente_no_se_emite() {
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));

        // El vendedor confirma la emisión igual: no debe salir la factura ni consumirse número
        assertThrows(IllegalStateException.class, () -> servicio.emitirFactura(factura));
        assertAll(
                () -> assertEquals(EstadoFactura.BORRADOR, factura.getEstado()),
                () -> assertNull(factura.getNumero()),
                () -> assertEquals(123, secuencia.getUltimoSecuencial()),
                () -> assertEquals(0, repositorio.count())
        );
    }

    @Test
    @DisplayName("CP-04a (CA-04) el vendedor no puede autorizar su propio descuento")
    void cp04a_vendedor_no_puede_autorizar() {
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));

        assertThrows(AutorizacionNoPermitidaException.class,
                () -> servicio.autorizarDescuento(factura, vendedor));
        assertNull(factura.getDescuento());
    }

    @Test
    @DisplayName("CP-04b (CA-04) un gerente desactivado no puede autorizar")
    void cp04b_gerente_desactivado_no_puede_autorizar() {
        gerente.desactivar();
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));

        assertThrows(AutorizacionNoPermitidaException.class,
                () -> servicio.autorizarDescuento(factura, gerente));
        assertNull(factura.getDescuento());
    }

    @Test
    @DisplayName("CP-05 (CA-03) el gerente autoriza 15 %: se emite y el autorizador es el gerente")
    void cp05_gerente_autoriza_y_se_emite() {
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));

        servicio.autorizarDescuento(factura, gerente);
        servicio.emitirFactura(factura);

        Descuento d = factura.getDescuento();
        assertAll(
                () -> assertEquals(EstadoFactura.EMITIDA, factura.getEstado()),
                () -> assertSame(vendedor, d.getAplicadoPor()),
                () -> assertSame(gerente, d.getAutorizadoPor()),
                () -> assertEquals(new BigDecimal("15.00"), factura.getMontoDescuento()),
                () -> assertEquals(new BigDecimal("85.00"), factura.getTotal())
        );
    }

    @Test
    @DisplayName("CP-06 (CA-02/CA-03) si sube el porcentaje después de autorizar, vuelve a bloquearse")
    void cp06_subir_porcentaje_despues_de_autorizar_exige_nueva_autorizacion() {
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));
        servicio.autorizarDescuento(factura, gerente);

        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("25"), "Compra por volumen"));

        assertThrows(IllegalStateException.class, () -> servicio.emitirFactura(factura));
        assertEquals(EstadoFactura.BORRADOR, factura.getEstado());
    }

    @ParameterizedTest(name = "CP-07 [{index}] motivo = \"{0}\"")
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("CP-07 (RF08) un descuento sin motivo se rechaza")
    void cp07_descuento_sin_motivo_se_rechaza(String motivo) {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("5"), motivo));
        assertNull(factura.getDescuento());
    }

    @ParameterizedTest(name = "CP-08 [{index}] porcentaje = {0}")
    @ValueSource(strings = {"0", "-5", "100.01"})
    @DisplayName("CP-08 porcentajes fuera de rango se rechazan")
    void cp08_porcentaje_fuera_de_rango(String porcentaje) {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal(porcentaje), "Prueba"));
    }

    @ParameterizedTest(name = "CP-09 [{index}] {0} % sobre {1} -> descuento {2}, total {3}")
    @CsvSource({
            "10, 100.00, 10.00, 90.00",
            "10, 10.05,  1.01,  9.04",
            "7.5, 33.33, 2.50,  30.83"
    })
    @DisplayName("CP-09 (RF04/RF08) monto del descuento y total redondeados a 2 decimales")
    void cp09_calculo_del_monto(String porcentaje, String precio, String montoEsperado, String totalEsperado) {
        Factura f = servicio.iniciarFactura(vendedor);
        servicio.asignarCliente(f, new Cliente("0911111111", "Cliente de prueba"));
        servicio.agregarProducto(f, new Producto("P-100", "Artículo", new BigDecimal(precio), true), 1);

        servicio.aplicarDescuento(f, new BigDecimal(porcentaje), "Promoción");

        assertAll(
                () -> assertEquals(new BigDecimal(montoEsperado), f.getMontoDescuento()),
                () -> assertEquals(new BigDecimal(totalEsperado), f.getTotal())
        );
    }

    @Test
    @DisplayName("CP-10 (regresión DEF-01, CU04 E2) tras el bloqueo, bajar a 10 % permite emitir sin gerente")
    void cp10_bajar_al_limite_despues_del_bloqueo_permite_emitir() {
        assertThrows(DescuentoRequiereAutorizacionException.class,
                () -> servicio.aplicarDescuento(factura, new BigDecimal("15"), "Compra por volumen"));

        servicio.aplicarDescuento(factura, new BigDecimal("10"), "Compra por volumen");
        String numero = servicio.emitirFactura(factura);

        assertAll(
                () -> assertEquals("001-001-000000124", numero),
                () -> assertFalse(factura.tieneDescuentoPendiente()),
                () -> assertNull(factura.getDescuento().getAutorizadoPor()),
                () -> assertEquals(new BigDecimal("90.00"), factura.getTotal())
        );
    }
}
