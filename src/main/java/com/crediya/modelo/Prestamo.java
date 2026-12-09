package com.crediya.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Préstamo otorgado a un cliente y gestionado por un empleado.
 * La tasa de interés es mensual (en porcentaje). Las cuotas vencen cada mes
 * a partir de la fecha de inicio.
 */
public class Prestamo implements Identificable {
    private int id;
    private int clienteId;
    private int empleadoId;
    private BigDecimal monto;
    private BigDecimal interes;
    private int cuotas;
    private LocalDate fechaInicio;
    private EstadoPrestamo estado;
    private BigDecimal montoTotal;
    private BigDecimal valorCuota;
    private BigDecimal saldoPendiente;

    public Prestamo(int id, int clienteId, int empleadoId, BigDecimal monto, BigDecimal interes, int cuotas,
                    LocalDate fechaInicio, EstadoPrestamo estado, BigDecimal montoTotal, BigDecimal valorCuota,
                    BigDecimal saldoPendiente) {
        this.id = id;
        this.clienteId = clienteId;
        this.empleadoId = empleadoId;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.montoTotal = montoTotal;
        this.valorCuota = valorCuota;
        this.saldoPendiente = saldoPendiente;
    }

    /** Fecha en que vence la última cuota. */
    public LocalDate getFechaVencimiento() {
        return fechaInicio.plusMonths(cuotas);
    }

    public boolean isActivo() {
        return estado == EstadoPrestamo.PENDIENTE;
    }

    /** Un préstamo está vencido si sigue pendiente y ya pasó la fecha de la última cuota. */
    public boolean isVencido(LocalDate fecha) {
        return isActivo() && fecha.isAfter(getFechaVencimiento());
    }

    /** Número de cuotas que ya deberían estar pagadas a la fecha indicada. */
    public int cuotasExigibles(LocalDate fecha) {
        if (fecha.isBefore(fechaInicio)) {
            return 0;
        }
        long meses = ChronoUnit.MONTHS.between(fechaInicio, fecha);
        return (int) Math.min(cuotas, meses);
    }

    public BigDecimal getTotalPagado() {
        return montoTotal.subtract(saldoPendiente);
    }

    /** Valor que el cliente debería haber pagado a la fecha indicada. */
    public BigDecimal montoExigible(LocalDate fecha) {
        int exigibles = cuotasExigibles(fecha);
        if (exigibles >= cuotas) {
            return montoTotal; // evita diferencias de centavos por el redondeo de la cuota
        }
        return valorCuota.multiply(BigDecimal.valueOf(exigibles)).min(montoTotal);
    }

    /** Diferencia entre lo exigible y lo pagado (nunca negativa). */
    public BigDecimal montoEnMora(LocalDate fecha) {
        if (!isActivo()) {
            return BigDecimal.ZERO;
        }
        return montoExigible(fecha).subtract(getTotalPagado()).max(BigDecimal.ZERO);
    }

    public boolean isEnMora(LocalDate fecha) {
        return montoEnMora(fecha).signum() > 0;
    }

    /** Descuenta un abono del saldo y marca el préstamo como pagado si queda en cero. */
    public void aplicarAbono(BigDecimal abono) {
        if (abono == null || abono.signum() <= 0) {
            throw new IllegalArgumentException("El abono debe ser mayor que cero");
        }
        saldoPendiente = saldoPendiente.subtract(abono);
        if (saldoPendiente.signum() <= 0) {
            saldoPendiente = BigDecimal.ZERO.setScale(2);
            estado = EstadoPrestamo.PAGADO;
        }
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public int getCuotas() {
        return cuotas;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public void setEstado(EstadoPrestamo estado) {
        this.estado = estado;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public BigDecimal getValorCuota() {
        return valorCuota;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(BigDecimal saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    @Override
    public String toString() {
        return String.format("Préstamo #%d | Cliente %d | Monto $%,.2f | Total $%,.2f | Saldo $%,.2f | %s",
                id, clienteId, monto, montoTotal, saldoPendiente, estado);
    }
}
