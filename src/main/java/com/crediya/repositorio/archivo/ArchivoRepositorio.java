package com.crediya.repositorio.archivo;

import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.excepcion.PersistenciaException;
import com.crediya.excepcion.ValidacionException;
import com.crediya.modelo.Identificable;
import com.crediya.repositorio.Repositorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio basado en un archivo de texto plano (un registro por línea, campos separados por ';').
 * Mantiene los datos en un {@link LinkedHashMap} y reescribe el archivo en cada cambio.
 * Las subclases solo definen cómo convertir la entidad en línea y viceversa (Template Method).
 */
public abstract class ArchivoRepositorio<T extends Identificable> implements Repositorio<T> {
    protected static final String SEPARADOR = ";";

    private final Path archivo;
    private final Map<Integer, T> datos = new LinkedHashMap<>();

    protected ArchivoRepositorio(Path directorio, String nombreArchivo) {
        this.archivo = directorio.resolve(nombreArchivo);
        cargar();
    }

    protected abstract String encabezado();

    protected abstract String aLinea(T entidad);

    protected abstract T desdeCampos(String[] campos);

    private void cargar() {
        if (!Files.exists(archivo)) {
            return;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                try {
                    T entidad = desdeCampos(linea.split(SEPARADOR, -1));
                    datos.put(entidad.getId(), entidad);
                } catch (RuntimeException e) {
                    throw new PersistenciaException(
                            "Línea " + (i + 1) + " inválida en " + archivo + ": " + linea, e);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo, e);
        }
    }

    private void escribir() {
        List<String> lineas = new ArrayList<>();
        lineas.add("# " + encabezado());
        datos.values().stream().map(this::aLinea).forEach(lineas::add);
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + archivo, e);
        }
    }

    private int siguienteId() {
        return datos.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    @Override
    public synchronized T guardar(T entidad) {
        if (entidad.getId() <= 0) {
            entidad.setId(siguienteId());
        } else if (datos.containsKey(entidad.getId())) {
            throw new ValidacionException("Ya existe un registro con id " + entidad.getId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
        return entidad;
    }

    @Override
    public synchronized void actualizar(T entidad) {
        if (!datos.containsKey(entidad.getId())) {
            throw new EntidadNoEncontradaException("Registro", entidad.getId());
        }
        datos.put(entidad.getId(), entidad);
        escribir();
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos.values());
    }

    /** Reemplaza todo el contenido del archivo (usado para reflejar lo que hay en MySQL). */
    public synchronized void reemplazarTodo(Collection<T> entidades) {
        datos.clear();
        entidades.forEach(e -> datos.put(e.getId(), e));
        escribir();
    }

    /** Limpia el texto para que no rompa el formato del archivo. */
    protected static String texto(String valor) {
        return valor == null ? "" : valor.replace(SEPARADOR, ",").replace('\n', ' ').trim();
    }
}
