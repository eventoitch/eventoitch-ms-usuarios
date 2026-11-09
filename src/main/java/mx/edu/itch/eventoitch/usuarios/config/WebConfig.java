package mx.edu.itch.eventoitch.usuarios.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Registra las propiedades propias del servicio y serializa las páginas con un formato JSON estable.
 */
@Configuration
@EnableConfigurationProperties({JwtProperties.class, FileStoreProperties.class})
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class WebConfig {
}
