package com.crediya.servicio;

import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.excepcion.ValidacionException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Reglas de negocio del módulo de clientes. */
public class ClienteServicio {
    private final Repositorio<Cliente> repositorio;
    private final Repositorio<Prestamo> prestamos;

    public ClienteServicio(Repositorio<Cliente> repositorio, Repositorio<Prestamo> prestamos) {
        this.repositorio = repositorio;
        this.prestamos = prestamos;
    }

    public Cliente registrar(String nombre, String documento, String correo, String telefono) {
        String doc = Validador.documento(documento);
        if (buscarPorDocumento(doc).isPresent()) {
            throw new ValidacionException("Ya existe un cliente con documento " + doc);
        }
        Cliente cliente = new Cliente(0, Validador.texto(nombre, "nombre"), doc,
                Validador.correo(correo), Validador.telefono(telefono));
        return repositorio.guardar(cliente);
    }

    public List<Cliente> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparingInt(Cliente::getId))
                .toList();
    }

    public Cliente obtener(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Cliente", id));
    }

    public Optional<Cliente> buscar(int id) {
        return repositorio.buscarPorId(id);
    }

    public Optional<Cliente> buscarPorDocumento(String documento) {
        return repositorio.listar().stream()
                .filter(c -> c.getDocumento().equalsIgnoreCase(documento.trim()))
                .findFirst();
    }

    /** Búsqueda parcial por nombre (sin distinguir mayúsculas). */
    public List<Cliente> buscarPorNombre(String texto) {
        String filtro = texto.trim().toLowerCase();
        return listar().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(filtro))
                .toList();
    }

    /** Préstamos asociados a un cliente. */
    public List<Prestamo> prestamosDeCliente(int clienteId) {
        obtener(clienteId);
        return prestamos.listar().stream()
                .filter(p -> p.getClienteId() == clienteId)
                .sorted(Comparator.comparing(Prestamo::getFechaInicio))
                .toList();
    }
}
