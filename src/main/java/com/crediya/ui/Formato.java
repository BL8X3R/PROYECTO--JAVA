package com.crediya.ui;

import java.math.BigDecimal;

/** Utilidades de formato para mostrar valores en consola. */
public final class Formato {
    private Formato() {
    }

    public static String moneda(BigDecimal valor) {
        return String.format("$%,.2f", valor);
    }

    public static String porcentaje(BigDecimal valor) {
        return valor.stripTrailingZeros().toPlainString() + " %";
    }

    /** Recorta un texto para que quepa en una columna. */
    public static String corto(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
