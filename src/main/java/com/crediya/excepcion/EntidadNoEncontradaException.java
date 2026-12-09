package com.crediya.excepcion;

/** Se lanza cuando se busca un registro que no existe. */
public class EntidadNoEncontradaException extends CrediYaException {
    public EntidadNoEncontradaException(String entidad, int id) {
        super(entidad + " con id " + id + " no existe.");
    }

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
