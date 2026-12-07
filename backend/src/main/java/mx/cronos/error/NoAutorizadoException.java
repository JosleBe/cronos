package mx.cronos.error;

/** Credenciales inválidas o cuenta inactiva (HTTP 401). */
public class NoAutorizadoException extends RuntimeException {

    public NoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}
