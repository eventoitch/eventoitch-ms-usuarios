package mx.edu.itch.eventoitch.usuarios.service.impl;

import mx.edu.itch.eventoitch.usuarios.config.FileStoreProperties;
import mx.edu.itch.eventoitch.usuarios.exception.AlmacenamientoException;
import mx.edu.itch.eventoitch.usuarios.exception.FotografiaInvalidaException;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import mx.edu.itch.eventoitch.usuarios.service.FotografiaStorageService;
import mx.edu.itch.eventoitch.usuarios.service.enums.FormatoImagen;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class FotografiaStorageServiceImpl implements FotografiaStorageService {

    private final Path directorio;

    public FotografiaStorageServiceImpl(FileStoreProperties properties) {
        this.directorio = Path.of(properties.dir()).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(MultipartFile archivo) {
        byte[] contenido = leerContenido(archivo);
        FormatoImagen formato = FormatoImagen.detectar(contenido)
                .orElseThrow(() -> new FotografiaInvalidaException("La fotografía debe ser una imagen PNG o JPEG"));
        String nombreArchivo = UUID.randomUUID() + formato.getExtension();
        try {
            Files.createDirectories(directorio);
            Files.write(directorio.resolve(nombreArchivo), contenido);
            return nombreArchivo;
        } catch (IOException e) {
            throw new AlmacenamientoException("No se pudo guardar la fotografía", e);
        }
    }

    @Override
    public Resource cargar(String nombreArchivo) {
        Path ruta = resolver(nombreArchivo);
        if (!Files.isRegularFile(ruta)) {
            throw new RecursoNoEncontradoException("No existe el archivo " + nombreArchivo);
        }
        return new FileSystemResource(ruta);
    }

    @Override
    public void eliminar(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolver(nombreArchivo));
        } catch (IOException e) {
            throw new AlmacenamientoException("No se pudo eliminar el archivo " + nombreArchivo, e);
        }
    }

    private byte[] leerContenido(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new FotografiaInvalidaException("No se recibió ninguna fotografía");
        }
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new AlmacenamientoException("No se pudo leer la fotografía recibida", e);
        }
    }

    /**
     * Resuelve la ruta y comprueba que no salga de la carpeta de fotografías (evita nombres como {@code ../x}).
     */
    private Path resolver(String nombreArchivo) {
        Path ruta = directorio.resolve(nombreArchivo).normalize();
        if (!directorio.equals(ruta.getParent())) {
            throw new RecursoNoEncontradoException("No existe el archivo " + nombreArchivo);
        }
        return ruta;
    }
}
