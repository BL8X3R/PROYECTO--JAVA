package com.crediya.ui;

import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Persona;
import com.crediya.modelo.Prestamo;
import com.crediya.servicio.ClienteServicio;
import com.crediya.servicio.EmpleadoServicio;
import com.crediya.servicio.PrestamoServicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.crediya.ui.Formato.corto;
import static com.crediya.ui.Formato.moneda;

/** Impresión de listados en forma de tabla. */
public class Tablas {
    private final ClienteServicio clientes;
    private final EmpleadoServicio empleados;
    private final PrestamoServicio prestamos;

    public Tablas(ClienteServicio clientes, EmpleadoServicio empleados, PrestamoServicio prestamos) {
        this.clientes = clientes;
        this.empleados = empleados;
        this.prestamos = prestamos;
    }

    private static boolean vacia(List<?> lista) {
        if (lista.isEmpty()) {
            System.out.println("  (sin registros)");
            return true;
        }
        return false;
    }

    /** Ficha polimórfica: funciona igual para empleados y clientes. */
    public void ficha(Persona persona) {
        System.out.println("  Tipo:      " + persona.getTipo());
        System.out.println("  Id:        " + persona.getId());
        System.out.println("  Nombre:    " + persona.getNombre());
        System.out.println("  Documento: " + persona.getDocumento());
        System.out.println("  Correo:    " + persona.getCorreo());
        System.out.println("  Detalle:   " + persona.getDetalle());
    }

    public void empleados(List<Empleado> lista) {
        if (vacia(lista)) return;
        String f = "%-4s %-24s %-12s %-14s %-28s %16s%n";
        System.out.printf(f, "ID", "NOMBRE", "DOCUMENTO", "ROL", "CORREO", "SALARIO");
        lista.forEach(e -> System.out.printf(f, e.getId(), corto(e.getNombre(), 24), e.getDocumento(),
                e.getRol(), corto(e.getCorreo(), 28), moneda(e.getSalario())));
    }

    public void clientes(List<Cliente> lista) {
        if (vacia(lista)) return;
        String f = "%-4s %-24s %-12s %-28s %-14s%n";
        System.out.printf(f, "ID", "NOMBRE", "DOCUMENTO", "CORREO", "TELÉFONO");
        lista.forEach(c -> System.out.printf(f, c.getId(), corto(c.getNombre(), 24), c.getDocumento(),
                corto(c.getCorreo(), 28), c.getTelefono()));
    }

    public void prestamos(List<Prestamo> lista) {
        if (vacia(lista)) return;
        LocalDate hoy = LocalDate.now();
        Map<Integer, String> nombresClientes = clientes.listar().stream()
                .collect(Collectors.toMap(Cliente::getId, Cliente::getNombre));
        Map<Integer, String> nombresEmpleados = empleados.listar().stream()
                .collect(Collectors.toMap(Empleado::getId, Empleado::getNombre));
        String f = "%-4s %-20s %-16s %15s %7s %6s %-10s %15s %15s %-10s%n";
        System.out.printf(f, "ID", "CLIENTE", "EMPLEADO", "MONTO", "INT/MES", "CUOT", "INICIO",
                "CUOTA", "SALDO", "ESTADO");
        lista.forEach(p -> System.out.printf(f, p.getId(),
                corto(nombresClientes.getOrDefault(p.getClienteId(), "#" + p.getClienteId()), 20),
                corto(nombresEmpleados.getOrDefault(p.getEmpleadoId(), "#" + p.getEmpleadoId()), 16),
                moneda(p.getMonto()), p.getInteres().toPlainString() + "%", p.getCuotas(), p.getFechaInicio(),
                moneda(p.getValorCuota()), moneda(p.getSaldoPendiente()),
                p.getEstado() + (p.isVencido(hoy) ? "*" : "")));
        if (lista.stream().anyMatch(p -> p.isVencido(hoy))) {
            System.out.println("  * préstamo vencido");
        }
    }

    public void detallePrestamo(Prestamo p) {
        LocalDate hoy = LocalDate.now();
        System.out.println("  Préstamo #" + p.getId());
        System.out.println("  Cliente:          " + nombreCliente(p.getClienteId()) + " (id " + p.getClienteId() + ")");
        System.out.println("  Empleado:         " + nombreEmpleado(p.getEmpleadoId()) + " (id " + p.getEmpleadoId() + ")");
        System.out.println("  Monto prestado:   " + moneda(p.getMonto()));
        System.out.println("  Interés mensual:  " + Formato.porcentaje(p.getInteres()));
        System.out.println("  Cuotas:           " + p.getCuotas() + " de " + moneda(p.getValorCuota()));
        System.out.println("  Monto total:      " + moneda(p.getMontoTotal()));
        System.out.println("  Total pagado:     " + moneda(p.getTotalPagado()));
        System.out.println("  Saldo pendiente:  " + moneda(p.getSaldoPendiente()));
        System.out.println("  Fecha inicio:     " + p.getFechaInicio());
        System.out.println("  Vencimiento:      " + p.getFechaVencimiento());
        System.out.println("  Estado:           " + p.getEstado()
                + (p.isVencido(hoy) ? " (VENCIDO)" : "")
                + (p.isEnMora(hoy) ? " - en mora " + moneda(p.montoEnMora(hoy)) : ""));
    }

    public void pagos(List<Pago> lista) {
        if (vacia(lista)) return;
        Map<Integer, String> clientePorPrestamo = prestamos.listar().stream()
                .collect(Collectors.toMap(Prestamo::getId, p -> nombreCliente(p.getClienteId())));
        String f = "%-5s %-9s %-22s %-12s %15s%n";
        System.out.printf(f, "ID", "PRÉSTAMO", "CLIENTE", "FECHA", "MONTO");
        lista.forEach(p -> System.out.printf(f, p.getId(), "#" + p.getPrestamoId(),
                corto(clientePorPrestamo.getOrDefault(p.getPrestamoId(), "-"), 22), p.getFechaPago(),
                moneda(p.getMonto())));
    }

    private String nombreCliente(int id) {
        return clientes.buscar(id).map(Cliente::getNombre).orElse("Cliente #" + id);
    }

    private String nombreEmpleado(int id) {
        return empleados.listar().stream()
                .filter(e -> e.getId() == id)
                .map(Empleado::getNombre)
                .findFirst()
                .orElse("Empleado #" + id);
    }
}
