package mx.edu.itch.eventoitch.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;

/**
 * Datos completos de un usuario, usados al crearlo o reemplazarlo.
 */
public record UsuarioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 150) String apellidos,
        @NotBlank @Size(max = 20) String numeroControl,
        @NotBlank @Email @Size(max = 150) String email,
        @Pattern(regexp = "\\d{10}", message = "debe tener 10 dígitos") String telefono,
        @NotNull TipoUsuario tipoUsuario
) {
}
