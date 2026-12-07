package mx.cronos.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mx.cronos.dominio.Rol;
import mx.cronos.dominio.Usuario;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.UsuarioRepository;
import mx.cronos.web.dto.UsuarioRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UsuarioServiceTest {

    private UsuarioRepository repo;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        servicio = new UsuarioService(repo, encoder, mock(BitacoraService.class));
    }

    private Usuario usuario(String username, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre(username);
        u.setRol(rol);
        u.setPasswordHash("x");
        return u;
    }

    @Test
    void crearNormalizaElUsuarioYGuardaLaContrasenaCifrada() {
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Usuario u = servicio.crear(new UsuarioRequest("  Olga.Op ", "Olga", "operador", true, "secreta123"));

        assertThat(u.getUsername()).isEqualTo("olga.op");
        assertThat(u.getRol()).isEqualTo(Rol.OPERADOR);
        assertThat(u.getPasswordHash()).isNotEqualTo("secreta123");
        assertThat(encoder.matches("secreta123", u.getPasswordHash())).isTrue();
    }

    @Test
    void crearExigeContrasenaYUsuarioUnico() {
        assertThatThrownBy(() -> servicio.crear(new UsuarioRequest("nuevo", "N", "OPERADOR", true, null)))
                .isInstanceOf(ReglaNegocioException.class);

        when(repo.existsByUsername("repetido")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(new UsuarioRequest("repetido", "R", "OPERADOR", true, "secreta123")))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void rechazaRolesInexistentes() {
        assertThatThrownBy(() -> servicio.crear(new UsuarioRequest("pirata", "P", "PIRATA", true, "secreta123")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void nadiePuedeCambiarSuPropioRolNiEliminarse() {
        Usuario admin = usuario("admin", Rol.ADMINISTRADOR);
        when(repo.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> servicio.actualizar(1L, new UsuarioRequest("admin", "A", "OBSERVADOR", true, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> servicio.eliminar(1L, "admin"))
                .isInstanceOf(ReglaNegocioException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void siempreQuedaAlMenosUnAdministradorActivo() {
        Usuario otroAdmin = usuario("jefa", Rol.ADMINISTRADOR);
        when(repo.findById(2L)).thenReturn(Optional.of(otroAdmin));
        when(repo.countByRolAndActivoTrue(Rol.ADMINISTRADOR)).thenReturn(1L);

        assertThatThrownBy(() -> servicio.eliminar(2L, "admin")).isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> servicio.actualizar(2L, new UsuarioRequest("jefa", "J", "ADMINISTRADOR", false, null), "admin"))
                .isInstanceOf(ReglaNegocioException.class);

        when(repo.countByRolAndActivoTrue(Rol.ADMINISTRADOR)).thenReturn(2L);
        servicio.eliminar(2L, "admin");
        verify(repo).delete(otroAdmin);
    }

    @Test
    void editarSinContrasenaConservaLaActual() {
        Usuario u = usuario("obs", Rol.OBSERVADOR);
        when(repo.findById(3L)).thenReturn(Optional.of(u));

        servicio.actualizar(3L, new UsuarioRequest("obs", "Omar", "OPERADOR", true, ""), "admin");

        assertThat(u.getPasswordHash()).isEqualTo("x");
        assertThat(u.getRol()).isEqualTo(Rol.OPERADOR);
        assertThat(u.getNombre()).isEqualTo("Omar");
    }
}
