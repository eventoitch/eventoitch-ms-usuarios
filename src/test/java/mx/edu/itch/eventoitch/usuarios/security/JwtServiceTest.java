package mx.edu.itch.eventoitch.usuarios.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.WeakKeyException;
import mx.edu.itch.eventoitch.usuarios.config.JwtProperties;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(new JwtProperties(TokensDePrueba.SECRETO));

    @Test
    void aceptaAccessTokenValido() {
        UsuarioAutenticado usuario = (UsuarioAutenticado) jwtService.validar(TokensDePrueba.access(7, "DOCENTE"));

        assertThat(usuario.usuarioId()).isEqualTo(7L);
        assertThat(usuario.rol()).isEqualTo(TipoUsuario.DOCENTE);
        assertThat(usuario.username()).isEqualTo("usuario7@itch.edu.mx");
    }

    @Test
    void rechazaRefreshToken() {
        assertThatThrownBy(() -> jwtService.validar(TokensDePrueba.refresh(7, "DOCENTE")))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaTokenExpirado() {
        String expirado = TokensDePrueba.firmar(TokensDePrueba.SECRETO, "ACCESS", 7, "DOCENTE", Duration.ofMinutes(-1));

        assertThatThrownBy(() -> jwtService.validar(expirado)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaTokenFirmadoConOtroSecreto() {
        String ajeno = TokensDePrueba.firmar("otro-secreto-distinto-de-al-menos-treinta-y-dos-chars",
                "ACCESS", 7, "DOCENTE", Duration.ofHours(1));

        assertThatThrownBy(() -> jwtService.validar(ajeno)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaRolDesconocido() {
        assertThatThrownBy(() -> jwtService.validar(TokensDePrueba.access(7, "SUPERUSUARIO")))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void aceptaTokenDeServicio() {
        IdentidadToken identidad = jwtService.validar(TokensDePrueba.servicio("ms-autenticacion"));

        assertThat(identidad).isEqualTo(new ServicioAutenticado("ms-autenticacion"));
    }

    @Test
    void noArrancaConSecretoCorto() {
        assertThatThrownBy(() -> new JwtService(new JwtProperties("corto")))
                .isInstanceOf(WeakKeyException.class);
    }
}
