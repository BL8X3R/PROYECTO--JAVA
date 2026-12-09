package com.crediya;

import com.crediya.calculo.CalculadoraInteres;
import com.crediya.config.Configuracion;
import com.crediya.excepcion.CrediYaException;
import com.crediya.repositorio.RepositorioFactory;
import com.crediya.servicio.ClienteServicio;
import com.crediya.servicio.DatosDemo;
import com.crediya.servicio.EmpleadoServicio;
import com.crediya.servicio.PagoServicio;
import com.crediya.servicio.PrestamoServicio;
import com.crediya.servicio.ReporteServicio;
import com.crediya.ui.Consola;
import com.crediya.ui.Contexto;
import com.crediya.ui.MenuPrincipal;
import com.crediya.ui.Tablas;

import java.util.List;

/**
 * Punto de entrada. Arma las dependencias (inyección por constructor) y lanza el menú principal.
 * <p>
 * Argumentos opcionales:
 * <ul>
 *   <li>{@code --archivo}: trabaja solo con archivos aunque MySQL esté disponible.</li>
 *   <li>{@code --demo}: carga datos de ejemplo si no hay empleados registrados.</li>
 * </ul>
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        List<String> argumentos = List.of(args);
        Consola consola = new Consola();
        try {
            Configuracion cfg = Configuracion.getInstancia();
            RepositorioFactory repos = RepositorioFactory.crear(cfg, argumentos.contains("--archivo"));
            repos.getMensajes().forEach(consola::info);

            EmpleadoServicio empleados = new EmpleadoServicio(repos.empleados());
            ClienteServicio clientes = new ClienteServicio(repos.clientes(), repos.prestamos());
            PrestamoServicio prestamos = new PrestamoServicio(repos.prestamos(), repos.pagos(), clientes, empleados,
                    CalculadoraInteres.desdeTipo(cfg.getTipoInteres()));
            PagoServicio pagos = new PagoServicio(repos.pagos(), prestamos);
            ReporteServicio reportes = new ReporteServicio(prestamos, pagos, clientes, empleados);

            if (argumentos.contains("--demo") && DatosDemo.cargarSiVacio(empleados, clientes, prestamos, pagos)) {
                consola.exito("Datos de ejemplo cargados.");
            }

            Contexto ctx = new Contexto(consola, new Tablas(clientes, empleados, prestamos), cfg, repos.getModo(),
                    empleados, clientes, prestamos, pagos, reportes);
            new MenuPrincipal(ctx).iniciar();
            consola.info("¡Hasta pronto!");
        } catch (Consola.EntradaFinalizadaException e) {
            consola.info("\nEntrada finalizada. ¡Hasta pronto!");
        } catch (CrediYaException e) {
            consola.error("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
