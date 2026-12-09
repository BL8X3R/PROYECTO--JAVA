package com.crediya.excepcion;

/** Excepción base del sistema. Todas las excepciones de negocio heredan de ella. */
public class CrediYaException extends RuntimeException {
    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
