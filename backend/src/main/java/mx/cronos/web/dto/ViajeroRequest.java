package mx.cronos.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ViajeroRequest(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 120, message = "El nombre admite máximo 120 caracteres.") String nombre,
        @NotBlank(message = "La especialidad es obligatoria.") String especialidad,
        @NotNull(message = "El nivel de autorización es obligatorio.")
        @Min(value = 1, message = "El nivel de autorización debe ser entre 1 y 5.")
        @Max(value = 5, message = "El nivel de autorización debe ser entre 1 y 5.") Integer nivelAutorizacion,
        @NotNull(message = "El año de origen es obligatorio.") Integer anioOrigen,
        Boolean activo) {
}
