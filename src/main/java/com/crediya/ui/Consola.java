package com.crediya.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Lectura validada de datos por teclado y mensajes con formato. */
public class Consola {
    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String CIAN = "\u001B[36m";
    private static final String AMARILLO = "\u001B[33m";

    private final Scanner scanner;
    private final boolean colores;

    public Consola() {
        this.scanner = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8);
        this.colores = System.console() != null && System.getenv("NO_COLOR") == null;
    }

    /** Se lanza cuando la entrada estándar termina (Ctrl+D o fin de archivo). */
    public static class EntradaFinalizadaException extends RuntimeException {
        public EntradaFinalizadaException() {
            super("Entrada finalizada");
        }
    }

    private String color(String codigo, String texto) {
        return colores ? codigo + texto + RESET : texto;
    }

    public String leerLinea(String mensaje) {
        System.out.print(mensaje + ": ");
        if (!scanner.hasNextLine()) {
            throw new EntradaFinalizadaException();
        }
        return scanner.nextLine().trim();
    }

    public String leerTexto(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (!valor.isEmpty()) {
                return valor;
            }
            error("Este campo es obligatorio.");
        }
    }

    public int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String valor = leerLinea(mensaje);
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= min && numero <= max) {
                    return numero;
                }
                error("Ingrese un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                error("Ingrese un número entero válido.");
            }
        }
    }

    public int leerId(String mensaje) {
        return leerEntero(mensaje, 1, Integer.MAX_VALUE);
    }

    /** Lee un decimal. Acepta "1500000", "1500000.50" o "1500000,50". */
    public BigDecimal leerDecimal(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje).replace(" ", "").replace("$", "").replace(',', '.');
            try {
                BigDecimal numero = new BigDecimal(valor);
                if (numero.signum() >= 0) {
                    return numero;
                }
                error("El valor no puede ser negativo.");
            } catch (NumberFormatException e) {
                error("Ingrese un número válido (sin separadores de miles).");
            }
        }
    }

    /** Lee una fecha yyyy-MM-dd. Si se deja vacía se usa la fecha por defecto. */
    public LocalDate leerFecha(String mensaje, LocalDate porDefecto) {
        while (true) {
            String valor = leerLinea(mensaje + " (AAAA-MM-DD, Enter = " + porDefecto + ")");
            if (valor.isEmpty()) {
                return porDefecto;
            }
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                error("Formato de fecha inválido. Ejemplo: 2025-03-15");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje + " (s/n)").toLowerCase();
            if (valor.equals("s") || valor.equals("si") || valor.equals("sí")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("no")) {
                return false;
            }
            error("Responda 's' o 'n'.");
        }
    }

    /** Muestra las opciones de un enum numeradas y devuelve la elegida. */
    public <E extends Enum<E>> E elegir(String mensaje, E[] valores) {
        for (int i = 0; i < valores.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, valores[i]);
        }
        return valores[leerEntero(mensaje, 1, valores.length) - 1];
    }

    public void titulo(String texto) {
        String linea = "═".repeat(Math.max(40, texto.length() + 4));
        System.out.println();
        System.out.println(color(CIAN, linea));
        System.out.println(color(CIAN, "  " + texto));
        System.out.println(color(CIAN, linea));
    }

    public void subtitulo(String texto) {
        System.out.println();
        System.out.println(color(AMARILLO, "── " + texto + " ──"));
    }

    public void exito(String texto) {
        System.out.println(color(VERDE, "✔ " + texto));
    }

    public void error(String texto) {
        System.out.println(color(ROJO, "✘ " + texto));
    }

    public void info(String texto) {
        System.out.println(texto);
    }
}
