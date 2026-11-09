package mx.edu.itch.eventoitch.usuarios.service;

import mx.edu.itch.eventoitch.usuarios.dto.PerfilUpdateRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioFiltro;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Administración de usuarios con borrado lógico: eliminar pone el estado en 0 y registrar de nuevo un
 * usuario inactivo lo reactiva, como pide el documento del proyecto.
 */
public interface UsuarioService {

    /**
     * Crea un usuario o reactiva el usuario inactivo que tenga el mismo email o número de control,
     * reemplazando sus datos por los recibidos.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de
     *         control pertenecen a un usuario activo, o a dos usuarios distintos
     */
    UsuarioResponse crear(UsuarioRequest request);

    /**
     * Lista los usuarios activos que cumplen todos los filtros presentes; sin filtros, todos los activos.
     */
    Page<UsuarioResponse> listar(UsuarioFiltro filtro, Pageable pageable);

    /**
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe un
     *         usuario activo con ese id
     */
    UsuarioResponse obtener(Long id);

    /**
     * Reemplaza todos los datos editables de un usuario activo.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de
     *         control ya los usa otro usuario
     */
    UsuarioResponse reemplazar(Long id, UsuarioRequest request);

    /**
     * Aplica los cambios que un usuario puede hacer sobre su propio perfil.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     */
    UsuarioResponse actualizarPerfil(Long id, PerfilUpdateRequest request);

    /**
     * Borrado lógico: el usuario pasa a estado 0 y deja de mostrarse.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     */
    void eliminar(Long id);
}
