package ec.edu.uees.ucom304.facturacion;

import java.util.Optional;

public interface FacturaRepository {
    Factura save(Factura factura);
    Optional<Factura> findByNumero(String numero);
    int count();
}
