package com.crediya.repositorio.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.modelo.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcClienteRepositorio extends JdbcRepositorio<Cliente> {

    public JdbcClienteRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "clientes";
    }

    @Override
    protected List<String> columnas() {
        return List.of("nombre", "documento", "correo", "telefono");
    }

    @Override
    protected int asignarParametros(PreparedStatement ps, Cliente c, int i) throws SQLException {
        ps.setString(i++, c.getNombre());
        ps.setString(i++, c.getDocumento());
        ps.setString(i++, c.getCorreo());
        ps.setString(i++, c.getTelefono());
        return i;
    }

    @Override
    protected Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                rs.getString("correo"), rs.getString("telefono"));
    }
}
