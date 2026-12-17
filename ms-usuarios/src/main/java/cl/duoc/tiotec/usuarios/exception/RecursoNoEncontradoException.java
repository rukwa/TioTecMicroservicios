package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Se pide un usuario que no existe. Responde 404. */
public class RecursoNoEncontradoException extends ErrorDeNegocio {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.NOT_FOUND;
    }
}
