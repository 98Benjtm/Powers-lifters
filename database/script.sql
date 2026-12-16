DROP DATABASE IF EXISTS powerlifters;
CREATE DATABASE powerlifters;
USE powerlifters;

CREATE TABLE socio (
                       rut             VARCHAR(12)  PRIMARY KEY,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono        CHAR(9)      NOT NULL
);

CREATE TABLE servicio (
                          codigo             VARCHAR(7)   PRIMARY KEY,
                          tipo               VARCHAR(2)   NOT NULL,
                          nombre_servicio    VARCHAR(50)  NOT NULL,
                          duracion_semanas   INT          NOT NULL,
                          horario_preferente VARCHAR(10)  NOT NULL,
                          estado             VARCHAR(15)  NOT NULL,
                          rut_socio          VARCHAR(12)  NOT NULL,
                          cupo               INT,
                          disciplina         VARCHAR(15),
                          sesiones_semana    INT,
                          nivel              VARCHAR(15),
                          controles          INT,
                          tipo_plan          VARCHAR(20),
                          FOREIGN KEY (rut_socio) REFERENCES socio(rut)
);