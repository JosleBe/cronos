CREATE TABLE viajeros (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  especialidad VARCHAR(40) NOT NULL,
  nivel_autorizacion INT NOT NULL,
  anio_origen INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  experiencia INT NOT NULL DEFAULT 0,
  CONSTRAINT ck_viajero_nivel CHECK (nivel_autorizacion BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE maquinas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  modelo VARCHAR(120) NOT NULL,
  tipo VARCHAR(40) NOT NULL,
  capacidad INT NOT NULL,
  autonomia_anios INT NOT NULL,
  estado VARCHAR(40) NOT NULL,
  integridad INT NOT NULL DEFAULT 100,
  CONSTRAINT ck_maquina_integridad CHECK (integridad BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE epocas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  anio INT NOT NULL,
  region VARCHAR(120) NOT NULL,
  nivel_riesgo VARCHAR(20) NOT NULL,
  descripcion TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE expediciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL,
  viajero_id BIGINT NOT NULL,
  maquina_id BIGINT NOT NULL,
  epoca_id BIGINT NOT NULL,
  fecha_salida DATE NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'Planeada',
  objetivo TEXT,
  CONSTRAINT uk_expedicion_codigo UNIQUE (codigo),
  CONSTRAINT fk_expedicion_viajero FOREIGN KEY (viajero_id) REFERENCES viajeros (id),
  CONSTRAINT fk_expedicion_maquina FOREIGN KEY (maquina_id) REFERENCES maquinas (id),
  CONSTRAINT fk_expedicion_epoca FOREIGN KEY (epoca_id) REFERENCES epocas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE paradojas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  expedicion_id BIGINT NOT NULL,
  tipo VARCHAR(40) NOT NULL,
  severidad INT NOT NULL,
  descripcion TEXT NOT NULL,
  resuelta BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT ck_paradoja_severidad CHECK (severidad BETWEEN 1 AND 10),
  CONSTRAINT fk_paradoja_expedicion FOREIGN KEY (expedicion_id) REFERENCES expediciones (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE artefactos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  expedicion_id BIGINT NOT NULL,
  rareza VARCHAR(20) NOT NULL,
  ubicacion VARCHAR(60),
  notas TEXT,
  CONSTRAINT fk_artefacto_expedicion FOREIGN KEY (expedicion_id) REFERENCES expediciones (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Registro automático de eventos (solo lectura desde la API)
CREATE TABLE bitacora (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  momento DATETIME NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  mensaje VARCHAR(500) NOT NULL,
  expedicion_id BIGINT NULL,
  INDEX ix_bitacora_expedicion (expedicion_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
