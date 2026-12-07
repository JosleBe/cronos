package mx.cronos.seguridad;

import mx.cronos.dominio.Rol;
import mx.cronos.dominio.Usuario;
import mx.cronos.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea el primer administrador cuando la tabla de usuarios está vacía.
 * Sus credenciales vienen de ADMIN_USERNAME / ADMIN_PASSWORD, nunca del código.
 */
@Component
public class AdministradorInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final SeguridadProperties props;

    public AdministradorInicial(UsuarioRepository usuarios, PasswordEncoder encoder, SeguridadProperties props) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) return;
        String password = props.adminPassword();
        if (password == null || password.length() < 8) {
            throw new IllegalStateException(
                    "No hay usuarios registrados: define ADMIN_PASSWORD (mínimo 8 caracteres) para crear el administrador inicial.");
        }
        Usuario admin = new Usuario();
        admin.setUsername(props.adminUsername().trim().toLowerCase());
        admin.setNombre("Administrador");
        admin.setRol(Rol.ADMINISTRADOR);
        admin.setPasswordHash(encoder.encode(password));
        usuarios.save(admin);
        log.info("Administrador inicial '{}' creado.", admin.getUsername());
    }
}
