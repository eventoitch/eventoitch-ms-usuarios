package mx.edu.itch.eventoitch.usuarios.service.impl;

import lombok.RequiredArgsConstructor;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import mx.edu.itch.eventoitch.usuarios.mapper.UsuarioMapper;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import mx.edu.itch.eventoitch.usuarios.service.FotografiaStorageService;
import mx.edu.itch.eventoitch.usuarios.service.FotografiaUsuarioService;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FotografiaUsuarioServiceImpl implements FotografiaUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final FotografiaStorageService storageService;
    private final UsuarioMapper mapper;

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long usuarioId, MultipartFile archivo) {
        Usuario usuario = usuarioRepository.buscarActivo(usuarioId);
        String anterior = usuario.getFotografia();
        usuario.setFotografia(storageService.guardar(archivo));
        storageService.eliminar(anterior);
        return mapper.toResponse(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource obtener(Long usuarioId) {
        String fotografia = usuarioRepository.buscarActivo(usuarioId).getFotografia();
        if (fotografia == null) {
            throw new RecursoNoEncontradoException("El usuario " + usuarioId + " no tiene fotografía");
        }
        return storageService.cargar(fotografia);
    }
}
