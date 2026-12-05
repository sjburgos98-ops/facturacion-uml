package ec.edu.uees.ucom304.facturacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class PoliticaDescuento {
    private final BigDecimal porcentajeLimite;
    private final LocalDateTime vigenteDesde;

    public PoliticaDescuento(BigDecimal porcentajeLimite, LocalDateTime vigenteDesde) {
        this.porcentajeLimite = Objects.requireNonNull(porcentajeLimite);
        this.vigenteDesde = Objects.requireNonNull(vigenteDesde);
    }

    public BigDecimal getPorcentajeLimite() { return porcentajeLimite; }
    public LocalDateTime getVigenteDesde() { return vigenteDesde; }

    /** RN04: hasta el límite lo aplica el vendedor; por encima necesita al gerente. */
    public boolean permite(BigDecimal porcentaje) {
        return porcentaje.compareTo(porcentajeLimite) <= 0;
    }
}
