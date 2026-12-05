package mx.edu.itch.eventoitch.usuarios.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cambios parciales que un usuario puede hacer sobre su propio perfil. Los campos nulos o ausentes no se
 * modifican; el telefono vacio ({@code ""}) lo quita, porque es opcional.
 */
public record PerfilUpdateRequest(
        @Size(min = 1, max = 100) String nombre,
        @Size(min = 1, max = 150) String apellidos,
        @Pattern(regexp = "(\\d{10})?", message = "debe tener 10 dígitos") String telefono
) {
}
