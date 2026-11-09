package mx.edu.itch.eventoitch.usuarios.exception;

/**
 * El recurso choca con otro ya existente, por ejemplo un email o número de control duplicado.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
