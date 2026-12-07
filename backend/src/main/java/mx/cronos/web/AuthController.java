package mx.cronos.web;

import jakarta.validation.Valid;
import mx.cronos.error.NoAutorizadoException;
import mx.cronos.servicio.AutenticacionService;
import mx.cronos.servicio.UsuarioService;
import mx.cronos.web.dto.LoginRequest;
import mx.cronos.web.dto.SesionResponse;
import mx.cronos.web.dto.UsuarioResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacionService autenticacion;
    private final UsuarioService usuarios;

    public AuthController(AutenticacionService autenticacion, UsuarioService usuarios) {
        this.autenticacion = autenticacion;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest req) {
        return autenticacion.login(req.username(), req.password());
    }

    /** Datos actuales del usuario de la sesión; rechaza cuentas desactivadas. */
    @GetMapping("/yo")
    public UsuarioResponse yo(Authentication auth) {
        var u = usuarios.porUsername(auth.getName());
        if (!u.isActivo()) throw new NoAutorizadoException("La cuenta está desactivada.");
        return UsuarioResponse.de(u);
    }
}
