package mx.cronos.seguridad;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import mx.cronos.dominio.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite los JWT de sesión. */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final SeguridadProperties props;

    public TokenService(JwtEncoder encoder, SeguridadProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public record Token(String valor, Instant expira) {}

    public Token emitir(Usuario u) {
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expira = ahora.plus(props.jwtHoras(), ChronoUnit.HOURS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("cronos")
                .subject(u.getUsername())
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim(SeguridadConfig.CLAIM_ROL, u.getRol().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(valor, expira);
    }
}
