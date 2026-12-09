package com.crediya.repositorio.archivo;

import com.crediya.modelo.EstadoPrestamo;
import com.crediya.modelo.Prestamo;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public class ArchivoPrestamoRepositorio extends ArchivoRepositorio<Prestamo> {

    public ArchivoPrestamoRepositorio(Path directorio) {
        super(directorio, "prestamos.txt");
    }

    @Override
    protected String encabezado() {
        return "id;cliente_id;empleado_id;monto;interes;cuotas;fecha_inicio;estado;monto_total;valor_cuota;saldo_pendiente";
    }

    @Override
    protected String aLinea(Prestamo p) {
        return String.join(SEPARADOR,
                String.valueOf(p.getId()),
                String.valueOf(p.getClienteId()),
                String.valueOf(p.getEmpleadoId()),
                p.getMonto().toPlainString(),
                p.getInteres().toPlainString(),
                String.valueOf(p.getCuotas()),
                p.getFechaInicio().toString(),
                p.getEstado().name(),
                p.getMontoTotal().toPlainString(),
                p.getValorCuota().toPlainString(),
                p.getSaldoPendiente().toPlainString());
    }

    @Override
    protected Prestamo desdeCampos(String[] c) {
        return new Prestamo(
                Integer.parseInt(c[0]),
                Integer.parseInt(c[1]),
                Integer.parseInt(c[2]),
                new BigDecimal(c[3]),
                new BigDecimal(c[4]),
                Integer.parseInt(c[5]),
                LocalDate.parse(c[6]),
                EstadoPrestamo.desdeTexto(c[7]),
                new BigDecimal(c[8]),
                new BigDecimal(c[9]),
                new BigDecimal(c[10]));
    }
}
