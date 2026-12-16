package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte los errores en respuestas JSON claras para la app:
 * - Errores de negocio: {"error": "..."} con el código que define cada clase (401, 403, 404, 409, 400)
 * - Validaciones: 400 {"campo": "mensaje"}
 */
@RestControllerAdvice
public class ManejadorErrores {

    // Un solo método para todos los errores de negocio: cada uno trae su propio estado()
    @ExceptionHandler(ErrorDeNegocio.class)
    public ResponseEntity<Map<String, String>> negocio(ErrorDeNegocio e) {
        return ResponseEntity.status(e.estado()).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errores);
    }

    // Por ejemplo {"rol": "JEFE"}: un rol que no existe
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "El cuerpo de la petición no es válido"));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, String>> sinEncabezado(MissingRequestHeaderException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Falta el encabezado " + e.getHeaderName()));
    }
}
