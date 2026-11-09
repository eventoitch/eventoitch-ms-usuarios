package mx.edu.itch.eventoitch.usuarios.exception;

/**
 * Fallo de entrada/salida al leer o escribir archivos en el almacenamiento del servidor.
 */
public class AlmacenamientoException extends RuntimeException {

    public AlmacenamientoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
