package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Cuerpo de POST /api/usuarios/restablecer: el código recibido y la contraseña nueva. */
public record RestablecerSolicitud(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo no válido")
        String correo,

        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "\\d{6}", message = "El código tiene 6 números")
        String codigo,

        @NotBlank(message = "La contraseña nueva es obligatoria")
        @Pattern(regexp = Reglas.CLAVE, message = Reglas.MENSAJE_CLAVE)
        String claveNueva
) {
}
