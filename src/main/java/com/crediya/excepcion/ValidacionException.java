package com.crediya.excepcion;

/** Se lanza cuando un dato ingresado no cumple una regla de negocio. */
public class ValidacionException extends CrediYaException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
