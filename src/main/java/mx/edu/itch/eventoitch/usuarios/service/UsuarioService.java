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
     * Alta por autorregistro: a diferencia de {@link #crear}, nunca reactiva a un usuario dado de baja,
     * porque dar de alta de nuevo es decisión del administrador.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de
     *         control ya pertenecen a un usuario, activo o dado de baja
     */
    UsuarioResponse registrar(UsuarioRequest request);

    /**
     * Lista los usuarios que cumplen todos los filtros presentes; sin filtro de estado, solo los activos.
     */
    Page<UsuarioResponse> listar(UsuarioFiltro filtro, Pageable pageable);

    /**
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe un
     *         usuario activo con ese id
     */
    UsuarioResponse obtener(Long id);

    /**
     * Busca un usuario activo por email, sin distinguir mayúsculas ni espacios al inicio y al final.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe un
     *         usuario activo con ese email
     */
    UsuarioResponse obtenerPorEmail(String email);

    /**
     * Reemplaza todos los datos editables de un usuario activo. Quien lo pide ({@code solicitanteId}) no
     * puede quitarse a sí mismo el rol de administrador: si es el único, nadie podría administrar.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de
     *         control ya los usa otro usuario, o si el administrador intenta quitarse su propio rol
     */
    UsuarioResponse reemplazar(Long id, UsuarioRequest request, Long solicitanteId);

    /**
     * Aplica los cambios que un usuario puede hacer sobre su propio perfil.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     */
    UsuarioResponse actualizarPerfil(Long id, PerfilUpdateRequest request);

    /**
     * Borrado lógico: el usuario pasa a estado 0 y deja de mostrarse. Nadie puede darse de baja a sí
     * mismo ({@code solicitanteId}).
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el usuario es quien lo pide
     */
    void eliminar(Long id, Long solicitanteId);

    /**
     * Da de alta de nuevo a un usuario dado de baja (estado 1), conservando sus datos.
     *
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si ya está activo
     */
    UsuarioResponse reactivar(Long id);
}
