package com.crediya.ui;

import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;
import com.crediya.servicio.PrestamoServicio.Simulacion;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.crediya.ui.Formato.moneda;

public class MenuPrestamos extends MenuBase {

    public MenuPrestamos(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "MÓDULO DE PRÉSTAMOS";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Simular préstamo", "Crear préstamo", "Listar todos los préstamos",
                "Listar préstamos por estado", "Ver detalle de un préstamo", "Cambiar estado de un préstamo"};
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> simular();
            case 2 -> crear();
            case 3 -> ctx.tablas().prestamos(ctx.prestamos().listar());
            case 4 -> ctx.tablas().prestamos(ctx.prestamos().listarPorEstado(
                    consola.elegir("Estado", EstadoPrestamo.values())));
            case 5 -> ctx.tablas().detallePrestamo(ctx.prestamos().obtener(consola.leerId("Id del préstamo")));
            case 6 -> cambiarEstado();
            default -> { }
        }
    }

    private Simulacion pedirCondiciones() {
        BigDecimal monto = consola.leerDecimal("Monto a prestar");
        BigDecimal interes = consola.leerDecimal("Interés mensual (%)");
        int cuotas = consola.leerEntero("Número de cuotas mensuales", 1, 360);
        Simulacion s = ctx.prestamos().simular(monto, interes, cuotas);
        consola.subtitulo(ctx.prestamos().getCalculadora().getNombre());
        consola.info("  Monto:          " + moneda(s.monto()));
        consola.info("  Intereses:      " + moneda(s.intereses()));
        consola.info("  Total a pagar:  " + moneda(s.montoTotal()));
        consola.info("  Cuota mensual:  " + s.cuotas() + " x " + moneda(s.valorCuota()));
        return s;
    }

    private void simular() {
        consola.subtitulo("Simulación");
        pedirCondiciones();
    }

    private void crear() {
        consola.subtitulo("Nuevo préstamo");
        ctx.tablas().clientes(ctx.clientes().listar());
        int clienteId = consola.leerId("Id del cliente");
        ctx.clientes().obtener(clienteId);
        ctx.tablas().empleados(ctx.empleados().listar());
        int empleadoId = consola.leerId("Id del empleado que otorga el préstamo");
        ctx.empleados().obtener(empleadoId);
        Simulacion s = pedirCondiciones();
        LocalDate inicio = consola.leerFecha("Fecha de inicio", LocalDate.now());
        if (!consola.confirmar("¿Confirma la creación del préstamo?")) {
            consola.info("Operación cancelada.");
            return;
        }
        Prestamo p = ctx.prestamos().crear(clienteId, empleadoId, s.monto(), s.interes(), s.cuotas(), inicio);
        consola.exito("Préstamo #" + p.getId() + " creado. Total " + moneda(p.getMontoTotal())
                + " en " + p.getCuotas() + " cuotas de " + moneda(p.getValorCuota()));
    }

    private void cambiarEstado() {
        Prestamo p = ctx.prestamos().obtener(consola.leerId("Id del préstamo"));
        ctx.tablas().detallePrestamo(p);
        EstadoPrestamo nuevo = p.getEstado() == EstadoPrestamo.PENDIENTE ? EstadoPrestamo.PAGADO : EstadoPrestamo.PENDIENTE;
        String aviso = nuevo == EstadoPrestamo.PAGADO && p.getSaldoPendiente().signum() > 0
                ? " El saldo de " + moneda(p.getSaldoPendiente()) + " quedará en cero."
                : "";
        if (consola.confirmar("¿Cambiar estado a " + nuevo + "?" + aviso)) {
            Prestamo actualizado = ctx.prestamos().cambiarEstado(p.getId(), nuevo);
            consola.exito("Estado actualizado a " + actualizado.getEstado() + ". Saldo: "
                    + moneda(actualizado.getSaldoPendiente()));
        }
    }
}
