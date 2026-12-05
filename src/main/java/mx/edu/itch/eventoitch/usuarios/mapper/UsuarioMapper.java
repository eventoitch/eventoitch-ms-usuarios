package mx.edu.itch.eventoitch.usuarios.mapper;

import mx.edu.itch.eventoitch.usuarios.dto.PerfilUpdateRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioRequest;
import mx.edu.itch.eventoitch.usuarios.dto.UsuarioResponse;
import mx.edu.itch.eventoitch.usuarios.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getNumeroControl(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getFotografia(),
                usuario.getTipoUsuario(),
                usuario.getEstado().getValor(),
                usuario.getFechaBaja());
    }

    public void copiarDatos(UsuarioRequest request, Usuario usuario) {
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setNumeroControl(request.numeroControl().trim());
        usuario.setEmail(normalizarEmail(request.email()));
        usuario.setTelefono(request.telefono());
        usuario.setTipoUsuario(request.tipoUsuario());
    }

    public void aplicarCambiosDePerfil(PerfilUpdateRequest request, Usuario usuario) {
        if (request.nombre() != null) {
            usuario.setNombre(request.nombre().trim());
        }
        if (request.apellidos() != null) {
            usuario.setApellidos(request.apellidos().trim());
        }
        if (request.telefono() != null) {
            usuario.setTelefono(request.telefono().isEmpty() ? null : request.telefono());
        }
    }

    public String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }
}
