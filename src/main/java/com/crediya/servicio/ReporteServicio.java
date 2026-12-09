package com.crediya.servicio;

import com.crediya.excepcion.PersistenciaException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Módulo de reportes: todas las consultas usan expresiones lambda y Stream API. */
public class ReporteServicio {
    private final PrestamoServicio prestamoServicio;
    private final PagoServicio pagoServicio;
    private final ClienteServicio clienteServicio;
    private final EmpleadoServicio empleadoServicio;

    public record ClienteMoroso(Cliente cliente, List<Prestamo> prestamosEnMora, BigDecimal montoEnMora,
                                BigDecimal saldoTotal) {
    }

    public record ResumenCartera(long totalPrestamos, long activos, long pagados, long vencidos,
                                 BigDecimal capitalPrestado, BigDecimal totalAPagar, BigDecimal totalRecaudado,
                                 BigDecimal saldoPendiente) {
    }

    public record Deudor(Cliente cliente, long prestamosActivos, BigDecimal saldo) {
    }

    public ReporteServicio(PrestamoServicio prestamoServicio, PagoServicio pagoServicio,
                           ClienteServicio clienteServicio, EmpleadoServicio empleadoServicio) {
        this.prestamoServicio = prestamoServicio;
        this.pagoServicio = pagoServicio;
        this.clienteServicio = clienteServicio;
        this.empleadoServicio = empleadoServicio;
    }

    /** Filtro genérico de préstamos con cualquier condición (lambda). */
    public List<Prestamo> filtrarPrestamos(Predicate<Prestamo> condicion) {
        return prestamoServicio.listar().stream().filter(condicion).toList();
    }

    public List<Prestamo> prestamosActivos() {
        return filtrarPrestamos(Prestamo::isActivo);
    }

    public List<Prestamo> prestamosVencidos(LocalDate fecha) {
        return prestamoServicio.listar().stream()
                .filter(p -> p.isVencido(fecha))
                .sorted(Comparator.comparing(Prestamo::getFechaVencimiento))
                .toList();
    }

    /** Clientes con al menos un préstamo en mora (pagaron menos de lo exigible a la fecha). */
    public List<ClienteMoroso> clientesMorosos(LocalDate fecha) {
        Map<Integer, List<Prestamo>> enMoraPorCliente = prestamoServicio.listar().stream()
                .filter(p -> p.isEnMora(fecha))
                .collect(Collectors.groupingBy(Prestamo::getClienteId));

        return enMoraPorCliente.entrySet().stream()
                .map(e -> new ClienteMoroso(
                        clienteServicio.obtener(e.getKey()),
                        e.getValue(),
                        sumar(e.getValue(), p -> p.montoEnMora(fecha)),
                        sumar(e.getValue(), Prestamo::getSaldoPendiente)))
                .sorted(Comparator.comparing(ClienteMoroso::montoEnMora).reversed())
                .toList();
    }

