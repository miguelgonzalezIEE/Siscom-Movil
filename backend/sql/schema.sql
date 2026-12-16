-- Esquema inicial para la API de QRControl en MySQL 8+.
-- Ejecutar con un usuario administrador una vez que se entregue la instancia.

CREATE DATABASE IF NOT EXISTS qrcontrol
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE qrcontrol;

CREATE TABLE IF NOT EXISTS scans (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  scan_id CHAR(36) NOT NULL,
  tipo_acta VARCHAR(32) NOT NULL,
  seccion VARCHAR(32) NOT NULL,
  casilla VARCHAR(32) NOT NULL,
  tipo_eleccion VARCHAR(32) NOT NULL,
  folio VARCHAR(64) NOT NULL,
  distrito VARCHAR(32) NOT NULL,
  municipio VARCHAR(160) NULL,
  scanned_by VARCHAR(160) NOT NULL,
  scan_date VARCHAR(10) NOT NULL,
  scan_time VARCHAR(8) NOT NULL,
  scanned_at_millis BIGINT NOT NULL,
  latitude DECIMAL(10, 7) NULL,
  longitude DECIMAL(10, 7) NULL,
  address VARCHAR(500) NULL,
  city VARCHAR(160) NULL,
  state VARCHAR(160) NULL,
  country VARCHAR(160) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_scans_scan_id (scan_id),
  KEY idx_scans_scanned_at_millis (scanned_at_millis)
) ENGINE=InnoDB;

-- Principio de mínimo privilegio: la API no debe usar root.
-- Sustituir el host por el servidor real de la API antes de ejecutar.
-- CREATE USER 'qrcontrol_api'@'SERVIDOR_API' IDENTIFIED BY 'CONTRASENA_SEGURA';
-- GRANT SELECT, INSERT, UPDATE ON qrcontrol.scans TO 'qrcontrol_api'@'SERVIDOR_API';
-- FLUSH PRIVILEGES;
