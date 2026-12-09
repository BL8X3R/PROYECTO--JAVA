package com.crediya.modelo;

import com.crediya.excepcion.ValidacionException;

import java.util.Arrays;

/** Roles que puede tener un empleado de CrediYa. */
public enum Rol {
    ASESOR,
    COBRADOR,
    ANALISTA,
    ADMINISTRADOR;

    public static Rol desdeTexto(String texto) {
        String valor = texto == null ? "" : texto.trim().toUpperCase();
        return Arrays.stream(values())
                .filter(r -> r.name().equals(valor))
                .findFirst()
                .orElseThrow(() -> new ValidacionException("Rol no válido: " + texto));
    }
}
