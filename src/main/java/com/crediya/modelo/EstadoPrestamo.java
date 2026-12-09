package com.crediya.modelo;

import com.crediya.excepcion.ValidacionException;

/** Estados posibles de un préstamo. */
public enum EstadoPrestamo {
    PENDIENTE,
    PAGADO;

    public static EstadoPrestamo desdeTexto(String texto) {
        try {
            return valueOf(texto.trim().toUpperCase());
        } catch (RuntimeException e) {
            throw new ValidacionException("Estado de préstamo no válido: " + texto);
        }
    }
}
