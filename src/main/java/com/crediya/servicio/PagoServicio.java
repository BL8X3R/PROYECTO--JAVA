package com.crediya.servicio;

import com.crediya.excepcion.ValidacionException;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Reglas de negocio del módulo de pagos (abonos). */
public class PagoServicio {
    private final Repositorio<Pago> repositorio;
    private final PrestamoServicio prestamoServicio;

    public PagoServicio(Repositorio<Pago> repositorio, PrestamoServicio prestamoServicio) {
        this.repositorio = repositorio;
        this.prestamoServicio = prestamoServicio;
    }

    /**
     * Registra un abono, descuenta el saldo del préstamo y lo marca como PAGADO si queda en cero.
     *
     * @return el préstamo con el saldo actualizado
     */
    public Prestamo registrarPago(int prestamoId, BigDecimal monto, LocalDate fecha) {
        Prestamo prestamo = prestamoServicio.obtener(prestamoId);
        if (!prestamo.isActivo()) {
            throw new ValidacionException("El préstamo #" + prestamoId + " ya está pagado.");
        }
        BigDecimal abono = Validador.positivo(monto, "monto").setScale(2, RoundingMode.HALF_UP);
        if (abono.compareTo(prestamo.getSaldoPendiente()) > 0) {
            throw new ValidacionException(String.format(
                    "El abono ($%,.2f) supera el saldo pendiente ($%,.2f).", abono, prestamo.getSaldoPendiente()));
        }
        if (fecha == null || fecha.isBefore(prestamo.getFechaInicio())) {
            throw new ValidacionException("La fecha de pago no puede ser anterior al inicio del préstamo ("
                    + prestamo.getFechaInicio() + ").");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de pago no puede estar en el futuro.");
        }
        repositorio.guardar(new Pago(0, prestamoId, fecha, abono));
        prestamo.aplicarAbono(abono);
        prestamoServicio.actualizar(prestamo);
        return prestamo;
    }

    /** Histórico de pagos de un préstamo, del más antiguo al más reciente. */
    public List<Pago> historial(int prestamoId) {
        prestamoServicio.obtener(prestamoId);
        return repositorio.listar().stream()
                .filter(p -> p.getPrestamoId() == prestamoId)
                .sorted(Comparator.comparing(Pago::getFechaPago).thenComparingInt(Pago::getId))
                .toList();
    }

    /** Histórico general de pagos, del más reciente al más antiguo. */
    public List<Pago> listarTodos() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Pago::getFechaPago).thenComparingInt(Pago::getId).reversed())
                .toList();
    }
}
