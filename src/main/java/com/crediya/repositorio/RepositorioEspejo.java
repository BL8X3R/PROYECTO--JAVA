package com.crediya.repositorio;

import com.crediya.modelo.Identificable;
import com.crediya.repositorio.archivo.ArchivoRepositorio;

import java.util.List;
import java.util.Optional;

/**
 * Patrón Decorator: usa MySQL como repositorio principal y, después de cada escritura,
 * vuelca el contenido completo al archivo .txt para que ambos medios queden sincronizados.
 */
public class RepositorioEspejo<T extends Identificable> implements Repositorio<T> {
    private final Repositorio<T> principal;
    private final ArchivoRepositorio<T> espejo;

    public RepositorioEspejo(Repositorio<T> principal, ArchivoRepositorio<T> espejo) {
        this.principal = principal;
        this.espejo = espejo;
    }

    /**
     * Si la tabla está vacía y el archivo tiene datos, los importa a MySQL conservando los ids.
     * Luego deja el archivo igual a la base de datos.
     *
     * @return cantidad de registros importados
     */
    public int inicializar() {
        int importados = 0;
        if (principal.listar().isEmpty()) {
            for (T entidad : espejo.listar()) {
                principal.guardar(entidad);
                importados++;
            }
        }
        sincronizar();
        return importados;
    }

    @Override
    public T guardar(T entidad) {
        T guardada = principal.guardar(entidad);
        sincronizar();
        return guardada;
    }

    @Override
    public void actualizar(T entidad) {
        principal.actualizar(entidad);
        sincronizar();
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return principal.buscarPorId(id);
    }

    @Override
    public List<T> listar() {
        return principal.listar();
    }

    private void sincronizar() {
        espejo.reemplazarTodo(principal.listar());
    }
}
