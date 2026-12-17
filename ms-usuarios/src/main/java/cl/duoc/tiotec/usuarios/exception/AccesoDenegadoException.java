package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Quien hace la petición no tiene el rol necesario. Responde 403. */
public class AccesoDenegadoException extends ErrorDeNegocio {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.FORBIDDEN;
    }
}
