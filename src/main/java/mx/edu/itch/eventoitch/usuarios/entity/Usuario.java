package mx.edu.itch.eventoitch.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String apellidos;

    @Column(name = "numero_control", nullable = false, unique = true, length = 20)
    private String numeroControl;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 10)
    private String telefono;

    @Column(length = 45)
    private String fotografia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario", nullable = false, length = 20)
    private TipoUsuario tipoUsuario;

    @Convert(converter = EstadoRegistroConverter.class)
    @Column(nullable = false, columnDefinition = "TINYINT")
    private EstadoRegistro estado = EstadoRegistro.ACTIVO;

    /**
     * Momento de la última baja; se conserva al reactivar. ms-autenticacion lo usa para no aceptar refresh
     * tokens emitidos antes de la baja.
     */
    @Column(name = "fecha_baja")
    private Instant fechaBaja;

    public boolean estaActivo() {
        return estado == EstadoRegistro.ACTIVO;
    }
}
