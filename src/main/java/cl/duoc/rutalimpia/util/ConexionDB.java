package cl.duoc.rutalimpia.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionDB {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream input = ConexionDB.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new RuntimeException("No se encontró el archivo db.properties en src/main/resources.");
            }
            PROPS.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar la configuración de la base de datos.", e);
        }
    }

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password")
        );
    }
    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
