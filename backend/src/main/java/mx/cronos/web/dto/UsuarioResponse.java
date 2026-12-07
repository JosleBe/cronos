package mx.cronos.web.dto;

import java.time.LocalDateTime;
import mx.cronos.dominio.Usuario;

/** Vista pública de un usuario: nunca incluye el hash de la contraseña. */
public record UsuarioResponse(Long id, String username, String nombre, String rol, boolean activo, LocalDateTime creadoEn) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombre(), u.getRol().name(), u.isActivo(), u.getCreadoEn());
    }
}
