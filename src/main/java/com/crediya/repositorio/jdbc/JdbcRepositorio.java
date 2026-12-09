package com.crediya.repositorio.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.excepcion.EntidadNoEncontradaException;
import com.crediya.excepcion.PersistenciaException;
import com.crediya.modelo.Identificable;
import com.crediya.repositorio.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC genérica. Las subclases indican la tabla, sus columnas
 * (sin el id), cómo llenar los parámetros y cómo leer una fila.
 * Todas las consultas usan PreparedStatement para evitar inyección SQL.
 */
public abstract class JdbcRepositorio<T extends Identificable> implements Repositorio<T> {
    protected final ConexionDB conexionDB;

    protected JdbcRepositorio(ConexionDB conexionDB) {
        this.conexionDB = conexionDB;
    }

    protected abstract String tabla();

    /** Columnas de la tabla sin incluir el id, en el mismo orden que {@link #asignarParametros}. */
    protected abstract List<String> columnas();

    /** Llena los parámetros empezando en {@code indice}. Devuelve el siguiente índice libre. */
    protected abstract int asignarParametros(PreparedStatement ps, T entidad, int indice) throws SQLException;

    protected abstract T mapear(ResultSet rs) throws SQLException;

    private String sqlInsert(boolean conId) {
        List<String> cols = new ArrayList<>(columnas());
        if (conId) {
            cols.add(0, "id");
        }
        String marcas = String.join(", ", Collections.nCopies(cols.size(), "?"));
        return "INSERT INTO " + tabla() + " (" + String.join(", ", cols) + ") VALUES (" + marcas + ")";
    }

    private String sqlUpdate() {
        String sets = String.join(", ", columnas().stream().map(c -> c + " = ?").toList());
        return "UPDATE " + tabla() + " SET " + sets + " WHERE id = ?";
    }

    @Override
    public T guardar(T entidad) {
        boolean conId = entidad.getId() > 0;
        try (Connection con = conexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sqlInsert(conId), Statement.RETURN_GENERATED_KEYS)) {
            int indice = 1;
            if (conId) {
                ps.setInt(indice++, entidad.getId());
            }
            asignarParametros(ps, entidad, indice);
            ps.executeUpdate();
            if (!conId) {
                try (ResultSet llaves = ps.getGeneratedKeys()) {
                    if (llaves.next()) {
                        entidad.setId(llaves.getInt(1));
                    }
                }
            }
            return entidad;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar en " + tabla() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(T entidad) {
        try (Connection con = conexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sqlUpdate())) {
            int indice = asignarParametros(ps, entidad, 1);
            ps.setInt(indice, entidad.getId());
            if (ps.executeUpdate() == 0) {
                throw new EntidadNoEncontradaException(tabla(), entidad.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar " + tabla() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        String sql = "SELECT * FROM " + tabla() + " WHERE id = ?";
        try (Connection con = conexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar " + tabla() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> listar() {
        String sql = "SELECT * FROM " + tabla() + " ORDER BY id";
        List<T> lista = new ArrayList<>();
        try (Connection con = conexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar " + tabla() + ": " + e.getMessage(), e);
        }
    }
}
