CREATE
DATABASE IF NOT EXISTS rutalimpia
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE
rutalimpia;

CREATE TABLE IF NOT EXISTS contratante
(
    codigo
    VARCHAR
(
    10
) PRIMARY KEY,
    nombre VARCHAR
(
    100
) NOT NULL,
    correo VARCHAR
(
    120
) NOT NULL UNIQUE
    );