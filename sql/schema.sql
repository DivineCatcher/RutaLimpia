CREATE DATABASE IF NOT EXISTS rutalimpia
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE rutalimpia;

CREATE TABLE IF NOT EXISTS contratante (
                                           codigo VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS orden_limpieza (
                                              codigo VARCHAR(10) PRIMARY KEY,
    tipo_orden VARCHAR(20) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_visitas INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    metros_cuadrados INT NULL,
    acceso VARCHAR(50) NULL,
    material VARCHAR(50) NULL,
    tratamiento VARCHAR(50) NULL
    );