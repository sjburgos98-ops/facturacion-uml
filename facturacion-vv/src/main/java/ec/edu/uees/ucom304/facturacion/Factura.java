package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Factura {
    private final Usuario emisor;
    private Cliente cliente;
    private final List<LineaFactura> lineas = new ArrayList<>();
    private Descuento descuento;
    private Descuento descuentoPendiente;
    private String numero;
    private LocalDateTime fechaEmision;
    private EstadoFactura estado = EstadoFactura.BORRADOR;
    private BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
    private BigDecimal montoDescuento = BigDecimal.ZERO.setScale(2);
    private BigDecimal total = BigDecimal.ZERO.setScale(2);

    public Factura(Usuario emisor) {
        this.emisor = Objects.requireNonNull(emisor);
    }

    public void asignarCliente(Cliente cliente) {
        exigirBorrador();
        this.cliente = Objects.requireNonNull(cliente);
    }

    public void agregarLinea(Producto producto, int cantidad) {
        exigirBorrador();
        lineas.add(new LineaFactura(producto, cantidad));
        calcularTotales();
    }

    public void calcularTotales() {
        subtotal = lineas.stream()
                .map(LineaFactura::calcularImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2);
        montoDescuento = descuento == null ? BigDecimal.ZERO.setScale(2) : descuento.calcularMonto(subtotal);
        total = subtotal.subtract(montoDescuento);
    }

    public void aplicarDescuento(BigDecimal porcentaje, String motivo, Usuario aplicadoPor, Usuario autorizadoPor) {
        exigirBorrador();
        this.descuento = new Descuento(porcentaje, motivo, aplicadoPor, autorizadoPor);
        this.descuentoPendiente = null;
        calcularTotales();
    }

    /** DEF-01: el descuento sobre el límite queda pendiente y bloquea la emisión hasta que el gerente decida. */
    public void registrarDescuentoPendiente(BigDecimal porcentaje, String motivo, Usuario aplicadoPor) {
        exigirBorrador();
        this.descuentoPendiente = new Descuento(porcentaje, motivo, aplicadoPor, null);
    }

    public boolean tieneDescuentoPendiente() {
        return descuentoPendiente != null;
    }

    public Descuento getDescuentoPendiente() { return descuentoPendiente; }

    public void quitarDescuento() {
        exigirBorrador();
        this.descuento = null;
        this.descuentoPendiente = null;
        calcularTotales();
    }

    public boolean puedeEmitirse() {
        return estado == EstadoFactura.BORRADOR && cliente != null && !lineas.isEmpty()
                && descuentoPendiente == null;
    }

    public void emitir(String numero, LocalDateTime fecha) {
        if (!puedeEmitirse()) {
            throw new IllegalStateException("La factura no cumple las condiciones para emitirse");
        }
        this.numero = numero;
        this.fechaEmision = fecha;
        this.estado = EstadoFactura.EMITIDA;
    }

    public boolean estaEmitida() { return estado == EstadoFactura.EMITIDA; }

    private void exigirBorrador() {
        if (estado != EstadoFactura.BORRADOR) {
            throw new IllegalStateException("La factura ya no está en borrador");
        }
    }

    public Usuario getEmisor() { return emisor; }
    public Cliente getCliente() { return cliente; }
    public List<LineaFactura> getLineas() { return Collections.unmodifiableList(lineas); }
    public Descuento getDescuento() { return descuento; }
    public String getNumero() { return numero; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public EstadoFactura getEstado() { return estado; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getMontoDescuento() { return montoDescuento; }
    public BigDecimal getTotal() { return total; }
}
