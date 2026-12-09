package com.crediya.config;

import com.crediya.excepcion.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Singleton que carga la configuración de la aplicación.
 * Orden de prioridad: variables de entorno &gt; config.properties en la carpeta actual &gt; recurso interno.
 */
public final class Configuracion {
    private static Configuracion instancia;
    private final Properties propiedades = new Properties();

    private Configuracion() {
        try (InputStream in = Configuracion.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                propiedades.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
            Path externo = Paths.get("config.properties");
            if (Files.exists(externo)) {
                try (Reader r = Files.newBufferedReader(externo, StandardCharsets.UTF_8)) {
                    propiedades.load(r);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer config.properties", e);
        }
    }

    public static synchronized Configuracion getInstancia() {
        if (instancia == null) {
            instancia = new Configuracion();
        }
        return instancia;
    }

    private String valor(String clave, String variableEntorno, String porDefecto) {
        String env = System.getenv(variableEntorno);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return propiedades.getProperty(clave, porDefecto).trim();
    }

    public String getDbUrl() {
        return valor("db.url", "CREDIYA_DB_URL", "jdbc:mysql://localhost:3306/crediya_db");
    }

    public String getDbUsuario() {
        return valor("db.usuario", "CREDIYA_DB_USER", "root");
    }

    public String getDbClave() {
        return valor("db.clave", "CREDIYA_DB_PASSWORD", "");
    }

    public Path getDirectorioDatos() {
        return Paths.get(valor("datos.directorio", "CREDIYA_DATOS", "datos"));
    }

    public String getTipoInteres() {
        return valor("interes.tipo", "CREDIYA_INTERES", "SIMPLE");
    }
}