    /** Saldo pendiente de la cartera agrupado por el empleado que otorgó el préstamo. */
    public Map<String, BigDecimal> carteraPorEmpleado() {
        Map<Integer, String> nombres = empleadoServicio.listar().stream()
                .collect(Collectors.toMap(Empleado::getId, Empleado::getNombre));
        return prestamosActivos().stream()
                .collect(Collectors.groupingBy(
                        p -> nombres.getOrDefault(p.getEmpleadoId(), "Empleado #" + p.getEmpleadoId()),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Prestamo::getSaldoPendiente, BigDecimal::add)));
    }

    /** Clientes con mayor saldo pendiente. */
    public List<Deudor> topDeudores(int limite) {
        return prestamosActivos().stream()
                .collect(Collectors.groupingBy(Prestamo::getClienteId))
                .entrySet().stream()
                .map(e -> new Deudor(clienteServicio.obtener(e.getKey()), e.getValue().size(),
                        sumar(e.getValue(), Prestamo::getSaldoPendiente)))
                .sorted(Comparator.comparing(Deudor::saldo).reversed())
                .limit(limite)
                .toList();
    }

    public List<Pago> pagosEntre(LocalDate desde, LocalDate hasta) {
        return pagoServicio.listarTodos().stream()
                .filter(p -> !p.getFechaPago().isBefore(desde) && !p.getFechaPago().isAfter(hasta))
                .sorted(Comparator.comparing(Pago::getFechaPago))
                .toList();
    }

    public ResumenCartera resumen(LocalDate fecha) {
        List<Prestamo> todos = prestamoServicio.listar();
        Map<EstadoPrestamo, Long> porEstado = todos.stream()
                .collect(Collectors.groupingBy(Prestamo::getEstado, Collectors.counting()));
        return new ResumenCartera(
                todos.size(),
                porEstado.getOrDefault(EstadoPrestamo.PENDIENTE, 0L),
                porEstado.getOrDefault(EstadoPrestamo.PAGADO, 0L),
                todos.stream().filter(p -> p.isVencido(fecha)).count(),
                sumar(todos, Prestamo::getMonto),
                sumar(todos, Prestamo::getMontoTotal),
                pagoServicio.listarTodos().stream().map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add),
                sumar(todos, Prestamo::getSaldoPendiente));
    }

    /** Genera un archivo de texto con el resumen, vencidos y morosos. */
    public Path exportarReporte(Path directorio, LocalDate fecha) {
        ResumenCartera r = resumen(fecha);
        List<String> lineas = new ArrayList<>();
        lineas.add("REPORTE DE CARTERA - CREDIYA S.A.S.");
        lineas.add("Generado: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        lineas.add("Fecha de corte: " + fecha);
        lineas.add("");
        lineas.add("== RESUMEN ==");
        lineas.add(String.format("Préstamos: %d (activos %d, pagados %d, vencidos %d)",
                r.totalPrestamos(), r.activos(), r.pagados(), r.vencidos()));
        lineas.add(String.format("Capital prestado: $%,.2f", r.capitalPrestado()));
        lineas.add(String.format("Total a recaudar: $%,.2f", r.totalAPagar()));
        lineas.add(String.format("Total recaudado:  $%,.2f", r.totalRecaudado()));
        lineas.add(String.format("Saldo pendiente:  $%,.2f", r.saldoPendiente()));
        lineas.add("");
        lineas.add("== PRÉSTAMOS VENCIDOS ==");
        prestamosVencidos(fecha).forEach(p -> lineas.add(String.format(
                "#%d | %s | venció %s | saldo $%,.2f", p.getId(), nombreCliente(p.getClienteId()),
                p.getFechaVencimiento(), p.getSaldoPendiente())));
        lineas.add("");
        lineas.add("== CLIENTES MOROSOS ==");
        clientesMorosos(fecha).forEach(m -> lineas.add(String.format(
                "%s (doc %s) | préstamos en mora: %s | en mora $%,.2f | saldo $%,.2f",
                m.cliente().getNombre(), m.cliente().getDocumento(),
                m.prestamosEnMora().stream().map(p -> "#" + p.getId()).collect(Collectors.joining(", ")),
                m.montoEnMora(), m.saldoTotal())));
        lineas.add("");
        lineas.add("== CARTERA POR EMPLEADO ==");
        carteraPorEmpleado().forEach((empleado, saldo) -> lineas.add(String.format("%s: $%,.2f", empleado, saldo)));

        Path archivo = directorio.resolve("reporte_cartera.txt");
        try {
            Files.createDirectories(directorio);
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
            return archivo;
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir el reporte", e);
        }
    }

    private String nombreCliente(int clienteId) {
        return clienteServicio.buscar(clienteId).map(Cliente::getNombre).orElse("Cliente #" + clienteId);
    }

    private static <T> BigDecimal sumar(List<T> lista, Function<T, BigDecimal> campo) {
        return lista.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
