package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LineaFactura {
    private final Producto producto;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    LineaFactura(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        this.producto = producto;
        this.cantidad = cantidad;
        // RN02: el precio se copia al crear la línea y no cambia después
        this.precioUnitario = producto.getPrecioVigente();
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }

    public BigDecimal calcularImporte() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }
}
