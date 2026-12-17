package cl.duoc.tiotec.usuarios.dto;

import cl.duoc.tiotec.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;

/** Cuerpo de PUT /api/usuarios/{id}/rol, por ejemplo {"rol": "TECNICO"}. */
public record RolSolicitud(
        @NotNull(message = "El rol es obligatorio")
        Rol rol
) {
}
