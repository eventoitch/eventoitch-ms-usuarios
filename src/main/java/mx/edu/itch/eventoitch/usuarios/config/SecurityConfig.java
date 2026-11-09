package mx.edu.itch.eventoitch.usuarios.config;

import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import mx.edu.itch.eventoitch.usuarios.security.JwtAuthenticationFilter;
import mx.edu.itch.eventoitch.usuarios.security.JwtService;
import mx.edu.itch.eventoitch.usuarios.security.ManejadorErroresSeguridad;
import mx.edu.itch.eventoitch.usuarios.security.ServicioAutenticado;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;

/**
 * Seguridad sin estado basada en JWT: sin sesiones, sin formulario de login y sin CSRF (no hay cookies).
 * Los endpoints internos ({@code /api/v1/interno/**}) solo aceptan tokens de servicio y el resto solo
 * tokens de usuario; los permisos por rol de cada endpoint se declaran con {@code @PreAuthorize}.
 * Activa salvo que {@code seguridad.jwt.habilitada=false}; ver {@link SinSeguridadConfig}.
 */
@Configuration
@ConditionalOnProperty(name = "seguridad.jwt.habilitada", havingValue = "true", matchIfMissing = true)
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService, ManejadorErroresSeguridad manejadorErrores) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info", "/error").permitAll()
                        .requestMatchers("/api/v1/interno/**").hasRole(ServicioAutenticado.ROL)
                        .anyRequest().hasAnyRole(rolesDeUsuario()))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(manejadorErrores)
                        .accessDeniedHandler(manejadorErrores))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, manejadorErrores),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private static String[] rolesDeUsuario() {
        return Arrays.stream(TipoUsuario.values()).map(Enum::name).toArray(String[]::new);
    }
}
