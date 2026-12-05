package ec.edu.uees.ucom304.facturacion;

import java.util.Objects;

public class Usuario {
    private final String nombreUsuario;
    private final String nombre;
    private final Rol rol;
    private boolean activo;

    public Usuario(String nombreUsuario, String nombre, Rol rol) {
        this.nombreUsuario = Objects.requireNonNull(nombreUsuario);
        this.nombre = Objects.requireNonNull(nombre);
        this.rol = Objects.requireNonNull(rol);
        this.activo = true;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }

    /** DEF-02: un usuario desactivado ya no actúa con su rol (RF12, RNF03). */
    public boolean tieneRol(Rol rolBuscado) {
        return activo && rol == rolBuscado;
    }

    public void desactivar() {
        this.activo = false;
    }
}
