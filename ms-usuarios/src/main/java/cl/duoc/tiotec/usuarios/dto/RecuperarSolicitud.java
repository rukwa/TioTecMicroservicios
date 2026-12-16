package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/usuarios/recuperar: pide un código para cambiar la contraseña. */
public record RecuperarSolicitud(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido")
        String correo
) {
}
