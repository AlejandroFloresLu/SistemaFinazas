package datos;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * @author Alejandro Flores
 */
public class Conexion {

    // Nombre del archivo de configuración ubicado en el classpath del proyecto
    private static final String ARCHIVO_CONFIG = "db.properties";

    // Instancia única del Singleton
    private static Conexion instancia = null;
    private Connection connection = null;

    /**
     * Constructor privado que lee los parámetros desde el archivo db.properties
     * y establece la conexión con PostgreSQL.
     * Se invoca únicamente desde getConexion() para mantener el Singleton.
     */
    private Conexion() {
        // Se leen los parámetros del archivo externo, no del código fuente
        Properties propiedades = cargarPropiedades();
        if (propiedades == null) {
            System.out.println("[Conexion] No se pudo leer el archivo de configuración.");
            return;
        }

        String host = propiedades.getProperty("db.host");
        String puerto = propiedades.getProperty("db.puerto");
        String nombreBd = propiedades.getProperty("db.nombre");
        String usuario = propiedades.getProperty("db.usuario");
        String password = propiedades.getProperty("db.password");

        String urlConexion = "jdbc:postgresql://" + host + ":" + puerto + "/" + nombreBd;

        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(urlConexion, usuario, password);
            System.out.println("[Conexion] Conexión establecida correctamente con PostgreSQL.");
        } catch (ClassNotFoundException e) {
            System.out.println("[Conexion] No se encontró el driver de PostgreSQL.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("[Conexion] Error al intentar conectarse a la base de datos.");
            e.printStackTrace();
        }
    }

    /**
     * Lee el archivo {@code db.properties} desde el classpath y devuelve
     * sus valores como un objeto {@link Properties}.
     * Si el archivo no se encuentra, lanza una excepción en tiempo de ejecución
     * para detener el arranque del sistema con un mensaje claro.
     *
     * @return objeto Properties con los parámetros de conexión
     * @throws RuntimeException si el archivo no se encuentra en el classpath
     */
    private Properties cargarPropiedades() {
        Properties propiedades = new Properties();

        try (InputStream flujo = getClass().getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIG)) {

            if (flujo == null) {
                throw new RuntimeException(
                        "No se encontró '" + ARCHIVO_CONFIG + "' en el classpath. "
                                + "Asegúrese de que config/ esté marcado como Resources Root.");
            }
            propiedades.load(flujo);
            return propiedades;

        } catch (IOException e) {
            System.out.println("[Conexion] Error al leer el archivo de configuración.");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Devuelve la conexión activa a la base de datos.
     * Si la instancia no existe o la conexión fue cerrada, la recrea
     * automáticamente.
     *
     * @return objeto {@link Connection} listo para ejecutar consultas
     */
    public static Connection getConexion() {
        try {
            if (instancia == null || instancia.connection == null
                    || instancia.connection.isClosed()) {
                instancia = new Conexion();
            }
        } catch (SQLException e) {
            System.out.println("[Conexion] La conexión actual está cerrada, se intentará reconectar.");
            e.printStackTrace();
            instancia = new Conexion();
        }
        return instancia.connection;
    }
}
