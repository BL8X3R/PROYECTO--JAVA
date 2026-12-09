package com.crediya.servicio;

import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.Prestamo;
import com.crediya.modelo.Rol;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Carga datos de ejemplo (solo si no hay empleados registrados). Fechas relativas a hoy. */
public final class DatosDemo {

    private DatosDemo() {
    }

    public static boolean cargarSiVacio(EmpleadoServicio empleados, ClienteServicio clientes,
                                        PrestamoServicio prestamos, PagoServicio pagos) {
        if (!empleados.listar().isEmpty()) {
            return false;
        }
        LocalDate hoy = LocalDate.now();

        Empleado ana = empleados.registrar("Ana María Gómez", "1098765432", Rol.ASESOR,
                "ana.gomez@crediya.com", new BigDecimal("2800000"));
        Empleado carlos = empleados.registrar("Carlos Pérez", "1012345678", Rol.COBRADOR,
                "carlos.perez@crediya.com", new BigDecimal("2300000"));
        empleados.registrar("Laura Rincón", "52123456", Rol.ADMINISTRADOR,
                "laura.rincon@crediya.com", new BigDecimal("4500000"));

        Cliente c1 = clientes.registrar("Juan Rodríguez", "1001001001", "juan.rodriguez@mail.com", "3001234567");
        Cliente c2 = clientes.registrar("María Fernanda López", "1002002002", "mafe.lopez@mail.com", "3109876543");
        Cliente c3 = clientes.registrar("Pedro Martínez", "1003003003", "pedro.martinez@mail.com", "3204567890");
        Cliente c4 = clientes.registrar("Sofía Herrera", "1004004004", "sofia.herrera@mail.com", "3157654321");
        Cliente c5 = clientes.registrar("Andrés Castillo", "1005005005", "andres.castillo@mail.com", "3012223344");

        // Vencido y en mora: 12 cuotas, empezó hace 14 meses, pagó 8.
        crearConPagos(prestamos, pagos, c1, ana, "1000000", "2.0", 12, hoy.minusMonths(14), 8);
        // Pagado completamente.
        crearConPagos(prestamos, pagos, c2, ana, "500000", "1.5", 6, hoy.minusMonths(7), 6);
        // Al día.
        crearConPagos(prestamos, pagos, c3, carlos, "2000000", "2.5", 24, hoy.minusMonths(5), 5);
        // En mora (no vencido): debía 6 cuotas, pagó 2.
        crearConPagos(prestamos, pagos, c4, carlos, "800000", "3.0", 10, hoy.minusMonths(6), 2);
        // Recién otorgado.
        crearConPagos(prestamos, pagos, c5, ana, "3000000", "1.8", 36, hoy.minusDays(10), 0);
        // Segundo préstamo del cliente 1, al día.
        crearConPagos(prestamos, pagos, c1, carlos, "1500000", "2.0", 12, hoy.minusMonths(3), 3);
        return true;
    }

    private static void crearConPagos(PrestamoServicio prestamos, PagoServicio pagos, Cliente c, Empleado e,
                                      String monto, String interes, int cuotas, LocalDate inicio, int cuotasPagadas) {
        Prestamo p = prestamos.crear(c.getId(), e.getId(), new BigDecimal(monto), new BigDecimal(interes),
                cuotas, inicio);
        for (int i = 1; i <= cuotasPagadas; i++) {
            BigDecimal abono = i == cuotas ? p.getSaldoPendiente() : p.getValorCuota().min(p.getSaldoPendiente());
            p = pagos.registrarPago(p.getId(), abono, inicio.plusMonths(i));
        }
    }
}
