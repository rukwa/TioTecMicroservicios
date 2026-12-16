package cl.duoc.tiotec.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entidad = tabla "usuarios" en MySQL.
 * Nunca se devuelve tal cual a la app: el controlador responde con UsuarioRespuesta,
 * así la contraseña cifrada y el código de recuperación no salen del servidor.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    // unique: no puede haber dos cuentas con el mismo correo
    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    // Solo se guarda el hash BCrypt, nunca la contraseña real
    @Column(nullable = false, length = 100)
    private String claveHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // "Básico", "Intermedio" o "Avanzado"
    @Column(nullable = false, length = 20)
    private String nivelExperiencia;

    @Column(nullable = false)
    private LocalDateTime creado;

    // Código temporal para recuperar la contraseña (null cuando no hay uno pendiente)
    @Column(length = 6)
    private String codigoRecuperacion;

    private LocalDateTime codigoVence;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, String claveHash, Rol rol, String nivelExperiencia) {
        this.nombre = nombre;
        this.correo = correo;
        this.claveHash = claveHash;
        this.rol = rol;
        this.nivelExperiencia = nivelExperiencia;
    }

    /** Se ejecuta justo antes del primer INSERT. */
    @PrePersist
    void alCrear() {
        if (creado == null) creado = LocalDateTime.now();
        if (rol == null) rol = Rol.USUARIO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getNivelExperiencia() { return nivelExperiencia; }
    public void setNivelExperiencia(String nivelExperiencia) { this.nivelExperiencia = nivelExperiencia; }

    public LocalDateTime getCreado() { return creado; }
    public void setCreado(LocalDateTime creado) { this.creado = creado; }

    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }

    public LocalDateTime getCodigoVence() { return codigoVence; }
    public void setCodigoVence(LocalDateTime codigoVence) { this.codigoVence = codigoVence; }
}
