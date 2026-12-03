CREATE TABLE candidatas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(160) NOT NULL,
  telefono VARCHAR(30) NOT NULL,
  area VARCHAR(100) NOT NULL,
  anios_experiencia INT NOT NULL,
  resumen TEXT NOT NULL,
  linkedin VARCHAR(300) NOT NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'Postulada',
  registrada_por VARCHAR(100) NOT NULL,
  fecha_registro DATETIME NOT NULL,
  CONSTRAINT pk_candidatas PRIMARY KEY (id),
  CONSTRAINT uk_candidatas_correo UNIQUE (correo)
);
