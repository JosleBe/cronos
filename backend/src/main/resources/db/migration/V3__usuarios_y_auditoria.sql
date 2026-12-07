-- Usuarios del sistema. El administrador inicial lo crea la aplicación a partir
-- de variables de entorno (ADMIN_USERNAME / ADMIN_PASSWORD); aquí no hay credenciales.
CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en DATETIME NOT NULL,
  CONSTRAINT uk_usuario_username UNIQUE (username),
  CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'OPERADOR', 'OBSERVADOR'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Auditoría: quién generó cada evento de la bitácora
ALTER TABLE bitacora ADD COLUMN usuario VARCHAR(50) NULL;
