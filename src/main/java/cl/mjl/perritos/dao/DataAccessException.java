package cl.mjl.perritos.dao;

/** Error de acceso a datos, con un mensaje apto para mostrar al usuario. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
