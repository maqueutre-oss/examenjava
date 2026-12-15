package cl.duoc.brumaaustral.exception;

/**
 * Se lanza cuando un dato ingresado no cumple una regla de validación.
 * El mensaje siempre indica qué debe corregir el usuario.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
