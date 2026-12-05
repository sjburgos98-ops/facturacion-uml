package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;

public class DescuentoRequiereAutorizacionException extends RuntimeException {
    public DescuentoRequiereAutorizacionException(BigDecimal porcentaje, BigDecimal limite) {
        super("El descuento de " + porcentaje.toPlainString() + " % supera el límite de "
                + limite.toPlainString() + " % y requiere autorización del gerente");
    }
}
