package com.crediya.servicio;

import com.crediya.calculo.CalculadoraInteres;
import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.excepcion.ValidacionException;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Reglas de negocio del módulo de préstamos. */
public class PrestamoServicio {
    public static final BigDecimal INTERES_MAXIMO = BigDecimal.valueOf(100);
    public static final int CUOTAS_MAXIMAS = 360;

    private final Repositorio<Prestamo> repositorio;
    private final Repositorio<Pago> pagos;
    private final ClienteServicio clienteServicio;
    private final EmpleadoServicio empleadoServicio;
    private final CalculadoraInteres calculadora;

    /** Resultado de una simulación de crédito. */
    public record Simulacion(BigDecimal monto, BigDecimal interes, int cuotas, BigDecimal montoTotal,
                             BigDecimal valorCuota, BigDecimal intereses) {
    }

    public PrestamoServicio(Repositorio<Prestamo> repositorio, Repositorio<Pago> pagos,
                            ClienteServicio clienteServicio, EmpleadoServicio empleadoServicio,
                            CalculadoraInteres calculadora) {
        this.repositorio = repositorio;
        this.pagos = pagos;
        this.clienteServicio = clienteServicio;
        this.empleadoServicio = empleadoServicio;
        this.calculadora = calculadora;
    }

    public Simulacion simular(BigDecimal monto, BigDecimal interes, int cuotas) {
        validarCondiciones(monto, interes, cuotas);
        BigDecimal total = calculadora.calcularMontoTotal(monto, interes, cuotas);
        return new Simulacion(monto, interes, cuotas, total, calculadora.calcularCuota(total, cuotas),
                total.subtract(monto));
    }

    public Prestamo crear(int clienteId, int empleadoId, BigDecimal monto, BigDecimal interes, int cuotas,
                          LocalDate fechaInicio) {
        clienteServicio.obtener(clienteId);
        empleadoServicio.obtener(empleadoId);
        if (fechaInicio == null) {
            throw new ValidacionException("La fecha de inicio es obligatoria.");
        }
        Simulacion s = simular(monto, interes, cuotas);
        Prestamo prestamo = new Prestamo(0, clienteId, empleadoId,
                monto.setScale(2, RoundingMode.HALF_UP), interes.setScale(2, RoundingMode.HALF_UP), cuotas,
                fechaInicio, EstadoPrestamo.PENDIENTE, s.montoTotal(), s.valorCuota(), s.montoTotal());
        return repositorio.guardar(prestamo);
    }

    private void validarCondiciones(BigDecimal monto, BigDecimal interes, int cuotas) {
        Validador.positivo(monto, "monto");
        if (interes == null || interes.signum() < 0 || interes.compareTo(INTERES_MAXIMO) > 0) {
            throw new ValidacionException("El interés mensual debe estar entre 0 y " + INTERES_MAXIMO + " %.");
        }
        if (cuotas < 1 || cuotas > CUOTAS_MAXIMAS) {
            throw new ValidacionException("Las cuotas deben estar entre 1 y " + CUOTAS_MAXIMAS + ".");
        }
    }

    public List<Prestamo> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparingInt(Prestamo::getId))
                .toList();
    }

    public List<Prestamo> listarPorEstado(EstadoPrestamo estado) {
        return listar().stream().filter(p -> p.getEstado() == estado).toList();
    }

    public Prestamo obtener(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Préstamo", id));
    }

    /**
     * Cambia el estado manualmente.
     * <ul>
     *   <li>PAGADO: cierra el préstamo y deja el saldo en cero (p. ej. condonación o pago por fuera).</li>
     *   <li>PENDIENTE: reabre el préstamo recalculando el saldo a partir de los pagos registrados.</li>
     * </ul>
     */
    public Prestamo cambiarEstado(int id, EstadoPrestamo nuevoEstado) {
        Prestamo prestamo = obtener(id);
        if (prestamo.getEstado() == nuevoEstado) {
            throw new ValidacionException("El préstamo ya está en estado " + nuevoEstado + ".");
        }
        if (nuevoEstado == EstadoPrestamo.PAGADO) {
            prestamo.setSaldoPendiente(BigDecimal.ZERO.setScale(2));
        } else {
            BigDecimal saldo = prestamo.getMontoTotal().subtract(totalPagado(id));
            if (saldo.signum() <= 0) {
                throw new ValidacionException("No se puede reabrir: los pagos registrados cubren el total.");
            }
            prestamo.setSaldoPendiente(saldo);
        }
        prestamo.setEstado(nuevoEstado);
        repositorio.actualizar(prestamo);
        return prestamo;
    }

    public BigDecimal totalPagado(int prestamoId) {
        return pagos.listar().stream()
                .filter(p -> p.getPrestamoId() == prestamoId)
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    void actualizar(Prestamo prestamo) {
        repositorio.actualizar(prestamo);
    }

    public CalculadoraInteres getCalculadora() {
        return calculadora;
    }
}
