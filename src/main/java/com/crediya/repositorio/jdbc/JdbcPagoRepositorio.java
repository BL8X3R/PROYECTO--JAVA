package com.crediya.repositorio.jdbc;

import com.crediya.config.ConexionDB;
import com.crediya.modelo.Pago;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcPagoRepositorio extends JdbcRepositorio<Pago> {

    public JdbcPagoRepositorio(ConexionDB conexionDB) {
        super(conexionDB);
    }

    @Override
    protected String tabla() {
        return "pagos";
    }

    @Override
    protected List<String> columnas() {
        return List.of("prestamo_id", "fecha_pago", "monto");
    }

    @Override
    protected int asignarParametros(PreparedStatement ps, Pago p, int i) throws SQLException {
        ps.setInt(i++, p.getPrestamoId());
        ps.setDate(i++, Date.valueOf(p.getFechaPago()));
        ps.setBigDecimal(i++, p.getMonto());
        return i;
    }

    @Override
    protected Pago mapear(ResultSet rs) throws SQLException {
        return new Pago(rs.getInt("id"), rs.getInt("prestamo_id"), rs.getDate("fecha_pago").toLocalDate(),
                rs.getBigDecimal("monto"));
    }
}
