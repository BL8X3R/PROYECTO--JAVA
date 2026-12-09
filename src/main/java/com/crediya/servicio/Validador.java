package com.crediya.servicio;

import com.crediya.excepcion.ValidacionException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Validaciones reutilizables por los servicios. */
public final class Validador {
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+?[0-9 ]{7,15}$");
    private static final Pattern DOCUMENTO = Pattern.compile("^[0-9A-Za-z-]{5,20}$");

    private Validador() {
    }

    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static String correo(String valor) {
        String limpio = texto(valor, "correo").toLowerCase();
        if (!CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("Correo no válido: " + valor);
        }
        return limpio;
    }

    public static String telefono(String valor) {
        String limpio = texto(valor, "teléfono");
        if (!TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("Teléfono no válido (7 a 15 dígitos): " + valor);
        }
        return limpio;
    }

    public static String documento(String valor) {
        String limpio = texto(valor, "documento");
        if (!DOCUMENTO.matcher(limpio).matches()) {
            throw new ValidacionException("Documento no válido (5 a 20 caracteres alfanuméricos): " + valor);
        }
        return limpio;
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() <= 0) {
            throw new ValidacionException("El campo '" + campo + "' debe ser mayor que cero.");
        }
        return valor;
    }
}
