package mx.cronos.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import mx.cronos.dominio.Rol;
import mx.cronos.dominio.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

class TokenServiceTest {

    private static final String CLAVE = "clave-de-prueba-con-mas-de-32-caracteres!!";
    private final SeguridadConfig config = new SeguridadConfig();

    private SeguridadProperties props(String clave) {
        return new SeguridadProperties(clave, 2, "admin", "");
    }

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setUsername("opera");
        u.setRol(Rol.OPERADOR);
        return u;
    }

    @Test
    void elTokenEmitidoSeValidaYConservaElRol() {
        SeguridadProperties p = props(CLAVE);
        TokenService.Token token = new TokenService(config.jwtEncoder(p), p).emitir(usuario());

        Jwt jwt = config.jwtDecoder(p).decode(token.valor());

        assertThat(jwt.getSubject()).isEqualTo("opera");
        assertThat(jwt.getClaimAsString(SeguridadConfig.CLAIM_ROL)).isEqualTo("OPERADOR");
        assertThat(jwt.getExpiresAt()).isEqualTo(token.expira());
    }

    @Test
    void unTokenFirmadoConOtraClaveSeRechaza() {
        SeguridadProperties emisor = props(CLAVE);
        SeguridadProperties otro = props("otra-clave-distinta-tambien-de-32-caracteres");
        String token = new TokenService(config.jwtEncoder(emisor), emisor).emitir(usuario()).valor();

        assertThatThrownBy(() -> config.jwtDecoder(otro).decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void laClaveDebeTenerAlMenos32Caracteres() {
        assertThatThrownBy(() -> props("corta")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> props(null)).isInstanceOf(IllegalStateException.class);
    }
}
