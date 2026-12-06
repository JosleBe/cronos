package mx.cronos.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParadojaRequest(
        @NotNull(message = "La expedición es obligatoria.") Long expedicionId,
        @NotBlank(message = "El tipo es obligatorio.") String tipo,
        @NotNull(message = "La severidad es obligatoria.")
        @Min(value = 1, message = "La severidad debe ser entre 1 y 10.")
        @Max(value = 10, message = "La severidad debe ser entre 1 y 10.") Integer severidad,
        @NotBlank(message = "La descripción es obligatoria.") String descripcion) {
}
