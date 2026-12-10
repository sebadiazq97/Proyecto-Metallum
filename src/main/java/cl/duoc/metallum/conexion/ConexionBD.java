package cl.duoc.metallum.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la conexión JDBC con MySQL (XAMPP).
 */
public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/metallum_db?useSSL=false&serverTimezone=America/Santiago&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}