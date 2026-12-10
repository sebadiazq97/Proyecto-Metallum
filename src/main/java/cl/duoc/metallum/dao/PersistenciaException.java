package cl.duoc.metallum.dao;

/**
 * Excepción verificada para encapsular errores técnicos de persistencia JDBC/MySQL.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
