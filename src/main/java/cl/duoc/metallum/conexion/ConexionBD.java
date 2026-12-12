package cl.duoc.metallum.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la conexión JDBC con MySQL (XAMPP).
 * Ninguna otra clase debe contener estos datos de conexión.
 */
public class ConexionBD {

    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "metallum_db";
    private static final String PARAMETROS = "useSSL=false&serverTimezone=America/Santiago&characterEncoding=UTF-8";

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS + "?" + PARAMETROS;
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /**
     * Entrega una conexión abierta hacia MySQL. Quien la utiliza debe cerrarla.
     *
     * @return conexión JDBC activa
     * @throws SQLException si ocurre un error al conectar
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}