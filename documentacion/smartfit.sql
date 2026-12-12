DROP DATABASE IF EXISTS smartfit;
CREATE DATABASE smartfit;
USE smartfit;

CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(10) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE membresia (
    codigo VARCHAR(8) PRIMARY KEY,
    id_socio INT NOT NULL,
    tipo_plan VARCHAR(20) NOT NULL,
    nombre_plan VARCHAR(60) NOT NULL,
    fecha_inicio DATE NOT NULL,
    duracion_meses INT NOT NULL,
    tarifa_base INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
);

CREATE TABLE plan_estandar (
    codigo VARCHAR(8) PRIMARY KEY,
    sesiones_semanales INT NOT NULL,
    modalidad VARCHAR(20) NOT NULL,
    FOREIGN KEY (codigo) REFERENCES membresia(codigo)
);

CREATE TABLE plan_guiado (
    codigo VARCHAR(8) PRIMARY KEY,
    horas_asesoria INT NOT NULL,
    enfoque VARCHAR(20) NOT NULL,
    FOREIGN KEY (codigo) REFERENCES membresia(codigo)
);

-- datos de prueba
INSERT INTO socio (rut, nombre_completo, email, telefono) VALUES
('21456789-3', 'Diego Araya', 'diego.araya@gmail.com', '987654321'),
('20987654-1', 'Francisca Paredes', 'fran.paredes@gmail.com', '912345678');

INSERT INTO membresia (codigo, id_socio, tipo_plan, nombre_plan, fecha_inicio, duracion_meses, tarifa_base, estado) VALUES
('MEM-1024', 1, 'ESTANDAR', 'Plan Trimestral', '2026-12-01', 3, 25000, 'Activo'),
('MEM-2089', 2, 'GUIADO', 'Plan Personalizado', '2026-12-05', 6, 30000, 'Registrado');

INSERT INTO plan_estandar (codigo, sesiones_semanales, modalidad) VALUES
('MEM-1024', 4, 'Hibrida');

INSERT INTO plan_guiado (codigo, horas_asesoria, enfoque) VALUES
('MEM-2089', 12, 'Fuerza');