package com.crediya.repositorio.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.Rol;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcEmpleadoRepositorio extends JdbcRepositorio<Empleado> {

    public JdbcEmpleadoRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "empleados";
    }

    @Override
    protected List<String> columnas() {
        return List.of("nombre", "documento", "rol", "correo", "salario");
    }

    @Override
    protected int asignarParametros(PreparedStatement ps, Empleado e, int i) throws SQLException {
        ps.setString(i++, e.getNombre());
        ps.setString(i++, e.getDocumento());
        ps.setString(i++, e.getRol().name());
        ps.setString(i++, e.getCorreo());
        ps.setBigDecimal(i++, e.getSalario());
        return i;
    }

    @Override
    protected Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                Rol.desdeTexto(rs.getString("rol")), rs.getString("correo"), rs.getBigDecimal("salario"));
    }
}
