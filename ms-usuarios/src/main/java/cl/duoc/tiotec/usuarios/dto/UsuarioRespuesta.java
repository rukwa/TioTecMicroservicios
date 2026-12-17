package cl.duoc.tiotec.usuarios.dto;

import cl.duoc.tiotec.usuarios.model.Usuario;

/**
 * Lo que la app recibe de un usuario. No incluye la contraseña ni el código de recuperación.
 * {"id": 1, "nombre": "Ana Usuaria", "correo": "usuario@tiotec.cl", "rol": "USUARIO", "nivelExperiencia": "Básico"}
 */
public record UsuarioRespuesta(
        Long id,
        String nombre,
        String correo,
        String rol,
        String nivelExperiencia
) {
    public static UsuarioRespuesta desde(Usuario usuario) {
        return new UsuarioRespuesta(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().name(),
                usuario.getNivelExperiencia()
        );
    }
}
