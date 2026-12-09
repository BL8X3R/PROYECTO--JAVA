package com.crediya.ui;

import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Prestamo;

import java.math.BigDecimal;
import java.util.List;

public class MenuClientes extends MenuBase {

    public MenuClientes(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "MÓDULO DE CLIENTES";
    }

    @Override
    protected String[] opciones() {
        return new String[]{"Registrar cliente", "Listar clientes", "Consultar cliente (id o documento)",
                "Buscar clientes por nombre", "Préstamos de un cliente"};
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> ctx.tablas().clientes(ctx.clientes().listar());
            case 3 -> ctx.tablas().ficha(consultar());
            case 4 -> ctx.tablas().clientes(ctx.clientes().buscarPorNombre(consola.leerTexto("Nombre o parte")));
            case 5 -> prestamosDeCliente();
            default -> { }
        }
    }

    private void registrar() {
        consola.subtitulo("Nuevo cliente");
        String nombre = consola.leerTexto("Nombre completo");
        String documento = consola.leerTexto("Documento");
        String correo = consola.leerTexto("Correo");
        String telefono = consola.leerTexto("Teléfono");
        Cliente c = ctx.clientes().registrar(nombre, documento, correo, telefono);
        consola.exito("Cliente registrado con id " + c.getId());
    }

    private Cliente consultar() {
        String valor = consola.leerTexto("Id o documento");
        return valor.matches("\\d{1,4}")
                ? ctx.clientes().obtener(Integer.parseInt(valor))
                : ctx.clientes().buscarPorDocumento(valor)
                    .orElseThrow(() -> new EntidadNoEncontradaException("No existe un cliente con documento " + valor));
    }

    private void prestamosDeCliente() {
        Cliente cliente = consultar();
        List<Prestamo> prestamos = ctx.clientes().prestamosDeCliente(cliente.getId());
        consola.subtitulo("Préstamos de " + cliente.getNombre());
        ctx.tablas().prestamos(prestamos);
        BigDecimal saldo = prestamos.stream().map(Prestamo::getSaldoPendiente).reduce(BigDecimal.ZERO, BigDecimal::add);
        consola.info("  Saldo total pendiente: " + Formato.moneda(saldo));
    }
}
