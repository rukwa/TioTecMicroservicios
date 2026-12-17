package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/** El correo o la contraseña del inicio de sesión no coinciden. Responde 401. */
public class CredencialesInvalidasException extends ErrorDeNegocio {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.UNAUTHORIZED;
    }
}
