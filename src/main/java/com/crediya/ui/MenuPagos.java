package com.crediya.ui;

import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.crediya.ui.Formato.moneda;

public class MenuPagos extends MenuBase {

    public MenuPagos(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "MÓDULO DE PAGOS";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Registrar abono", "Histórico de pagos de un préstamo", "Histórico general de pagos"};
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> historial();
            case 3 -> ctx.tablas().pagos(ctx.pagos().listarTodos());
            default -> { }
        }
    }

    private void registrar() {
        consola.subtitulo("Préstamos activos");
        ctx.tablas().prestamos(ctx.reportes().prestamosActivos());
        Prestamo p = ctx.prestamos().obtener(consola.leerId("Id del préstamo"));
        consola.info("  Saldo pendiente: " + moneda(p.getSaldoPendiente())
                + " | Cuota: " + moneda(p.getValorCuota()));
        BigDecimal monto = consola.leerDecimal("Valor del abono");
        LocalDate fecha = consola.leerFecha("Fecha del pago", LocalDate.now());
        Prestamo actualizado = ctx.pagos().registrarPago(p.getId(), monto, fecha);
        consola.exito("Abono registrado. Nuevo saldo: " + moneda(actualizado.getSaldoPendiente())
                + " | Estado: " + actualizado.getEstado());
    }

    private void historial() {
        int id = consola.leerId("Id del préstamo");
        Prestamo p = ctx.prestamos().obtener(id);
        List<Pago> pagos = ctx.pagos().historial(id);
        consola.subtitulo("Pagos del préstamo #" + id);
        ctx.tablas().pagos(pagos);
        consola.info(String.format("  %d pagos | Total pagado: %s | Saldo: %s",
                pagos.size(), moneda(p.getTotalPagado()), moneda(p.getSaldoPendiente())));
    }
}
