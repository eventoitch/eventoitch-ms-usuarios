package mx.edu.itch.eventoitch.usuarios.service.impl;

import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.entity.EstadoRegistro;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.ConflictoException;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import mx.edu.itch.eventoitch.usuarios.mapper.UsuarioMapper;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.mock;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    private static final UsuarioRequest REQUEST = new UsuarioRequest(
            "Ana", "López Ruiz", "21520001", "Ana@ITCH.edu.mx", "7471234567", TipoUsuario.ESTUDIANTE);

    private final UsuarioRepository repository = mock(UsuarioRepository.class,
            withSettings().defaultAnswer(CALLS_REAL_METHODS));

    private UsuarioServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UsuarioServiceImpl(repository, new UsuarioMapper());
    }

    @Test
    void creaUsuarioNuevoConEmailNormalizado() {
        when(repository.findByEmail("ana@itch.edu.mx")).thenReturn(Optional.empty());
        when(repository.findByNumeroControl("21520001")).thenReturn(Optional.empty());
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> conId(inv.getArgument(0), 1L));

        UsuarioResponse respuesta = service.crear(REQUEST);

        assertThat(respuesta.id()).isEqualTo(1L);
        assertThat(respuesta.email()).isEqualTo("ana@itch.edu.mx");
        assertThat(respuesta.estado()).isEqualTo(1);
    }

    @Test
    void reactivaUsuarioInactivoConMismoEmail() {
        Usuario inactivo = usuario(5L, EstadoRegistro.INACTIVO);
        when(repository.findByEmail("ana@itch.edu.mx")).thenReturn(Optional.of(inactivo));
        when(repository.findByNumeroControl("21520001")).thenReturn(Optional.empty());
        when(repository.save(inactivo)).thenReturn(inactivo);

        UsuarioResponse respuesta = service.crear(REQUEST);

        assertThat(respuesta.id()).isEqualTo(5L);
        assertThat(inactivo.getEstado()).isEqualTo(EstadoRegistro.ACTIVO);
        assertThat(inactivo.getNombre()).isEqualTo("Ana");
    }

    @Test
    void rechazaCrearSiYaExisteActivo() {
        when(repository.findByEmail("ana@itch.edu.mx")).thenReturn(Optional.of(usuario(5L, EstadoRegistro.ACTIVO)));
        when(repository.findByNumeroControl("21520001")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(REQUEST)).isInstanceOf(ConflictoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaCrearSiEmailYNumeroControlSonDeUsuariosDistintos() {
        when(repository.findByEmail("ana@itch.edu.mx")).thenReturn(Optional.of(usuario(5L, EstadoRegistro.INACTIVO)));
        when(repository.findByNumeroControl("21520001")).thenReturn(Optional.of(usuario(6L, EstadoRegistro.INACTIVO)));

        assertThatThrownBy(() -> service.crear(REQUEST)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void rechazaReemplazarConEmailDeOtroUsuario() {
        when(repository.findByIdAndEstado(1L, EstadoRegistro.ACTIVO)).thenReturn(Optional.of(usuario(1L, EstadoRegistro.ACTIVO)));
        when(repository.findByEmail("ana@itch.edu.mx")).thenReturn(Optional.of(usuario(2L, EstadoRegistro.ACTIVO)));
        when(repository.findByNumeroControl("21520001")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reemplazar(1L, REQUEST)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminarHaceBorradoLogico() {
        Usuario activo = usuario(1L, EstadoRegistro.ACTIVO);
        when(repository.findByIdAndEstado(1L, EstadoRegistro.ACTIVO)).thenReturn(Optional.of(activo));

        service.eliminar(1L);

        assertThat(activo.getEstado()).isEqualTo(EstadoRegistro.INACTIVO);
        verify(repository, never()).delete(any(Usuario.class));
    }

    @Test
    void obtenerUsuarioInexistenteLanzaNoEncontrado() {
        when(repository.findByIdAndEstado(9L, EstadoRegistro.ACTIVO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    private static Usuario usuario(Long id, EstadoRegistro estado) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre("Anterior");
        usuario.setApellidos("Apellidos");
        usuario.setNumeroControl("00000000");
        usuario.setEmail("anterior@itch.edu.mx");
        usuario.setTipoUsuario(TipoUsuario.ESTUDIANTE);
        usuario.setEstado(estado);
        return usuario;
    }

    private static Usuario conId(Usuario usuario, Long id) {
        usuario.setId(id);
        return usuario;
    }
}
