package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/** El código de recuperación es incorrecto o ya venció. Responde 400. */
public class CodigoInvalidoException extends ErrorDeNegocio {

    public CodigoInvalidoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.BAD_REQUEST;
    }
}
