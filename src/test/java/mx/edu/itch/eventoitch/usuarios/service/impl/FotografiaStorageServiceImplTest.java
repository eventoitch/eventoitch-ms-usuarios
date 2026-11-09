package mx.edu.itch.eventoitch.usuarios.service.impl;

import mx.edu.itch.eventoitch.usuarios.config.FileStoreProperties;
import mx.edu.itch.eventoitch.usuarios.exception.FotografiaInvalidaException;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FotografiaStorageServiceImplTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

    @TempDir
    private Path dir;

    private FotografiaStorageServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FotografiaStorageServiceImpl(new FileStoreProperties(dir.toString()));
    }

    @Test
    void guardaConUuidYExtensionDetectadaPorContenido() {
        String nombre = service.guardar(new MockMultipartFile("archivo", "foto.png", "image/png", JPEG));

        assertThat(nombre).matches("[0-9a-f-]{36}\\.jpg");
        assertThat(dir.resolve(nombre)).exists();
    }

    @Test
    void cargaElArchivoGuardado() throws IOException {
        String nombre = service.guardar(new MockMultipartFile("archivo", "x", "image/png", PNG));

        Resource fotografia = service.cargar(nombre);

        assertThat(fotografia.getContentAsByteArray()).isEqualTo(PNG);
        assertThat(fotografia.getFilename()).isEqualTo(nombre);
    }

    @Test
    void cargarArchivoInexistenteLanzaNoEncontrado() {
        assertThatThrownBy(() -> service.cargar("no-existe.png")).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void rechazaArchivoQueNoEsImagenAunqueDigaSerlo() {
        var disfrazado = new MockMultipartFile("archivo", "foto.png", "image/png", "<script>".getBytes());

        assertThatThrownBy(() -> service.guardar(disfrazado)).isInstanceOf(FotografiaInvalidaException.class);
    }

    @Test
    void rechazaArchivoVacio() {
        var vacio = new MockMultipartFile("archivo", "foto.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> service.guardar(vacio)).isInstanceOf(FotografiaInvalidaException.class);
    }

    @Test
    void eliminaElArchivo() {
        String nombre = service.guardar(new MockMultipartFile("archivo", "x", "image/png", PNG));

        service.eliminar(nombre);

        assertThat(Files.exists(dir.resolve(nombre))).isFalse();
    }

    @Test
    void noPermiteSalirDeLaCarpeta() {
        assertThatThrownBy(() -> service.cargar("../secreto.png")).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
