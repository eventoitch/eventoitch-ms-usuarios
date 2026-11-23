package mx.edu.itch.eventoitch.usuarios.repository;

import mx.edu.itch.eventoitch.usuarios.entity.EstadoRegistro;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {

    Optional<Usuario> findByIdAndEstado(Long id, EstadoRegistro estado);

    /**
     * @throws RecursoNoEncontradoException si no existe un usuario activo con ese id
     */
    default Usuario buscarActivo(Long id) {
        return findByIdAndEstado(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByEmailAndEstado(String email, EstadoRegistro estado);

    Optional<Usuario> findByNumeroControl(String numeroControl);
}
