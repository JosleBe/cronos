package mx.cronos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EpocaRequest(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 150, message = "El nombre admite máximo 150 caracteres.") String nombre,
        @NotNull(message = "El año es obligatorio.") Integer anio,
        @NotBlank(message = "La región es obligatoria.") @Size(max = 120, message = "La región admite máximo 120 caracteres.") String region,
        @NotBlank(message = "El nivel de riesgo es obligatorio.") String nivelRiesgo,
        String descripcion) {
}
