package com.crediya.modelo;

import java.math.BigDecimal;

/** Empleado de CrediYa que gestiona préstamos. */
public class Empleado extends Persona {
    private Rol rol;
    private BigDecimal salario;

    public Empleado(int id, String nombre, String documento, Rol rol, String correo, BigDecimal salario) {
        super(id, nombre, documento, correo);
        this.rol = rol;
        this.salario = salario;
    }

    @Override
    public String getTipo() {
        return "Empleado";
    }

    @Override
    public String getDetalle() {
        return String.format("Rol: %s | Salario: $%,.2f", rol, salario);
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }
}
