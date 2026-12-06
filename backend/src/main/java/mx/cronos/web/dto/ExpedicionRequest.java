package mx.cronos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ExpedicionRequest(
        @NotBlank(message = "El código es obligatorio.") @Size(max = 20, message = "El código admite máximo 20 caracteres.") String codigo,
        @NotNull(message = "El viajero es obligatorio.") Long viajeroId,
        @NotNull(message = "La máquina es obligatoria.") Long maquinaId,
        @NotNull(message = "El destino es obligatorio.") Long epocaId,
        @NotNull(message = "La fecha de salida es obligatoria.") LocalDate fechaSalida,
        String objetivo) {
}
