package mx.cronos.error;

/** Operación válida en forma pero imposible por el estado actual de los datos (HTTP 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
