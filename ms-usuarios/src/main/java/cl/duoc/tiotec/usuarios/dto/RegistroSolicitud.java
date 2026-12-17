package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/usuarios/registro. Toda cuenta nueva parte con rol USUARIO. */
public record RegistroSolicitud(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        @Pattern(regexp = Reglas.NOMBRE, message = Reglas.MENSAJE_NOMBRE)
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = Reglas.CLAVE, message = Reglas.MENSAJE_CLAVE)
        String clave,

        @NotBlank(message = "El nivel es obligatorio")
        @Pattern(regexp = Reglas.NIVEL, message = Reglas.MENSAJE_NIVEL)
        String nivelExperiencia
) {
}
