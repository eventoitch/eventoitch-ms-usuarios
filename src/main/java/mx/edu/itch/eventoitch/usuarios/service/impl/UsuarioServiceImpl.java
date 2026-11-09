package mx.edu.itch.eventoitch.usuarios.service.impl;

import lombok.RequiredArgsConstructor;
import mx.edu.itch.eventoitch.usuarios.dto.PerfilUpdateRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioFiltro;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.entity.EstadoRegistro;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.ConflictoException;
import mx.edu.itch.eventoitch.usuarios.mapper.UsuarioMapper;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioSpecifications;
import mx.edu.itch.eventoitch.usuarios.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        Usuario usuario = buscarRegistroPrevio(request)
                .map(this::validarReactivable)
                .orElseGet(Usuario::new);
        mapper.copiarDatos(request, usuario);
        usuario.setEstado(EstadoRegistro.ACTIVO);
        return mapper.toResponse(repository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(UsuarioFiltro filtro, Pageable pageable) {
        return repository.findAll(UsuarioSpecifications.activosQueCumplan(filtro), pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return mapper.toResponse(repository.buscarActivo(id));
    }

    @Override
    @Transactional
    public UsuarioResponse reemplazar(Long id, UsuarioRequest request) {
        Usuario usuario = repository.buscarActivo(id);
        validarUnicidad(request, id);
        mapper.copiarDatos(request, usuario);
        return mapper.toResponse(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilUpdateRequest request) {
        Usuario usuario = repository.buscarActivo(id);
        mapper.aplicarCambiosDePerfil(request, usuario);
        return mapper.toResponse(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.buscarActivo(id).setEstado(EstadoRegistro.INACTIVO);
    }

    private Optional<Usuario> buscarRegistroPrevio(UsuarioRequest request) {
        Optional<Usuario> porEmail = repository.findByEmail(mapper.normalizarEmail(request.email()));
        Optional<Usuario> porNumeroControl = repository.findByNumeroControl(request.numeroControl().trim());
        if (porEmail.isPresent() && porNumeroControl.isPresent()
                && !porEmail.get().getId().equals(porNumeroControl.get().getId())) {
            throw new ConflictoException("El email y el número de control pertenecen a usuarios distintos");
        }
        return porEmail.or(() -> porNumeroControl);
    }

    private Usuario validarReactivable(Usuario existente) {
        if (existente.estaActivo()) {
            throw new ConflictoException("Ya existe un usuario activo con ese email o número de control");
        }
        return existente;
    }

    private void validarUnicidad(UsuarioRequest request, Long id) {
        boolean ocupado = Stream.of(
                        repository.findByEmail(mapper.normalizarEmail(request.email())),
                        repository.findByNumeroControl(request.numeroControl().trim()))
                .flatMap(Optional::stream)
                .anyMatch(otro -> !Objects.equals(otro.getId(), id));
        if (ocupado) {
            throw new ConflictoException("El email o el número de control ya pertenecen a otro usuario");
        }
    }
}
