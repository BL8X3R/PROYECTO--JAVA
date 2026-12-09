package com.crediya.excepcion;

/** Envuelve errores de archivos (IOException) o de base de datos (SQLException). */
public class PersistenciaException extends CrediYaException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
