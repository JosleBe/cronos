package mx.cronos.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MaquinaRequest(
        @NotBlank(message = "El modelo es obligatorio.") @Size(max = 120, message = "El modelo admite máximo 120 caracteres.") String modelo,
        @NotBlank(message = "El tipo es obligatorio.") String tipo,
        @NotNull(message = "La capacidad es obligatoria.")
        @Min(value = 1, message = "La capacidad debe ser entre 1 y 20 personas.")
        @Max(value = 20, message = "La capacidad debe ser entre 1 y 20 personas.") Integer capacidad,
        @NotNull(message = "La autonomía es obligatoria.")
        @Min(value = 1, message = "La autonomía debe ser de al menos 1 año.") Integer autonomiaAnios,
        @NotBlank(message = "El estado es obligatorio.") String estado) {
}
