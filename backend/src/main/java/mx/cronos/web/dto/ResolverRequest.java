package mx.cronos.web.dto;

import jakarta.validation.constraints.NotNull;

public record ResolverRequest(@NotNull(message = "Selecciona un agente.") Long agenteId) {
}
