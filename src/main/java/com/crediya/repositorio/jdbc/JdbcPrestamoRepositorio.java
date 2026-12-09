package com.crediya.repositorio.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcPrestamoRepositorio extends JdbcRepositorio<Prestamo> {

    public JdbcPrestamoRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "prestamos";
    }

    @Override
    protected List<String> columnas() {
        return List.of("cliente_id", "empleado_id", "monto", "interes", "cuotas", "fecha_inicio", "estado",
                "monto_total", "valor_cuota", "saldo_pendiente");
    }

    @Override
    protected int asignarParametros(PreparedStatement ps, Prestamo p, int i) throws SQLException {
        ps.setInt(i++, p.getClienteId());
        ps.setInt(i++, p.getEmpleadoId());
        ps.setBigDecimal(i++, p.getMonto());
        ps.setBigDecimal(i++, p.getInteres());
        ps.setInt(i++, p.getCuotas());
        ps.setDate(i++, Date.valueOf(p.getFechaInicio()));
        ps.setString(i++, p.getEstado().name());
        ps.setBigDecimal(i++, p.getMontoTotal());
        ps.setBigDecimal(i++, p.getValorCuota());
        ps.setBigDecimal(i++, p.getSaldoPendiente());
        return i;
    }

    @Override
    protected Prestamo mapear(ResultSet rs) throws SQLException {
        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                rs.getInt("empleado_id"),
                rs.getBigDecimal("monto"),
                rs.getBigDecimal("interes"),
                rs.getInt("cuotas"),
                rs.getDate("fecha_inicio").toLocalDate(),
                EstadoPrestamo.desdeTexto(rs.getString("estado")),
                rs.getBigDecimal("monto_total"),
                rs.getBigDecimal("valor_cuota"),
                rs.getBigDecimal("saldo_pendiente"));
    }
}
