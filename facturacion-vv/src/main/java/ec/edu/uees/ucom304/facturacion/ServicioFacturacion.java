package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/** Coordina CU01 Emitir factura y su extensión CU04 Autorizar descuento (SEQ01). */
public class ServicioFacturacion {
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final PoliticaDescuento politica;
    private final SecuenciaNumeracion secuencia;
    private final FacturaRepository facturas;
    private final Clock reloj;

    public ServicioFacturacion(PoliticaDescuento politica, SecuenciaNumeracion secuencia,
                               FacturaRepository facturas, Clock reloj) {
        this.politica = politica;
        this.secuencia = secuencia;
        this.facturas = facturas;
        this.reloj = reloj;
    }

    public Factura iniciarFactura(Usuario vendedor) {
        return new Factura(vendedor);
    }

    public void asignarCliente(Factura factura, Cliente cliente) {
        factura.asignarCliente(cliente);
    }

    public void agregarProducto(Factura factura, Producto producto, int cantidad) {
        if (!producto.tienePrecioVigente()) {
            throw new IllegalArgumentException("Producto sin precio vigente: " + producto.getCodigo());
        }
        factura.agregarLinea(producto, cantidad);
    }

    /** SEQ01 mensajes 16 a 19: hasta el límite se aplica; por encima se bloquea y se pide al gerente. */
    public void aplicarDescuento(Factura factura, BigDecimal porcentaje, String motivo) {
        validarDescuento(porcentaje, motivo);
        if (!politica.permite(porcentaje)) {
            factura.registrarDescuentoPendiente(porcentaje, motivo, factura.getEmisor());
            throw new DescuentoRequiereAutorizacionException(porcentaje, politica.getPorcentajeLimite());
        }
        factura.aplicarDescuento(porcentaje, motivo, factura.getEmisor(), null);
    }

    /** SEQ01 mensajes 20 a 24: el gerente autoriza el descuento que quedó pendiente. */
    public void autorizarDescuento(Factura factura, Usuario gerente) {
        if (!factura.tieneDescuentoPendiente()) {
            throw new IllegalStateException("No hay un descuento pendiente de autorización");
        }
        if (!gerente.tieneRol(Rol.GERENTE)) {
            throw new AutorizacionNoPermitidaException(gerente.getNombreUsuario());
        }
        Descuento pendiente = factura.getDescuentoPendiente();
        factura.aplicarDescuento(pendiente.getPorcentaje(), pendiente.getMotivo(), pendiente.getAplicadoPor(), gerente);
    }

    /** SEQ01 mensajes 27 a 32. */
    public String emitirFactura(Factura factura) {
        if (!factura.puedeEmitirse()) {
            throw new IllegalStateException("La factura no puede emitirse todavía");
        }
        String numero = secuencia.siguienteNumero();
        factura.emitir(numero, LocalDateTime.now(reloj));
        facturas.save(factura);
        return numero;
    }

    private static void validarDescuento(BigDecimal porcentaje, String motivo) {
        Objects.requireNonNull(porcentaje, "porcentaje");
        if (porcentaje.signum() <= 0 || porcentaje.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException("El porcentaje debe ser mayor que 0 y como máximo 100");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El descuento necesita un motivo (RF08)");
        }
    }
}
