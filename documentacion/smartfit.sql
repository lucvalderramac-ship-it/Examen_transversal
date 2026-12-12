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