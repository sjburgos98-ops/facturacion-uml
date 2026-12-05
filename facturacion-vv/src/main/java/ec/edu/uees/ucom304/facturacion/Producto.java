package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.util.Objects;

public class Producto {
    private final String codigo;
    private final String descripcion;
    private final BigDecimal precioVigente;
    private final boolean habilitado;

    public Producto(String codigo, String descripcion, BigDecimal precioVigente, boolean habilitado) {
        this.codigo = Objects.requireNonNull(codigo);
        this.descripcion = Objects.requireNonNull(descripcion);
        this.precioVigente = precioVigente;
        this.habilitado = habilitado;
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecioVigente() { return precioVigente; }

    public boolean tienePrecioVigente() {
        return habilitado && precioVigente != null && precioVigente.signum() > 0;
    }
}
