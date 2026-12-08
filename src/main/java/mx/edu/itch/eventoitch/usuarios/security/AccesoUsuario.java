package mx.edu.itch.eventoitch.usuarios.security;

import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Reglas de autorización sobre un usuario concreto, usadas desde {@code @PreAuthorize}.
 */
@Component("accesoUsuario")
public class AccesoUsuario {

    /**
     * Permite el acceso al administrador y al propio usuario.
     *
     * @param autenticacion autenticación de la petición en curso
     * @param usuarioId     id del usuario al que se quiere acceder
     * @return {@code true} si quien pide es ADMINISTRADOR o es el mismo usuario
     */
    public boolean esAdminOPropietario(Authentication autenticacion, Long usuarioId) {
        if (!(autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            return false;
        }
        return usuario.rol() == TipoUsuario.ADMINISTRADOR || usuario.usuarioId().equals(usuarioId);
    }

    /**
     * Solo lectura: además del administrador y el propio usuario, permite al organizador. No usar en escrituras.
     *
     * @param autenticacion autenticación de la petición en curso
     * @param usuarioId     id del usuario que se quiere consultar
     * @return {@code true} si quien pide puede consultar al usuario
     */
    public boolean puedeConsultar(Authentication autenticacion, Long usuarioId) {
        return esAdminOPropietario(autenticacion, usuarioId)
                || autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario
                && usuario.rol() == TipoUsuario.ORGANIZADOR;
    }
}
