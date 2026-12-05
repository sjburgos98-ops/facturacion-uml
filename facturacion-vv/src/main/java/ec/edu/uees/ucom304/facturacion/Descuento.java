package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Descuento {
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final BigDecimal porcentaje;
    private final String motivo;
    private final Usuario aplicadoPor;
    private final Usuario autorizadoPor;
    private final LocalDateTime fechaRegistro;

    Descuento(BigDecimal porcentaje, String motivo, Usuario aplicadoPor, Usuario autorizadoPor) {
        this.porcentaje = porcentaje;
        this.motivo = motivo;
        this.aplicadoPor = aplicadoPor;
        this.autorizadoPor = autorizadoPor;
        this.fechaRegistro = LocalDateTime.now();
    }

    public BigDecimal getPorcentaje() { return porcentaje; }
    public String getMotivo() { return motivo; }
    public Usuario getAplicadoPor() { return aplicadoPor; }
    public Usuario getAutorizadoPor() { return autorizadoPor; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }

    public BigDecimal calcularMonto(BigDecimal subtotal) {
        return subtotal.multiply(porcentaje).divide(CIEN, 2, RoundingMode.HALF_UP);
    }
}
