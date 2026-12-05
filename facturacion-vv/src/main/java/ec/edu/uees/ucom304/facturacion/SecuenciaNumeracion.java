package ec.edu.uees.ucom304.facturacion;

public class SecuenciaNumeracion {
    private final String establecimiento;
    private final String puntoEmision;
    private long ultimoSecuencial;

    public SecuenciaNumeracion(String establecimiento, String puntoEmision, long ultimoSecuencial) {
        this.establecimiento = establecimiento;
        this.puntoEmision = puntoEmision;
        this.ultimoSecuencial = ultimoSecuencial;
    }

    public long getUltimoSecuencial() { return ultimoSecuencial; }

    /** RN03: el número no se repite. */
    public synchronized String siguienteNumero() {
        ultimoSecuencial++;
        return String.format("%s-%s-%09d", establecimiento, puntoEmision, ultimoSecuencial);
    }
}
