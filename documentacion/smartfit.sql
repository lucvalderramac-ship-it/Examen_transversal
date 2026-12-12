-- Base de datos para Gimnasio SmartFit Puerto El Llano

DROP DATABASE IF EXISTS smartfit;
CREATE DATABASE smartfit;
USE smartfit;

-- Tabla de socios
CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    fecha_registro DATE NOT NULL
);

-- Tabla principal de membresias
CREATE TABLE membresia (
    id_membresia INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    tipo_plan VARCHAR(20) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    costo_base INT NOT NULL,
    costo_total INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
);

-- Tabla hija para Plan Estandar
CREATE TABLE plan_estandar (
    id_membresia INT PRIMARY KEY,
    acceso_multisede BOOLEAN NOT NULL,
    recargo_multisede INT NOT NULL,
    FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia)
);

-- Tabla hija para Plan Guiado
CREATE TABLE plan_guiado (
    id_membresia INT PRIMARY KEY,
    entrenador_asignado VARCHAR(60) NOT NULL,
    sesiones_semanales INT NOT NULL,
    valor_por_sesion INT NOT NULL,
    FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia)
);


-- datos de prueba
INSERT INTO socio (rut, nombre, apellido, email, telefono, fecha_registro) VALUES
('21.456.789-3', 'Diego', 'Araya', 'diego.araya@gmail.com', '987654321', '2026-12-01'),
('20.987.654-1', 'Francisca', 'Paredes', 'fran.paredes@gmail.com', '912345678', '2026-12-05');

INSERT INTO membresia (id_socio, tipo_plan, fecha_inicio, fecha_termino, costo_base, costo_total, estado) VALUES
(1, 'ESTANDAR', '2026-12-01', '2027-01-01', 25000, 30000, 'Activo'),
(2, 'GUIADO', '2026-12-05', '2027-01-05', 30000, 54000, 'Registrado');

INSERT INTO plan_estandar (id_membresia, acceso_multisede, recargo_multisede) VALUES
(1, TRUE, 5000);

INSERT INTO plan_guiado (id_membresia, entrenador_asignado, sesiones_semanales, valor_por_sesion) VALUES
(2, 'Carlos Perez', 3, 8000);