-- Schema de la base de datos calidad2026 (sin datos)
-- Equivalente a: mysqldump -u root -p --no-data calidad2026 > schema.sql

CREATE DATABASE IF NOT EXISTS `calidad2026`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `calidad2026`;

DROP TABLE IF EXISTS `Usuario`;

CREATE TABLE `Usuario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usuario_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
