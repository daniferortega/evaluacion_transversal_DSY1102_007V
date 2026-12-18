package cl.duoc.kizazo.dao;

/*
 * Clase que extiende de Exeption -> para dar mensajes de errores personalizados
 *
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
