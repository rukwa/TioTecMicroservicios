package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/usuarios/login. */
public record LoginSolicitud(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        String clave
) {
}
