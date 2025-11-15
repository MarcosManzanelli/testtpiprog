package Service;

/**
 * Excepción genérica para la capa de servicios.
 * Envuelve errores de negocio y errores técnicos que deben ser presentados
 * como errores de la capa de servicio.
 */
public class ServiceException extends Exception {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
