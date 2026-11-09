package mx.edu.itch.eventoitch.usuarios.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Guarda, lee y elimina fotografías en la carpeta {@code file.upload.dir} del servidor. Cada archivo se
 * nombra con un UUID más la extensión del formato detectado; ese nombre es lo único que va a la base de datos.
 */
public interface FotografiaStorageService {

    /**
     * @return el nombre del archivo guardado, por ejemplo {@code <uuid>.png}
     * @throws mx.edu.itch.eventoitch.usuarios.exception.FotografiaInvalidaException si el archivo está vacío
     *                                                                             o no es PNG ni JPEG
     * @throws mx.edu.itch.eventoitch.usuarios.exception.AlmacenamientoException     si no se pudo escribir
     */
    String guardar(MultipartFile archivo);

    /**
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si el archivo no existe
     */
    Resource cargar(String nombreArchivo);

    /**
     * Elimina el archivo si existe; un nombre vacío o un archivo ausente no son error.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.AlmacenamientoException si no se pudo eliminar
     */
    void eliminar(String nombreArchivo);
}
