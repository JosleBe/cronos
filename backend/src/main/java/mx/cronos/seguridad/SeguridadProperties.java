package mx.cronos.seguridad;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de seguridad leída de variables de entorno.
 *
 * @param jwtSecret     clave HMAC para firmar los tokens (mínimo 32 caracteres)
 * @param jwtHoras      vigencia del token en horas
 * @param adminUsername usuario del administrador inicial
 * @param adminPassword contraseña del administrador inicial (solo se usa si no hay usuarios)
 */
@ConfigurationProperties("cronos.seguridad")
public record SeguridadProperties(String jwtSecret, int jwtHoras, String adminUsername, String adminPassword) {

    public SeguridadProperties {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET es obligatorio y debe tener al menos 32 caracteres.");
        }
        if (jwtHoras <= 0) jwtHoras = 8;
    }
}
