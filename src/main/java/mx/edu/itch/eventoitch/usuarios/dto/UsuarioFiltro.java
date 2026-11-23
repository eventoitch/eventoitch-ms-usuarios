package mx.edu.itch.eventoitch.usuarios.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;

/**
 * Filtros opcionales del listado de usuarios, recibidos como parámetros de la URL. Los de texto buscan
 * coincidencias parciales sin distinguir mayúsculas; los vacíos se ignoran y los presentes se combinan
 * (todos deben cumplirse).
 *
 * @param nombre      se busca en el nombre completo ({@code nombre apellidos}): "Ana", "López" o "Ana López"
 * @param tipoUsuario coincidencia exacta
 * @param estado      1 activos (por defecto) o 0 dados de baja, como el estatus del documento del proyecto
 */
public record UsuarioFiltro(
        @Size(max = 250) String nombre,
        @Size(max = 20) String numeroControl,
        @Size(max = 150) String email,
        @Size(max = 10) String telefono,
        TipoUsuario tipoUsuario,
        @Min(0) @Max(1) Integer estado
) {
}
