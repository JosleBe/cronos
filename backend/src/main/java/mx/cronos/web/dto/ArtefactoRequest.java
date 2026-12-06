package mx.cronos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArtefactoRequest(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 150, message = "El nombre admite máximo 150 caracteres.") String nombre,
        @NotNull(message = "La expedición es obligatoria.") Long expedicionId,
        @NotBlank(message = "La rareza es obligatoria.") String rareza,
        @Size(max = 60, message = "La ubicación admite máximo 60 caracteres.") String ubicacion,
        String notas) {
}
