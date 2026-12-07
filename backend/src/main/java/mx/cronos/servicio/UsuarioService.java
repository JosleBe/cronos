package mx.cronos.servicio;

import java.util.List;
import java.util.Locale;
import mx.cronos.dominio.Rol;
import mx.cronos.dominio.Usuario;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.UsuarioRepository;
import mx.cronos.web.dto.UsuarioRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final BitacoraService bitacora;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, BitacoraService bitacora) {
        this.repo = repo;
        this.encoder = encoder;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repo.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado."));
    }

    @Transactional(readOnly = true)
    public Usuario porUsername(String username) {
        return repo.findByUsername(username).orElseThrow(() -> new NoEncontradoException("Usuario no encontrado."));
    }

    public Usuario crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria para un usuario nuevo.");
        }
        String username = normalizar(req.username());
        if (repo.existsByUsername(username)) throw new ConflictoException("Ya existe el usuario \"" + username + "\".");
        Usuario u = new Usuario();
        u.setUsername(username);
        aplicar(u, req);
        u.setPasswordHash(encoder.encode(req.password()));
        repo.save(u);
        bitacora.registrar("registro", "Nuevo usuario: " + username + " (" + u.getRol().name().toLowerCase() + ").");
        return u;
    }

    public Usuario actualizar(Long id, UsuarioRequest req, String actual) {
        Usuario u = obtener(id);
        String username = normalizar(req.username());
        if (!username.equals(u.getUsername()) && repo.existsByUsername(username)) {
            throw new ConflictoException("Ya existe el usuario \"" + username + "\".");
        }
        Rol nuevoRol = rol(req.rol());
        boolean nuevoActivo = req.activo() == null || req.activo();
        if (u.getUsername().equals(actual) && (nuevoRol != u.getRol() || !nuevoActivo)) {
            throw new ReglaNegocioException("No puedes cambiar tu propio rol ni desactivar tu cuenta.");
        }
        if (esAdminActivo(u) && (nuevoRol != Rol.ADMINISTRADOR || !nuevoActivo)) protegerUltimoAdmin();
        u.setUsername(username);
        aplicar(u, req);
        if (req.password() != null && !req.password().isBlank()) u.setPasswordHash(encoder.encode(req.password()));
        return u;
    }

    public void eliminar(Long id, String actual) {
        Usuario u = obtener(id);
        if (u.getUsername().equals(actual)) throw new ReglaNegocioException("No puedes eliminar tu propia cuenta.");
        if (esAdminActivo(u)) protegerUltimoAdmin();
        repo.delete(u);
        bitacora.registrar("registro", "Se eliminó el usuario " + u.getUsername() + ".");
    }

    private void aplicar(Usuario u, UsuarioRequest req) {
        u.setNombre(req.nombre().trim());
        u.setRol(rol(req.rol()));
        u.setActivo(req.activo() == null || req.activo());
    }

    private static boolean esAdminActivo(Usuario u) {
        return u.getRol() == Rol.ADMINISTRADOR && u.isActivo();
    }

    private void protegerUltimoAdmin() {
        if (repo.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1) {
            throw new ReglaNegocioException("Debe existir al menos un administrador activo.");
        }
    }

    private static String normalizar(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private static Rol rol(String valor) {
        try {
            return Rol.valueOf(valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("Rol no válido. Usa ADMINISTRADOR, OPERADOR u OBSERVADOR.");
        }
    }
}
