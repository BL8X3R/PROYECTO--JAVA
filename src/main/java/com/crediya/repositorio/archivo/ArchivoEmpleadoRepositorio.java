package com.crediya.repositorio.archivo;

import com.crediya.modelo.Empleado;
import com.crediya.modelo.Rol;

import java.math.BigDecimal;
import java.nio.file.Path;

public class ArchivoEmpleadoRepositorio extends ArchivoRepositorio<Empleado> {

    public ArchivoEmpleadoRepositorio(Path directorio) {
        super(directorio, "empleados.txt");
    }

    @Override
    protected String encabezado() {
        return "id;nombre;documento;rol;correo;salario";
    }

    @Override
    protected String aLinea(Empleado e) {
        return String.join(SEPARADOR, String.valueOf(e.getId()), texto(e.getNombre()), texto(e.getDocumento()),
                e.getRol().name(), texto(e.getCorreo()), e.getSalario().toPlainString());
    }

    @Override
    protected Empleado desdeCampos(String[] c) {
        return new Empleado(Integer.parseInt(c[0]), c[1], c[2], Rol.desdeTexto(c[3]), c[4], new BigDecimal(c[5]));
    }
}
