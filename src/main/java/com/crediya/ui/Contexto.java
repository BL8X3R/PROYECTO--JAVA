package com.crediya.ui;

import com.crediya.config.Configuracion;
import com.crediya.repositorio.RepositorioFactory;
import com.crediya.servicio.ClienteServicio;
import com.crediya.servicio.EmpleadoServicio;
import com.crediya.servicio.PagoServicio;
import com.crediya.servicio.PrestamoServicio;
import com.crediya.servicio.ReporteServicio;

/** Agrupa las dependencias que necesitan los menús. */
public record Contexto(Consola consola,
                       Tablas tablas,
                       Configuracion configuracion,
                       RepositorioFactory.Modo modo,
                       EmpleadoServicio empleados,
                       ClienteServicio clientes,
                       PrestamoServicio prestamos,
                       PagoServicio pagos,
                       ReporteServicio reportes) {
}
