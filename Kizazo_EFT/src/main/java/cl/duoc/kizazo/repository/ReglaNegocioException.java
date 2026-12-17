package cl.duoc.kizazo.repository;

/*
 * Esta clase corresponde al error que se lanza cuando una regla no es cumplida en el Repository
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
