package com.crediya.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Abono realizado a un préstamo. */
public class Pago implements Identificable {
    private int id;
    private int prestamoId;
    private LocalDate fechaPago;
    private BigDecimal monto;

    public Pago(int id, int prestamoId, LocalDate fechaPago, BigDecimal monto) {
        this.id = id;
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    @Override
    public String toString() {
        return String.format("Pago #%d | Préstamo %d | %s | $%,.2f", id, prestamoId, fechaPago, monto);
    }
}
