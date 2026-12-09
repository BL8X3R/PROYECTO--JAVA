package com.crediya.ui;

import com.crediya.repositorio.RepositorioFactory;

public class MenuPrincipal extends MenuBase {

    public MenuPrincipal(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        String modo = ctx.modo() == RepositorioFactory.Modo.BASE_DATOS ? "MySQL + archivos" : "solo archivos";
        return "CREDIYA S.A.S. - Cobros de cartera  [" + modo + "]";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Empleados", "Clientes", "Préstamos", "Pagos", "Reportes"};
    }

    @Override
    protected String textoSalida() {
        return "Salir";
    }

    @Override
    protected void ejecutar(int opcion) {
        MenuBase submenu = switch (opcion) {
            case 1 -> new MenuEmpleados(ctx);
            case 2 -> new MenuClientes(ctx);
            case 3 -> new MenuPrestamos(ctx);
            case 4 -> new MenuPagos(ctx);
            default -> new MenuReportes(ctx);
        };
        submenu.iniciar();
    }
}
