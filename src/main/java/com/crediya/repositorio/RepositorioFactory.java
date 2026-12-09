package com.crediya.repositorio;

import com.crediya.config.ConexionDB;
import com.crediya.config.Configuracion;
import com.crediya.excepcion.CrediYaException;
import com.crediya.modelo.Cliente;
import com.crediya.modelo.Empleado;
import com.crediya.modelo.Identificable;
import com.crediya.modelo.Pago;
import com.crediya.modelo.Prestamo;
import com.crediya.repositorio.archivo.ArchivoClienteRepositorio;
import com.crediya.repositorio.archivo.ArchivoEmpleadoRepositorio;
import com.crediya.repositorio.archivo.ArchivoPagoRepositorio;
import com.crediya.repositorio.archivo.ArchivoPrestamoRepositorio;
import com.crediya.repositorio.archivo.ArchivoRepositorio;
import com.crediya.repositorio.jdbc.JdbcClienteRepositorio;
import com.crediya.repositorio.jdbc.JdbcEmpleadoRepositorio;
import com.crediya.repositorio.jdbc.JdbcPagoRepositorio;
import com.crediya.repositorio.jdbc.JdbcPrestamoRepositorio;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Factory: decide qué implementación de repositorio usar.
 * <ul>
 *   <li>BASE_DATOS: MySQL (JDBC) + copia en archivos .txt.</li>
 *   <li>ARCHIVO: solo archivos .txt (si MySQL no está disponible).</li>
 * </ul>
 */
public class RepositorioFactory {

    public enum Modo { BASE_DATOS, ARCHIVO }

    private final Modo modo;
    private final Repositorio<Empleado> empleados;
    private final Repositorio<Cliente> clientes;
    private final Repositorio<Prestamo> prestamos;
    private final Repositorio<Pago> pagos;
    private final List<String> mensajes = new ArrayList<>();

    private RepositorioFactory(Configuracion cfg, boolean soloArchivos) {
        Path dir = cfg.getDirectorioDatos();
        ArchivoEmpleadoRepositorio archEmpleados = new ArchivoEmpleadoRepositorio(dir);
        ArchivoClienteRepositorio archClientes = new ArchivoClienteRepositorio(dir);
        ArchivoPrestamoRepositorio archPrestamos = new ArchivoPrestamoRepositorio(dir);
        ArchivoPagoRepositorio archPagos = new ArchivoPagoRepositorio(dir);

        ConexionDB db = ConexionDB.getInstancia();
        if (!soloArchivos && db.probarConexion()) {
            modo = Modo.BASE_DATOS;
            // El orden importa por las llaves foráneas.
            empleados = espejo("empleados", new JdbcEmpleadoRepositorio(db), archEmpleados);
            clientes = espejo("clientes", new JdbcClienteRepositorio(db), archClientes);
            prestamos = espejo("prestamos", new JdbcPrestamoRepositorio(db), archPrestamos);
            pagos = espejo("pagos", new JdbcPagoRepositorio(db), archPagos);
            mensajes.add("Conectado a MySQL (" + db.getUrl() + "). Copia en archivos: " + dir.toAbsolutePath());
        } else {
            modo = Modo.ARCHIVO;
            empleados = archEmpleados;
            clientes = archClientes;
            prestamos = archPrestamos;
            pagos = archPagos;
            mensajes.add(soloArchivos
                    ? "Modo solo archivos (--archivo)."
                    : "MySQL no disponible: se trabajará solo con archivos. Revise config.properties.");
            mensajes.add("Carpeta de datos: " + dir.toAbsolutePath());
        }
    }

    public static RepositorioFactory crear(Configuracion cfg, boolean soloArchivos) {
        return new RepositorioFactory(cfg, soloArchivos);
    }

    private <T extends Identificable> Repositorio<T> espejo(String nombre, Repositorio<T> jdbc,
                                                            ArchivoRepositorio<T> archivo) {
        RepositorioEspejo<T> repo = new RepositorioEspejo<>(jdbc, archivo);
        try {
            int importados = repo.inicializar();
            if (importados > 0) {
                mensajes.add("Se importaron " + importados + " registros de " + nombre + ".txt a MySQL.");
            }
        } catch (CrediYaException e) {
            mensajes.add("Advertencia al sincronizar " + nombre + ": " + e.getMessage());
        }
        return repo;
    }

    public Modo getModo() {
        return modo;
    }

    public List<String> getMensajes() {
        return mensajes;
    }

    public Repositorio<Empleado> empleados() {
        return empleados;
    }

    public Repositorio<Cliente> clientes() {
        return clientes;
    }

    public Repositorio<Prestamo> prestamos() {
        return prestamos;
    }

    public Repositorio<Pago> pagos() {
        return pagos;
    }
}
