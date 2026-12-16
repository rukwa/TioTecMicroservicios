package cl.duoc.tiotec.usuarios.exception;

import org.springframework.http.HttpStatus;

/**
 * Clase base (abstracta) de los errores de negocio del microservicio.
 * Cada error hijo decide con qué código HTTP se responde (polimorfismo):
 * ManejadorErrores atrapa solo esta clase y llama a estado() sin saber qué hijo es.
 */
public abstract class ErrorDeNegocio extends RuntimeException {

    protected ErrorDeNegocio(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus estado();
}
