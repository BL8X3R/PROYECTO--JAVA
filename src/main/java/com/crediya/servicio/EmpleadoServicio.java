package com.crediya.servicio;

import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.excepcion.ValidacionException;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.Rol;
import com.crediya.repositorio.Repositorio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Reglas de negocio del módulo de empleados. */
public class EmpleadoServicio {
    private final Repositorio<Empleado> repositorio;

    public EmpleadoServicio(Repositorio<Empleado> repositorio) {
        this.repositorio = repositorio;
    }

    public Empleado registrar(String nombre, String documento, Rol rol, String correo, BigDecimal salario) {
        String doc = Validador.documento(documento);
        if (buscarPorDocumento(doc).isPresent()) {
            throw new ValidacionException("Ya existe un empleado con documento " + doc);
        }
        if (rol == null) {
            throw new ValidacionException("El rol es obligatorio.");
        }
        Empleado empleado = new Empleado(0, Validador.texto(nombre, "nombre"), doc, rol,
                Validador.correo(correo),
                Validador.positivo(salario, "salario").setScale(2, RoundingMode.HALF_UP));
        return repositorio.guardar(empleado);
    }

    public List<Empleado> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparingInt(Empleado::getId))
                .toList();
    }

    public Empleado obtener(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Empleado", id));
    }

    public Optional<Empleado> buscarPorDocumento(String documento) {
        return repositorio.listar().stream()
                .filter(e -> e.getDocumento().equalsIgnoreCase(documento.trim()))
                .findFirst();
    }

    public List<Empleado> listarPorRol(Rol rol) {
        return listar().stream().filter(e -> e.getRol() == rol).toList();
    }
}
