package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Se intenta registrar un correo que ya tiene cuenta. Responde 409. */
public class CorreoDuplicadoException extends ErrorDeNegocio {

    public CorreoDuplicadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.CONFLICT;
    }
}
