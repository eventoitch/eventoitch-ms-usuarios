package mx.edu.itch.eventoitch.usuarios.service;

import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Sube y sirve la fotografía de un usuario.
 */
public interface FotografiaUsuarioService {

    /**
     * Guarda una nueva fotografía para el usuario y elimina la anterior.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe un
     *         usuario activo con ese id
     * @throws mx.edu.itch.eventoitch.usuarios.exception.FotografiaInvalidaException si el archivo está
     *         vacío o no es PNG ni JPEG
     */
    UsuarioResponse actualizar(Long usuarioId, MultipartFile archivo);

    /**
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si el usuario no
     *         existe, no está activo o no tiene fotografía
     */
    Resource obtener(Long usuarioId);
}
