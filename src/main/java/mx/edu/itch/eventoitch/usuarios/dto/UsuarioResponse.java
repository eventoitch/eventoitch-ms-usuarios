package mx.edu.itch.eventoitch.usuarios.dto;

import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;

public record UsuarioResponse(
        Long id,
        String nombre,
        String apellidos,
        String numeroControl,
        String email,
        String telefono,
        String fotografia,
        TipoUsuario tipoUsuario,
        int estado
) {
}
