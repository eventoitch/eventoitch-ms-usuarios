package mx.edu.itch.eventoitch.usuarios.security;

import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;

/**
 * Identidad extraída de un access token válido. Es el principal de la autenticación en curso.
 *
 * @param usuarioId id del usuario en ms-usuarios (claim {@code usuarioId})
 * @param username  identificador de login (claim {@code sub})
 * @param rol       rol del usuario (claim {@code rol})
 */
public record UsuarioAutenticado(Long usuarioId, String username, TipoUsuario rol) implements IdentidadToken {

    @Override
    public String autoridad() {
        return "ROLE_" + rol.name();
    }
}
