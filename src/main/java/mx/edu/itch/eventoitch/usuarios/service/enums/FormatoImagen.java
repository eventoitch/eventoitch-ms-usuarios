package mx.edu.itch.eventoitch.usuarios.service.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos de imagen aceptados. El formato se reconoce por los primeros bytes del archivo y no por el
 * nombre o el header del cliente, para no aceptar archivos disfrazados de imagen.
 */
public enum FormatoImagen {
    PNG(".png", new byte[]{(byte) 0x89, 'P', 'N', 'G'}),
    JPEG(".jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    private final String extension;
    private final byte[] firma;

    FormatoImagen(String extension, byte[] firma) {
        this.extension = extension;
        this.firma = firma;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<FormatoImagen> detectar(byte[] contenido) {
        return Arrays.stream(values()).filter(formato -> formato.coincideCon(contenido)).findFirst();
    }

    private boolean coincideCon(byte[] contenido) {
        return contenido.length >= firma.length
                && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }
}
