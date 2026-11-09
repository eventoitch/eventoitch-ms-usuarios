package mx.edu.itch.eventoitch.usuarios.security;

/**
 * Identidad contenida en un token válido: un usuario (access token) o un servicio interno (token de servicio).
 */
public sealed interface IdentidadToken permits UsuarioAutenticado, ServicioAutenticado {

    /**
     * @return la autoridad de Spring Security que otorga esta identidad, por ejemplo {@code ROLE_ESTUDIANTE}
     */
    String autoridad();
}
