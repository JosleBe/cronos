package mx.cronos.web.dto;

import java.time.Instant;

public record SesionResponse(String token, Instant expira, UsuarioResponse usuario) {
}
