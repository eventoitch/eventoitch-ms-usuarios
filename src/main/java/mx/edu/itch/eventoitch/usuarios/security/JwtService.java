package mx.edu.itch.eventoitch.usuarios.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import mx.edu.itch.eventoitch.usuarios.config.JwtProperties;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Valida los tokens emitidos por ms-autenticacion. Este servicio nunca emite tokens.
 *
 * <p>Acepta access tokens ({@code tipo=ACCESS}) de usuarios y tokens de servicio ({@code tipo=SERVICIO})
 * para los endpoints internos. Un refresh token, aunque esté bien firmado, sirve únicamente para pedir un
 * access nuevo a ms-autenticacion y no da acceso a los recursos.</p>
 */
@Service
public class JwtService {

    static final String CLAIM_TIPO = "tipo";
    static final String CLAIM_USUARIO_ID = "usuarioId";
    static final String CLAIM_ROL = "rol";
    static final String TIPO_ACCESS = "ACCESS";
    static final String TIPO_SERVICIO = "SERVICIO";

    private final SecretKey clave;

    /**
     * @throws io.jsonwebtoken.security.WeakKeyException si el secreto tiene menos de 256 bits,
     *                                                    para fallar al arrancar y no en cada petición
     */
    public JwtService(JwtProperties properties) {
        this.clave = Keys.hmacShaKeyFor(properties.secreto().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Verifica firma, expiración y tipo del token y devuelve la identidad que contiene.
     *
     * @param token JWT sin el prefijo {@code Bearer}
     * @return un {@link UsuarioAutenticado} para access tokens o un {@link ServicioAutenticado} para tokens de servicio
     * @throws JwtException si el token está mal formado, mal firmado, expirado, es de otro tipo
     *                      o le faltan claims obligatorios
     */
    public IdentidadToken validar(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String tipo = claims.get(CLAIM_TIPO, String.class);
        if (TIPO_ACCESS.equals(tipo)) {
            return new UsuarioAutenticado(extraerUsuarioId(claims), claims.getSubject(), extraerRol(claims));
        }
        if (TIPO_SERVICIO.equals(tipo) && claims.getSubject() != null) {
            return new ServicioAutenticado(claims.getSubject());
        }
        throw new JwtException("Tipo de token no aceptado: " + tipo);
    }

    private Long extraerUsuarioId(Claims claims) {
        Number usuarioId = claims.get(CLAIM_USUARIO_ID, Number.class);
        if (usuarioId == null) {
            throw new JwtException("El token no contiene usuarioId");
        }
        return usuarioId.longValue();
    }

    private TipoUsuario extraerRol(Claims claims) {
        String rol = claims.get(CLAIM_ROL, String.class);
        if (rol == null) {
            throw new JwtException("El token no contiene rol");
        }
        try {
            return TipoUsuario.valueOf(rol);
        } catch (IllegalArgumentException e) {
            throw new JwtException("Rol desconocido en el token: " + rol);
        }
    }
}
