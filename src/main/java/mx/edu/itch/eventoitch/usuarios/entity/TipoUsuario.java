package mx.edu.itch.eventoitch.usuarios.entity;

/**
 * Tipos de usuario definidos en el documento del proyecto. El valor se emite como claim {@code rol}
 * en el JWT, por lo que también funciona como rol de autorización.
 */
public enum TipoUsuario {
    ESTUDIANTE,
    DOCENTE,
    ADMINISTRADOR,
    ORGANIZADOR,
    INVITADO
}
