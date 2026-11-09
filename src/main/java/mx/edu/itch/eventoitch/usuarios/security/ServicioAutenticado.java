package mx.edu.itch.eventoitch.usuarios.security;

/**
 * Identidad de un microservicio que llama a los endpoints internos con un token de servicio.
 *
 * @param nombre nombre del servicio que emitió la llamada (claim {@code sub}), por ejemplo {@code ms-autenticacion}
 */
public record ServicioAutenticado(String nombre) implements IdentidadToken {

    public static final String ROL = "SERVICIO";

    @Override
    public String autoridad() {
        return "ROLE_" + ROL;
    }
}
