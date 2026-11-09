package mx.edu.itch.eventoitch.usuarios.service.impl;

import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import mx.edu.itch.eventoitch.usuarios.mapper.UsuarioMapper;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import mx.edu.itch.eventoitch.usuarios.service.FotografiaStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FotografiaUsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private FotografiaStorageService storageService;

    private FotografiaUsuarioServiceImpl service;
    private final Usuario usuario = new Usuario();

    @BeforeEach
    void setUp() {
        service = new FotografiaUsuarioServiceImpl(usuarioRepository, storageService, new UsuarioMapper());
        usuario.setId(1L);
        when(usuarioRepository.buscarActivo(1L)).thenReturn(usuario);
    }

    @Test
    void guardaNuevaFotografiaYEliminaLaAnterior() {
        var archivo = new MockMultipartFile("archivo", "foto.png", "image/png", new byte[]{1});
        usuario.setFotografia("anterior.png");
        when(storageService.guardar(archivo)).thenReturn("nueva.png");

        service.actualizar(1L, archivo);

        assertThat(usuario.getFotografia()).isEqualTo("nueva.png");
        verify(storageService).eliminar("anterior.png");
    }

    @Test
    void devuelveLaFotografiaGuardada() {
        Resource esperada = new ByteArrayResource(new byte[]{1});
        usuario.setFotografia("foto.png");
        when(storageService.cargar("foto.png")).thenReturn(esperada);

        assertThat(service.obtener(1L)).isSameAs(esperada);
    }

    @Test
    void obtenerSinFotografiaLanzaNoEncontrado() {
        assertThatThrownBy(() -> service.obtener(1L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
