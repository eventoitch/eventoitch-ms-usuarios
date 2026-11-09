package mx.edu.itch.eventoitch.usuarios.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Emite tokens como lo haría ms-autenticacion, solo para pruebas.
 */
public final class TokensDePrueba {

    public static final String SECRETO = "secreto-de-pruebas-con-al-menos-treinta-y-dos-caracteres";

    private TokensDePrueba() {
    }

    public static String access(long usuarioId, String rol) {
        return firmar(SECRETO, "ACCESS", usuarioId, rol, Duration.ofHours(1));
    }

    public static String refresh(long usuarioId, String rol) {
        return firmar(SECRETO, "REFRESH", usuarioId, rol, Duration.ofDays(7));
    }

    public static String servicio(String nombre) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(nombre)
                .claim("tipo", "SERVICIO")
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(Duration.ofMinutes(1))))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    public static String firmar(String secreto, String tipo, long usuarioId, String rol, Duration vigencia) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject("usuario" + usuarioId + "@itch.edu.mx")
                .claim("usuarioId", usuarioId)
                .claim("rol", rol)
                .claim("tipo", tipo)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(vigencia)))
                .signWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
