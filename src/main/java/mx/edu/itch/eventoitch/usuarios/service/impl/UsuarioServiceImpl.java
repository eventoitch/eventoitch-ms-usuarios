package mx.edu.itch.eventoitch.usuarios.service.impl;

import lombok.RequiredArgsConstructor;
import mx.edu.itch.eventoitch.usuarios.dto.PerfilUpdateRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioFiltro;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.entity.EstadoRegistro;
import mx.edu.itch.eventoitch.usuarios.entity.TipoUsuario;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import mx.edu.itch.eventoitch.usuarios.exception.ConflictoException;
import mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException;
import mx.edu.itch.eventoitch.usuarios.mapper.UsuarioMapper;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import mx.edu.itch.eventoitch.usuarios.repository.UsuarioSpecifications;
import mx.edu.itch.eventoitch.usuarios.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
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
        return guardarActivo(usuario, request);
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(UsuarioRequest request) {
        buscarRegistroPrevio(request).ifPresent(UsuarioServiceImpl::rechazarRegistroExistente);
        return guardarActivo(new Usuario(), request);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(UsuarioFiltro filtro, Pageable pageable) {
        return repository.findAll(UsuarioSpecifications.queCumplan(filtro), pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return mapper.toResponse(repository.buscarActivo(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorEmail(String email) {
        return repository.findByEmailAndEstado(mapper.normalizarEmail(email), EstadoRegistro.ACTIVO)
                .map(mapper::toResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario activo con ese email"));
    }

    @Override
    @Transactional
    public UsuarioResponse reemplazar(Long id, UsuarioRequest request, Long solicitanteId) {
        if (id.equals(solicitanteId) && request.tipoUsuario() != TipoUsuario.ADMINISTRADOR) {
            throw new ConflictoException("No puedes quitarte el rol de administrador");
        }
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
    public void eliminar(Long id, Long solicitanteId) {
        if (id.equals(solicitanteId)) {
            throw new ConflictoException("No puedes darte de baja a ti mismo");
        }
        Usuario usuario = repository.buscarActivo(id);
        usuario.setEstado(EstadoRegistro.INACTIVO);
        usuario.setFechaBaja(Instant.now());
    }

    @Override
    @Transactional
    public UsuarioResponse reactivar(Long id) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        if (usuario.estaActivo()) {
            throw new ConflictoException("El usuario con id " + id + " ya está activo");
        }
        usuario.setEstado(EstadoRegistro.ACTIVO);
        return mapper.toResponse(usuario);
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

    private UsuarioResponse guardarActivo(Usuario usuario, UsuarioRequest request) {
        mapper.copiarDatos(request, usuario);
        usuario.setEstado(EstadoRegistro.ACTIVO);
        return mapper.toResponse(repository.save(usuario));
    }

    private static void rechazarRegistroExistente(Usuario existente) {
        throw new ConflictoException(existente.estaActivo()
                ? "Ya existe un usuario activo con ese email o número de control"
                : "La cuenta con ese email o número de control fue dada de baja; solo un administrador puede darla de alta");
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
