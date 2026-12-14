package cl.duoc.kizazo.dao;

/**
 * Excepción de la capa de acceso a datos. Envuelve los errores de JDBC
 * con un mensaje claro para mostrar en la interfaz.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
