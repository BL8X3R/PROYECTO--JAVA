package com.crediya.repositorio;

import com.crediya.modelo.Identificable;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de persistencia (patrón Repository / DAO).
 * Los servicios dependen de esta abstracción y no de archivos o MySQL (inversión de dependencias).
 */
public interface Repositorio<T extends Identificable> {

    /** Guarda una entidad nueva. Si su id es 0 se le asigna uno. */
    T guardar(T entidad);

    void actualizar(T entidad);

    Optional<T> buscarPorId(int id);

    List<T> listar();
}
