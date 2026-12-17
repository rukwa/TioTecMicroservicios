package cl.duoc.tiotec.usuarios.dto;

/**
 * Respuesta de POST /api/usuarios/recuperar.
 * Simulación académica: en producción el código se enviaría por correo y NO viajaría en la respuesta.
 */
public record CodigoRespuesta(
        String codigo,
        int minutosVigencia,
        String aviso
) {
}
