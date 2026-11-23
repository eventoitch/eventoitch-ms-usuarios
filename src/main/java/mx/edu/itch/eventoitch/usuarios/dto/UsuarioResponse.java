package mx.edu.itch.eventoitch.usuarios.dto;

import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;

import java.time.Instant;

/**
 * @param fechaBaja momento de la última baja; {@code null} si nunca se ha dado de baja
 */
public record UsuarioResponse(
        Long id,
        String nombre,
        String apellidos,
        String numeroControl,
        String email,
        String telefono,
        String fotografia,
        TipoUsuario tipoUsuario,
        int estado,
        Instant fechaBaja
) {
}
