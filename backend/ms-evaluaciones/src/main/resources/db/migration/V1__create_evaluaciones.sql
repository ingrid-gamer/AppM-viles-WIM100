CREATE TABLE criterios (
  id BIGINT NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(500) NOT NULL,
  peso INT NOT NULL,
  orden INT NOT NULL,
  CONSTRAINT pk_criterios PRIMARY KEY (id),
  CONSTRAINT uk_criterios_nombre UNIQUE (nombre)
);
CREATE TABLE evaluaciones (
  id BIGINT NOT NULL AUTO_INCREMENT,
  candidata_id BIGINT NOT NULL,
  evaluadora_clave VARCHAR(100) NOT NULL,
  evaluadora_nombre VARCHAR(100) NOT NULL,
  puntaje_total DOUBLE NOT NULL,
  categoria VARCHAR(50) NOT NULL,
  observacion_general VARCHAR(400) NOT NULL,
  fecha DATETIME NOT NULL,
  ultimo_editor_nombre VARCHAR(100) NOT NULL DEFAULT '',
  CONSTRAINT pk_evaluaciones PRIMARY KEY (id),
  CONSTRAINT uk_evaluacion_candidata_evaluadora UNIQUE (candidata_id,evaluadora_clave)
);
CREATE TABLE puntajes_criterio (
  id BIGINT NOT NULL AUTO_INCREMENT,
  evaluacion_id BIGINT NOT NULL,
  criterio_id BIGINT NOT NULL,
  puntaje INT NOT NULL,
  observacion VARCHAR(500) NOT NULL,
  CONSTRAINT pk_puntajes_criterio PRIMARY KEY (id),
  CONSTRAINT uk_puntaje_criterio UNIQUE (evaluacion_id,criterio_id),
  CONSTRAINT fk_puntaje_evaluacion FOREIGN KEY (evaluacion_id) REFERENCES evaluaciones(id) ON DELETE CASCADE,
  CONSTRAINT fk_puntaje_criterio FOREIGN KEY (criterio_id) REFERENCES criterios(id)
);
CREATE TABLE registro_historial (
  id BIGINT NOT NULL AUTO_INCREMENT,
  usuario VARCHAR(100) NOT NULL,
  accion VARCHAR(80) NOT NULL,
  detalle VARCHAR(2000) NOT NULL,
  fecha DATETIME NOT NULL,
  CONSTRAINT pk_registro_historial PRIMARY KEY (id)
);
