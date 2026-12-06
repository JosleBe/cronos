package mx.cronos.error;

import java.util.List;

/** Una o más reglas de negocio no se cumplen (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {

    private final List<String> detalles;

    public ReglaNegocioException(List<String> detalles) {
        super(String.join(" ", detalles));
        this.detalles = List.copyOf(detalles);
    }

    public ReglaNegocioException(String detalle) {
        this(List.of(detalle));
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
