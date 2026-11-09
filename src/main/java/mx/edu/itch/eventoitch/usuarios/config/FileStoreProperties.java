package mx.edu.itch.eventoitch.usuarios.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param dir carpeta del servidor, fuera del proyecto, donde se guardan las fotografías de los usuarios
 */
@Validated
@ConfigurationProperties(prefix = "file.upload")
public record FileStoreProperties(@NotBlank String dir) {
}
