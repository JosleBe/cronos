package mx.cronos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Alta y edición de usuarios. En edición, una contraseña vacía conserva la actual. */
public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio.")
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,50}$",
                message = "El usuario debe tener entre 3 y 50 caracteres: letras, números, punto, guion o guion bajo.")
        String username,
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 120, message = "El nombre admite máximo 120 caracteres.") String nombre,
        @NotBlank(message = "El rol es obligatorio.") String rol,
        Boolean activo,
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.") String password) {
}
