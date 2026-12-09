package com.crediya.config;

import com.crediya.excepcion.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton que entrega conexiones JDBC a MySQL usando los datos de {@link Configuracion}. */
public final class ConexionDB {
    private static ConexionDB instancia;
    private final String url;
    private final String usuario;
    private final String clave;

    private ConexionDB(Configuracion cfg) {
        this.url = cfg.getDbUrl();
        this.usuario = cfg.getDbUsuario();
        this.clave = cfg.getDbClave();
    }

    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB(Configuracion.getInstancia());
        }
        return instancia;
    }

    /** Abre una nueva conexión. Quien la pide debe cerrarla (try-with-resources). */
    public Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a MySQL: " + e.getMessage(), e);
        }
    }

    /** Verifica si la base de datos está disponible. */
    public boolean probarConexion() {
        try (Connection c = obtenerConexion()) {
            return c.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }

    public String getUrl() {
        return url;
    }
}
