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
    contratante_codigo VARCHAR(10) NOT NULL,
    metros_cuadrados INT NULL,
    acceso VARCHAR(50) NULL,
    material VARCHAR(50) NULL,
    tratamiento VARCHAR(50) NULL,
    CONSTRAINT fk_orden_contratante
    FOREIGN KEY (contratante_codigo) REFERENCES contratante(codigo)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

-- Datos ficticios iniciales
INSERT IGNORE INTO contratante (codigo, nombre, correo) VALUES
('ENT-0001', 'Edificio Mirador SpA', 'contacto@mirador.cl'),
('ENT-0002', 'Clínica Santa María Norte', 'operaciones@clinicasmn.cl'),
('ENT-0003', 'Hotel Cordillera', 'administracion@hotelcordillera.cl');

INSERT IGNORE INTO orden_limpieza
(codigo, tipo_orden, descripcion, cantidad_visitas, estado, contratante_codigo, metros_cuadrados, acceso, material, tratamiento)
VALUES
('LIM-0001', 'VIDRIOS', 'Limpieza ventanales fachada principal', 2, 'Pendiente', 'ENT-0001', 10, 'especial', NULL, NULL),
('LIM-0002', 'TAPICES', 'Limpieza sillones sala de espera', 3, 'En proceso', 'ENT-0002', NULL, NULL, 'cuero', 'profundo'),
('LIM-0003', 'VIDRIOS', 'Mamparas oficina piso 4', 1, 'Finalizada', 'ENT-0001', 25, 'normal', NULL, NULL);