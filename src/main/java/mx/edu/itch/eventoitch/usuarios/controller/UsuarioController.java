package mx.edu.itch.eventoitch.usuarios.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.edu.itch.eventoitch.usuarios.dto.PerfilUpdateRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioFiltro;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.security.UsuarioAutenticado;
import mx.edu.itch.eventoitch.usuarios.service.FotografiaUsuarioService;
import mx.edu.itch.eventoitch.usuarios.service.UsuarioService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * API REST de usuarios. El ADMINISTRADOR gestiona a todos los usuarios; cualquier usuario autenticado
 * puede consultar y editar su propio perfil mediante las rutas {@code /me}.
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final FotografiaUsuarioService fotografiaService;

    /**
     * Crea un usuario, o reactiva uno dado de baja con el mismo email o número de control (regla de estatus
     * del proyecto). Solo ADMINISTRADOR.
     *
     * @param request datos completos del usuario
     * @return 201 con el usuario y el header {@code Location} apuntando a {@code /api/v1/usuarios/{id}}
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de control pertenecen a
     *         un usuario activo, o a dos usuarios distintos
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = usuarioService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /**
     * Lista paginada de usuarios con búsqueda opcional; por defecto solo los activos. Solo ADMINISTRADOR y ORGANIZADOR, porque
     * expone correo y teléfono de todos los usuarios; los demás servicios validan usuarios con
     * {@code GET /{id}}.
     * Ejemplo: {@code GET /api/v1/usuarios?nombre=ana lopez&tipoUsuario=ESTUDIANTE&sort=apellidos,asc}.
     *
     * @param filtro   parámetros opcionales {@code nombre} (nombre completo), {@code numeroControl},
     *                 {@code email}, {@code telefono} (coincidencia parcial, sin distinguir mayúsculas) y
     *                 {@code tipoUsuario} (exacto) y {@code estado} (1 activos, 0 dados de baja); se combinan
     *                 entre sí
     * @param pageable {@code page} (desde 0), {@code size} (20 por defecto) y {@code sort}
     * @return 200 con la página de usuarios; vacía si ninguno coincide
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ORGANIZADOR')")
    public ResponseEntity<Page<UsuarioResponse>> listar(@Valid UsuarioFiltro filtro, Pageable pageable) {
        return ResponseEntity.ok(usuarioService.listar(filtro, pageable));
    }

    /**
     * Perfil del usuario dueño del token, para que la app lo muestre sin conocer su id.
     *
     * @param usuario identidad extraída del access token
     * @return 200 con el usuario
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si el usuario fue dado de baja
     */
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> obtenerPerfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(usuarioService.obtener(usuario.usuarioId()));
    }

    /**
     * Edita nombre, apellidos o teléfono del propio usuario. No permite cambiar email, número de control ni
     * tipo de usuario, que solo administra el ADMINISTRADOR.
     *
     * @param usuario identidad extraída del access token
     * @param request campos a cambiar; los nulos no se modifican
     * @return 200 con el usuario actualizado
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si el usuario fue dado de baja
     */
    @PatchMapping("/me")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                                            @Valid @RequestBody PerfilUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(usuario.usuarioId(), request));
    }

    /**
     * Consulta un usuario activo. Permitido al ADMINISTRADOR y al propio usuario. Es el endpoint que usan
     * otros servicios para validar un id de usuario.
     *
     * @param id id del usuario
     * @return 200 con el usuario
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe o está dado de baja
     */
    @GetMapping("/{id}")
    @PreAuthorize("@accesoUsuario.esAdminOPropietario(authentication, #id)")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtener(id));
    }

    /**
     * Reemplaza todos los datos editables de un usuario activo. Solo ADMINISTRADOR.
     *
     * @param id      id del usuario
     * @param request datos completos del usuario
     * @return 200 con el usuario actualizado
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe o está dado de baja
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de control ya los usa
     *         otro usuario
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> reemplazar(@PathVariable Long id,
                                                      @Valid @RequestBody UsuarioRequest request,
                                                      @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        return ResponseEntity.ok(usuarioService.reemplazar(id, request, idDe(solicitante)));
    }

    /**
     * Baja lógica: el usuario pasa a estado 0 y deja de mostrarse, sin borrarse de la base de datos.
     * Solo ADMINISTRADOR.
     *
     * @param id id del usuario
     * @return 204 sin cuerpo
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe o ya estaba dado de baja
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        usuarioService.eliminar(id, idDe(solicitante));
        return ResponseEntity.noContent().build();
    }

    /**
     * Da de alta de nuevo a un usuario dado de baja, con los mismos datos que tenía. Solo ADMINISTRADOR.
     * Es la contraparte de {@code DELETE /{id}}; el usuario vuelve a poder iniciar sesión con su contraseña.
     *
     * @param id id del usuario
     * @return 200 con el usuario activo
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si ya está activo
     */
    @PostMapping("/{id}/reactivacion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UsuarioResponse> reactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.reactivar(id));
    }

    /**
     * Sube o reemplaza la fotografía del usuario y borra la anterior. Permitido al ADMINISTRADOR y al propio
     * usuario. El tamaño máximo lo fija {@code FOTOGRAFIA_TAMANO_MAXIMO} (2 MB por defecto).
     *
     * @param id      id del usuario
     * @param archivo imagen PNG o JPEG en el campo multipart {@code archivo}
     * @return 200 con el usuario; {@code fotografia} trae el nombre del archivo nuevo
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe o está dado de baja
     * @throws mx.edu.itch.eventoitch.usuarios.exception.FotografiaInvalidaException si no se envió archivo o no es PNG ni
     *         JPEG
     * @throws mx.edu.itch.eventoitch.usuarios.exception.AlmacenamientoException si no se pudo escribir en disco
     */
    @PutMapping(path = "/{id}/fotografia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@accesoUsuario.esAdminOPropietario(authentication, #id)")
    public ResponseEntity<UsuarioResponse> actualizarFotografia(@PathVariable Long id, @RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(fotografiaService.actualizar(id, archivo));
    }

    /**
     * Devuelve la imagen de la fotografía. Abierto a cualquier usuario autenticado, no solo al dueño.
     *
     * @param id id del usuario
     * @return 200 con la imagen y {@code Content-Type} {@code image/png} o {@code image/jpeg}
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si el usuario no existe, está dado de
     *         baja o no tiene fotografía
     */
    @GetMapping("/{id}/fotografia")
    public ResponseEntity<Resource> obtenerFotografia(@PathVariable Long id) {
        Resource fotografia = fotografiaService.obtener(id);
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(fotografia).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .body(fotografia);
    }

    /** Sin JWT (modo temporal SinSeguridadConfig) no hay solicitante y no aplica la regla sobre la propia cuenta. */
    private static Long idDe(UsuarioAutenticado solicitante) {
        return solicitante == null ? null : solicitante.usuarioId();
    }
}
