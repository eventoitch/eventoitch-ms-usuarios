package mx.edu.itch.eventoitch.usuarios.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Endpoints para otros microservicios, protegidos con token de servicio. ms-autenticacion los usa para
 * crear el usuario en el registro, para identificar al usuario por su email en el login y para comprobar en
 * el refresh que siga activo y con qué rol.
 * El gateway no debe exponer {@code /api/v1/interno/**}.
 */
@RestController
@RequestMapping("/api/v1/interno/usuarios")
@RequiredArgsConstructor
public class UsuarioInternoController {

    private final UsuarioService usuarioService;

    /**
     * Crea un usuario nuevo. Lo usa ms-autenticacion en el autorregistro; a diferencia del alta del
     * administrador, no reactiva cuentas dadas de baja (eso solo lo decide el administrador).
     *
     * @param request datos completos del usuario
     * @return 201 con el usuario y el header {@code Location} apuntando a {@code /api/v1/usuarios/{id}}
     * @throws mx.edu.itch.eventoitch.usuarios.exception.ConflictoException si el email o el número de control pertenecen a
     *         un usuario, activo o dado de baja
     */
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/usuarios/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /**
     * Devuelve el usuario si está activo. Lo usa ms-autenticacion en el login y el refresh para tomar el rol
     * vigente y cerrar la sesión de usuarios dados de baja.
     *
     * @param id id del usuario
     * @return 200 con el usuario
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si no existe o está dado de baja
     */
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtener(id));
    }

    /**
     * Busca el usuario activo dueño de un email. Lo usa ms-autenticacion en el login: así el email vigente
     * siempre es el de ms-usuarios, aunque el administrador lo haya cambiado.
     *
     * @param email email con el que se intenta iniciar sesión
     * @return 200 con el usuario
     * @throws mx.edu.itch.eventoitch.usuarios.exception.RecursoNoEncontradoException si ningún usuario activo
     *         tiene ese email
     */
    @GetMapping(params = "email")
    public ResponseEntity<UsuarioResponse> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(usuarioService.obtenerPorEmail(email));
    }
}
