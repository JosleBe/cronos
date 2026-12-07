package mx.cronos.servicio;

import mx.cronos.dominio.Usuario;
import mx.cronos.error.NoAutorizadoException;
import mx.cronos.repositorio.UsuarioRepository;
import mx.cronos.seguridad.TokenService;
import mx.cronos.web.dto.SesionResponse;
import mx.cronos.web.dto.UsuarioResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AutenticacionService {

    private static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos.";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    /** Hash de referencia para igualar el tiempo de respuesta cuando el usuario no existe. */
    private final String hashSenuelo;

    public AutenticacionService(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
        this.hashSenuelo = encoder.encode("cronos-senuelo-sin-uso");
    }

    public SesionResponse login(String username, String password) {
        Usuario u = usuarios.findByUsername(username.trim().toLowerCase()).orElse(null);
        boolean valida = encoder.matches(password, u != null ? u.getPasswordHash() : hashSenuelo);
        if (u == null || !valida) throw new NoAutorizadoException(CREDENCIALES_INVALIDAS);
        if (!u.isActivo()) throw new NoAutorizadoException("La cuenta está desactivada. Contacta al administrador.");
        TokenService.Token token = tokens.emitir(u);
        return new SesionResponse(token.valor(), token.expira(), UsuarioResponse.de(u));
    }
}
