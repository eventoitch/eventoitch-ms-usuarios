package mx.edu.itch.eventoitch.usuarios.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioFiltro;
import mx.edu.itch.eventoitch.usuarios.entity.EstadoRegistro;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * Condiciones de búsqueda de usuarios para {@link UsuarioRepository#findAll(Specification,
 * org.springframework.data.domain.Pageable)}.
 */
public final class UsuarioSpecifications {

    /** Carácter de escape del LIKE; no se usa {@code \} porque MySQL también lo interpreta en los literales. */
    private static final char ESCAPE = '!';

    private UsuarioSpecifications() {
    }

    /**
     * Usuarios en el estado pedido (activos si no se indica) que cumplen todos los filtros presentes.
     */
    public static Specification<Usuario> queCumplan(UsuarioFiltro filtro) {
        EstadoRegistro estado = filtro.estado() == null ? EstadoRegistro.ACTIVO : EstadoRegistro.desdeValor(filtro.estado());
        return Specification.allOf(Stream.of(
                        Optional.of(enEstado(estado)),
                        contiene(filtro.nombre(), UsuarioSpecifications::nombreCompleto),
                        contiene(filtro.numeroControl(), (root, cb) -> root.get("numeroControl")),
                        contiene(filtro.email(), (root, cb) -> root.get("email")),
                        contiene(filtro.telefono(), (root, cb) -> root.get("telefono")),
                        Optional.ofNullable(filtro.tipoUsuario()).map(UsuarioSpecifications::deTipo))
                .flatMap(Optional::stream)
                .toList());
    }

    private static Specification<Usuario> enEstado(EstadoRegistro estado) {
        return (root, query, cb) -> cb.equal(root.get("estado"), estado);
    }

    private static Specification<Usuario> deTipo(TipoUsuario tipoUsuario) {
        return (root, query, cb) -> cb.equal(root.get("tipoUsuario"), tipoUsuario);
    }

    /**
     * Coincidencia parcial sin distinguir mayúsculas; vacío si el texto es nulo o en blanco.
     */
    private static Optional<Specification<Usuario>> contiene(
            String texto, BiFunction<Root<Usuario>, CriteriaBuilder, Expression<String>> campo) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        String patron = "%" + escaparComodines(texto.trim().toLowerCase()) + "%";
        return Optional.of((root, query, cb) -> cb.like(cb.lower(campo.apply(root, cb)), patron, ESCAPE));
    }

    private static Expression<String> nombreCompleto(Root<Usuario> root, CriteriaBuilder cb) {
        return cb.concat(cb.concat(root.get("nombre"), " "), root.get("apellidos"));
    }

    /**
     * Evita que {@code %} o {@code _} escritos por el usuario funcionen como comodines.
     */
    private static String escaparComodines(String texto) {
        return texto.replace(String.valueOf(ESCAPE), ESCAPE + "" + ESCAPE)
                .replace("%", ESCAPE + "%")
                .replace("_", ESCAPE + "_");
    }
}
