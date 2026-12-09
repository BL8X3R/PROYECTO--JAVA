package com.crediya.ui;

import com.crediya.excepcion.CrediYaException;

/**
 * Patrón Template Method: define el ciclo de todos los menús (mostrar, leer opción, ejecutar,
 * manejar errores). Cada submenú solo indica su título, sus opciones y qué hace cada una.
 */
public abstract class MenuBase {
    protected final Contexto ctx;
    protected final Consola consola;

    protected MenuBase(Contexto ctx) {
        this.ctx = ctx;
        this.consola = ctx.consola();
    }

    protected abstract String titulo();

    protected abstract String[] opciones();

    protected abstract void ejecutar(int opcion);

    protected String textoSalida() {
        return "Volver al menú principal";
    }

    public final void iniciar() {
        while (true) {
            consola.titulo(titulo());
            String[] opciones = opciones();
            for (int i = 0; i < opciones.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, opciones[i]);
            }
            System.out.printf("  0. %s%n", textoSalida());
            int opcion = consola.leerEntero("Seleccione una opción", 0, opciones.length);
            if (opcion == 0) {
                return;
            }
            try {
                ejecutar(opcion);
            } catch (CrediYaException e) {
                consola.error(e.getMessage());
            }
        }
    }
}
