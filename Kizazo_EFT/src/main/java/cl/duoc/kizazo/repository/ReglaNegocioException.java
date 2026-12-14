package cl.duoc.kizazo.repository;

/**
 * Se lanza cuando una operación no cumple una regla de negocio del taller
 * (cupos, horarios, registros asociados, etc.).
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
