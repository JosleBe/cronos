package mx.cronos.error;

import java.util.List;

public record RespuestaError(String error, List<String> details) {

    public static RespuestaError de(String error) {
        return new RespuestaError(error, List.of());
    }
}
