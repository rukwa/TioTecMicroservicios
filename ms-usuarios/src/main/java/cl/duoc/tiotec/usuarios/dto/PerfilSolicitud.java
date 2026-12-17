package cl.duoc.tiotec.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de PUT /api/usuarios/{id}: los datos del perfil que el usuario puede cambiar. */
public record PerfilSolicitud(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        @Pattern(regexp = Reglas.NOMBRE, message = Reglas.MENSAJE_NOMBRE)
        String nombre,

        @NotBlank(message = "El nivel es obligatorio")
        @Pattern(regexp = Reglas.NIVEL, message = Reglas.MENSAJE_NIVEL)
        String nivelExperiencia
) {
}
