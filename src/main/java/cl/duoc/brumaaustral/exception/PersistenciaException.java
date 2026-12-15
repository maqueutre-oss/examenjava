package cl.duoc.brumaaustral.exception;

/**
 * Envuelve los errores de acceso a datos (por ejemplo SQLException) para que
 * las capas superiores no dependan de JDBC.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
