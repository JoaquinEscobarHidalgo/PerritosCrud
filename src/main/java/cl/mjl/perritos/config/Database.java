package cl.mjl.perritos.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Lee la configuración de conexión (db.properties o variables de entorno)
 * y entrega conexiones JDBC a PostgreSQL.
 */
public final class Database {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS perritos (
                id            INTEGER      PRIMARY KEY CHECK (id > 0),
                nombre        VARCHAR(60)  NOT NULL,
                raza          VARCHAR(60)  NOT NULL,
                genero        VARCHAR(10)  NOT NULL CHECK (genero IN ('MACHO', 'HEMBRA')),
                edad          INTEGER      NOT NULL CHECK (edad BETWEEN 0 AND 30),
                tamano        VARCHAR(10)  NOT NULL CHECK (tamano IN ('PEQUENO', 'MEDIANO', 'GRANDE')),
                adoptado      BOOLEAN      NOT NULL DEFAULT FALSE,
                fecha_ingreso TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """;

    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Carga db.properties y permite sobrescribir con DB_URL, DB_USER y DB_PASSWORD. */
    public static Database fromConfig() {
        Properties props = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }
        String url = env("DB_URL", props.getProperty("db.url", "jdbc:postgresql://localhost:5433/perritos_db"));
        String user = env("DB_USER", props.getProperty("db.user", "perritos"));
        String password = env("DB_PASSWORD", props.getProperty("db.password", "perritos123"));
        return new Database(url, user, password);
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Verifica la conexión y crea la tabla si no existe (útil si no se usa el init.sql de Docker). */
    public void inicializar() throws SQLException {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(CREATE_TABLE);
        }
    }

    public String getUrl() {
        return url;
    }
}
