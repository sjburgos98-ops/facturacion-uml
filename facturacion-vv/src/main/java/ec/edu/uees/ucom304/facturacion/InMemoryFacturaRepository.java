package ec.edu.uees.ucom304.facturacion;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryFacturaRepository implements FacturaRepository {
    private final Map<String, Factura> data = new HashMap<>();

    @Override
    public Factura save(Factura factura) {
        data.put(factura.getNumero(), factura);
        return factura;
    }

    @Override
    public Optional<Factura> findByNumero(String numero) {
        return Optional.ofNullable(data.get(numero));
    }

    @Override
    public int count() {
        return data.size();
    }
}
