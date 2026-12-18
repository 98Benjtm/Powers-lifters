CREATE DATABASE IF NOT EXISTS powerlifters
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE powerlifters;

CREATE TABLE IF NOT EXISTS socio (
    rut VARCHAR(20) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(30),
    PRIMARY KEY (rut)
    );

CREATE TABLE IF NOT EXISTS servicio (
    codigo VARCHAR(10) NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    nombre_servicio VARCHAR(120) NOT NULL,
    duracion_semanas INT NOT NULL,
    horario_preferente VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Solicitado',
    rut_socio VARCHAR(20) NOT NULL,
    cupo INT NULL,
    disciplina VARCHAR(80) NULL,
    sesiones_semana INT NULL,
    nivel VARCHAR(50) NULL,
    controles INT NULL,
    tipo_plan VARCHAR(80) NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_servicio_socio
        FOREIGN KEY (rut_socio) REFERENCES socio (rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
    );