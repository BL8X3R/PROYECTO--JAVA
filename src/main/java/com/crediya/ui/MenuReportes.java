package com.crediya.ui;

import com.crediya.modelo.Pago;
import com.crediya.servicio.ReporteServicio.ClienteMoroso;
import com.crediya.servicio.ReporteServicio.ResumenCartera;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.crediya.ui.Formato.corto;
import static com.crediya.ui.Formato.moneda;

public class MenuReportes extends MenuBase {

    public MenuReportes(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "MÓDULO DE REPORTES";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Resumen de cartera", "Préstamos activos", "Préstamos vencidos", "Clientes morosos",
                "Cartera por empleado", "Top 5 clientes con mayor deuda", "Pagos en un rango de fechas",
                "Préstamos con monto mayor a un valor", "Exportar reporte a archivo"};
    }

    @Override
    protected void ejecutar(int opcion) {
        LocalDate hoy = LocalDate.now();
        switch (opcion) {
            case 1 -> resumen(hoy);
            case 2 -> ctx.tablas().prestamos(ctx.reportes().prestamosActivos());
            case 3 -> ctx.tablas().prestamos(ctx.reportes().prestamosVencidos(hoy));
            case 4 -> morosos(hoy);
            case 5 -> carteraPorEmpleado();
            case 6 -> topDeudores();
            case 7 -> pagosEnRango(hoy);
            case 8 -> {
                BigDecimal minimo = consola.leerDecimal("Monto mínimo");
                ctx.tablas().prestamos(ctx.reportes().filtrarPrestamos(p -> p.getMonto().compareTo(minimo) > 0));
            }
            case 9 -> {
                Path archivo = ctx.reportes().exportarReporte(ctx.configuracion().getDirectorioDatos(), hoy);
                consola.exito("Reporte generado en " + archivo.toAbsolutePath());
            }
            default -> { }
        }
    }

    private void resumen(LocalDate hoy) {
        ResumenCartera r = ctx.reportes().resumen(hoy);
        consola.subtitulo("Resumen al " + hoy);
        consola.info(String.format("  Préstamos: %d  (activos %d | pagados %d | vencidos %d)",
                r.totalPrestamos(), r.activos(), r.pagados(), r.vencidos()));
        consola.info("  Capital prestado:   " + moneda(r.capitalPrestado()));
        consola.info("  Total a recaudar:   " + moneda(r.totalAPagar()));
        consola.info("  Total recaudado:    " + moneda(r.totalRecaudado()));
        consola.info("  Saldo de cartera:   " + moneda(r.saldoPendiente()));
    }

    private void morosos(LocalDate hoy) {
        List<ClienteMoroso> morosos = ctx.reportes().clientesMorosos(hoy);
        if (morosos.isEmpty()) {
            consola.exito("No hay clientes morosos.");
            return;
        }
        String f = "%-4s %-24s %-12s %-14s %-12s %15s %15s%n";
        System.out.printf(f, "ID", "CLIENTE", "DOCUMENTO", "TELÉFONO", "PRÉSTAMOS", "EN MORA", "SALDO");
        morosos.forEach(m -> System.out.printf(f, m.cliente().getId(), corto(m.cliente().getNombre(), 24),
                m.cliente().getDocumento(), m.cliente().getTelefono(),
                m.prestamosEnMora().stream().map(p -> "#" + p.getId()).collect(Collectors.joining(",")),
                moneda(m.montoEnMora()), moneda(m.saldoTotal())));
    }

    private void carteraPorEmpleado() {
        Map<String, BigDecimal> cartera = ctx.reportes().carteraPorEmpleado();
        if (cartera.isEmpty()) {
            consola.info("  (sin préstamos activos)");
            return;
        }
        cartera.forEach((empleado, saldo) -> System.out.printf("  %-28s %18s%n", empleado, moneda(saldo)));
    }

    private void topDeudores() {
        var deudores = ctx.reportes().topDeudores(5);
        if (deudores.isEmpty()) {
            consola.info("  (sin préstamos activos)");
            return;
        }
        String f = "%-4s %-24s %-10s %18s%n";
        System.out.printf(f, "ID", "CLIENTE", "ACTIVOS", "SALDO");
        deudores.forEach(d -> System.out.printf(f, d.cliente().getId(), corto(d.cliente().getNombre(), 24),
                d.prestamosActivos(), moneda(d.saldo())));
    }

    private void pagosEnRango(LocalDate hoy) {
        LocalDate desde = consola.leerFecha("Desde", hoy.withDayOfMonth(1));
        LocalDate hasta = consola.leerFecha("Hasta", hoy);
        List<Pago> pagos = ctx.reportes().pagosEntre(desde, hasta);
        ctx.tablas().pagos(pagos);
        BigDecimal total = pagos.stream().map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        consola.info("  Total recaudado en el periodo: " + moneda(total));
    }
}
