package ec.edu.uees.ucom304.facturacion;

public class AutorizacionNoPermitidaException extends RuntimeException {
    public AutorizacionNoPermitidaException(String nombreUsuario) {
        super("El usuario " + nombreUsuario + " no puede autorizar descuentos");
    }
}
