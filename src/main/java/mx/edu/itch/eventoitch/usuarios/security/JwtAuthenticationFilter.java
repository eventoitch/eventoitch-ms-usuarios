package mx.edu.itch.eventoitch.usuarios.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Autentica cada petición a partir del header {@code Authorization: Bearer <token>}.
 *
 * <p>Sin header la petición sigue sin autenticar y las reglas de acceso deciden. Con un token inválido
 * se responde 401 de inmediato para que el cliente sepa que debe renovar su access token.</p>
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO_BEARER = "Bearer ";

    private final JwtService jwtService;
    private final AuthenticationEntryPoint entryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(PREFIJO_BEARER)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            autenticar(jwtService.validar(header.substring(PREFIJO_BEARER.length()).trim()));
        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
            entryPoint.commence(request, response, new BadCredentialsException("Token inválido o expirado", e));
            return;
        }
        chain.doFilter(request, response);
    }

    private void autenticar(IdentidadToken identidad) {
        var autoridades = List.of(new SimpleGrantedAuthority(identidad.autoridad()));
        var autenticacion = UsernamePasswordAuthenticationToken.authenticated(identidad, null, autoridades);
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
