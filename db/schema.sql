-- Esquema de la base de datos de ms-usuarios (MySQL 8).
CREATE DATABASE IF NOT EXISTS eventoitch_usuarios
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE eventoitch_usuarios;

CREATE TABLE IF NOT EXISTS usuarios (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  nombre          VARCHAR(100) NOT NULL,
  apellidos       VARCHAR(150) NOT NULL,
  numero_control  VARCHAR(20)  NOT NULL,
  email           VARCHAR(150) NOT NULL,
  telefono        VARCHAR(10)  NULL,
  fotografia      VARCHAR(45)  NULL,
  tipo_usuario    VARCHAR(20)  NOT NULL,
  estado          TINYINT      NOT NULL DEFAULT 1,
  fecha_baja      DATETIME(6)  NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_usuarios_numero_control UNIQUE (numero_control),
  CONSTRAINT uk_usuarios_email UNIQUE (email)
);
