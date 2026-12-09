package com.crediya.ui;

import com.crediya.modelo.Empleado;
import com.crediya.modelo.Rol;

public class MenuEmpleados extends MenuBase {

    public MenuEmpleados(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "MÓDULO DE EMPLEADOS";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Registrar empleado", "Listar empleados", "Consultar empleado (id o documento)",
                "Listar empleados por rol"};
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> ctx.tablas().empleados(ctx.empleados().listar());
            case 3 -> consultar();
            case 4 -> {
                Rol rol = consola.elegir("Rol", Rol.values());
                ctx.tablas().empleados(ctx.empleados().listarPorRol(rol));
            }
            default -> { }
        }
    }

    private void registrar() {
        consola.subtitulo("Nuevo empleado");
        String nombre = consola.leerTexto("Nombre completo");
        String documento = consola.leerTexto("Documento");
        Rol rol = consola.elegir("Rol", Rol.values());
        String correo = consola.leerTexto("Correo");
        var salario = consola.leerDecimal("Salario");
        Empleado e = ctx.empleados().registrar(nombre, documento, rol, correo, salario);
        consola.exito("Empleado registrado con id " + e.getId());
    }

    private void consultar() {
        String valor = consola.leerTexto("Id o documento");
        Empleado e = valor.matches("\\d{1,4}")
                ? ctx.empleados().obtener(Integer.parseInt(valor))
                : ctx.empleados().buscarPorDocumento(valor)
                    .orElseThrow(() -> new com.crediya.excepcion.EntidadNoEncontradaException(
                            "No existe un empleado con documento " + valor));
        ctx.tablas().ficha(e);
    }
}
