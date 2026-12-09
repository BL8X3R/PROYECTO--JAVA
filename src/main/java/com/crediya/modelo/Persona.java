package com.crediya.modelo;

import java.util.Objects;

/**
 * Clase abstracta con los datos comunes de empleados y clientes (herencia).
 * Cada subclase define su tipo y su detalle particular (polimorfismo).
 */
public abstract class Persona implements Identificable {
    private int id;
    private String nombre;
    private String documento;
    private String correo;

    protected Persona(int id, String nombre, String documento, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
    }

    /** Tipo de persona, p. ej. "Empleado" o "Cliente". */
    public abstract String getTipo();

    /** Información propia de cada subclase. */
    public abstract String getDetalle();

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return String.format("%s #%d | %s | Doc: %s | %s | %s",
                getTipo(), id, nombre, documento, correo, getDetalle());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Persona) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
