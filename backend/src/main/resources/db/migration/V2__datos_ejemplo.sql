INSERT INTO viajeros (nombre, especialidad, nivel_autorizacion, anio_origen, activo, experiencia) VALUES
  ('Ada Valdés', 'Ingeniero temporal', 5, 1998, TRUE, 340),
  ('Tomás Ríos', 'Historiador', 3, 2003, TRUE, 120),
  ('Mireya Kahlo', 'Biólogo', 4, 1987, TRUE, 75),
  ('Unidad K-7', 'Agente de corrección', 5, 2311, TRUE, 610),
  ('Ernesto Paz', 'Diplomático', 2, 1965, FALSE, 20),
  ('Lucía Ferrer', 'Agente de corrección', 3, 2019, TRUE, 0);

INSERT INTO maquinas (modelo, tipo, capacidad, autonomia_anios, estado, integridad) VALUES
  ('Clepsidra MK-II', 'Cápsula', 2, 5000, 'Operativa', 82),
  ('Puerta de Jano', 'Portal estacionario', 12, 70000000, 'Operativa', 64),
  ('Péndulo', 'Reloj de bolsillo', 1, 150, 'Operativa', 100),
  ('Taquión-9', 'Esfera de taquiones', 4, 5000, 'Averiada', 28);

INSERT INTO epocas (nombre, anio, region, nivel_riesgo, descripcion) VALUES
  ('Fundación de Tenochtitlan', 1325, 'Valle de México', 'Medio', 'Observar la llegada mexica al islote.'),
  ('Biblioteca de Alejandría', -48, 'Egipto', 'Alto', 'Semanas antes del incendio.'),
  ('Cretácico tardío', -66000000, 'Laurasia', 'Extremo', 'Horas antes del impacto de Chicxulub.'),
  ('Exposición Universal de París', 1889, 'Francia', 'Bajo', 'Inauguración de la Torre Eiffel.'),
  ('Neo-Ciudad de México', 2140, 'Valle de México', 'Alto', 'Futuro cercano, régimen de vigilancia total.'),
  ('Construcción de Teotihuacan', 100, 'Valle de México', 'Medio', 'Obras de la Pirámide del Sol.');

INSERT INTO expediciones (codigo, viajero_id, maquina_id, epoca_id, fecha_salida, estado, objetivo) VALUES
  ('EXP-001', 2, 1, 1, '2026-03-14', 'Completada', 'Documentar el glifo del águila sobre el nopal.'),
  ('EXP-002', 1, 2, 2, '2026-06-02', 'Completada', 'Copiar pergaminos antes del incendio.'),
  ('EXP-003', 4, 2, 3, '2026-11-20', 'En curso', 'Recolectar muestras biológicas sin alterar la línea temporal.'),
  ('EXP-004', 3, 3, 4, '2026-12-24', 'Planeada', 'Catalogar especies exóticas exhibidas.'),
  ('EXP-005', 6, 1, 6, '2026-12-28', 'Planeada', 'Fotografiar a los constructores de la Pirámide del Sol.');

INSERT INTO paradojas (expedicion_id, tipo, severidad, descripcion, resuelta) VALUES
  (1, 'Anacronismo', 3, 'Un sacerdote vio el reloj digital del viajero.', TRUE),
  (2, 'Bucle causal', 8, 'Los pergaminos copiados resultan ser la fuente original.', FALSE),
  (3, 'Efecto mariposa', 5, 'Alteración de flora local; se registraron anomalías atmosféricas en el presente.', FALSE);

INSERT INTO artefactos (nombre, expedicion_id, rareza, ubicacion, notas) VALUES
  ('Pergamino de Eratóstenes', 2, 'Único', 'Bóveda A-12', 'Cálculo original de la circunferencia terrestre.'),
  ('Navaja de obsidiana', 1, 'Raro', 'Bóveda B-03', NULL),
  ('Huevo de dinosaurio no fosilizado', 3, 'Imposible', 'Criocámara 1', 'Muestra biológica viable. Requiere criopreservación.');

INSERT INTO bitacora (momento, tipo, mensaje, expedicion_id) VALUES
  ('2026-03-14 09:00:00', 'lanzamiento', 'EXP-001 partió hacia 1325 d.C. con Tomás Ríos.', 1),
  ('2026-03-14 09:00:04', 'regreso', 'EXP-001 regresó con éxito. 1 artefacto recuperado.', 1),
  ('2026-06-02 11:30:00', 'regreso', 'EXP-002 regresó de Alejandría. Se detectó un bucle causal (severidad 8).', 2),
  ('2026-11-20 07:15:00', 'lanzamiento', 'EXP-003 partió hacia 66,000,000 a.C. con Unidad K-7.', 3),
  ('2026-11-21 16:40:00', 'alerta', 'Taquión-9 reporta integridad crítica (28%). Fuera de servicio.', NULL);
