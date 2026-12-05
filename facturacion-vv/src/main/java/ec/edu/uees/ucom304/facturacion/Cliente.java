package ec.edu.uees.ucom304.facturacion;

import java.util.Objects;

public class Cliente {
    private final String identificacion;
    private final String nombre;

    public Cliente(String identificacion, String nombre) {
        this.identificacion = Objects.requireNonNull(identificacion);
        this.nombre = Objects.requireNonNull(nombre);
    }

    public String getIdentificacion() { return identificacion; }
    public String getNombre() { return nombre; }
}
