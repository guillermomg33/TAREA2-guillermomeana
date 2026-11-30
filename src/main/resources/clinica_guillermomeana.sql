SET NAMES utf8mb4;
DROP DATABASE IF EXISTS clinica_guillermomeana;
CREATE DATABASE clinica_guillermomeana CHARACTER SET utf8mb4;
USE clinica_guillermomeana;

-- Empleados: una tabla por subclase que comparte la PK de empleado
CREATE TABLE empleado (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(50)  NOT NULL,
    apellidos  VARCHAR(100) NOT NULL,
    telefono   VARCHAR(15)  NOT NULL,
    email      VARCHAR(100) NOT NULL,
    nif_nie    CHAR(9)      NOT NULL UNIQUE,
    direccion  VARCHAR(150) NOT NULL
);

CREATE TABLE secretariado (
    id_empleado        INT PRIMARY KEY,
    anios_experiencia  INT NOT NULL DEFAULT 0 CHECK (anios_experiencia >= 0),
    FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE
);

CREATE TABLE enfermeria (
    id_empleado  INT PRIMARY KEY,
    categoria    ENUM('A','B','C') NOT NULL,
    FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE
);

CREATE TABLE cirujano (
    id_empleado  INT PRIMARY KEY,
    FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE
);

-- Catálogo fijo, mismos ids que el enum Especialidad
CREATE TABLE especialidad (
    id      TINYINT PRIMARY KEY,
    nombre  VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE cirujano_especialidad (
    id_cirujano      INT,
    id_especialidad  TINYINT,
    PRIMARY KEY (id_cirujano, id_especialidad),
    FOREIGN KEY (id_cirujano) REFERENCES cirujano (id_empleado) ON DELETE CASCADE,
    FOREIGN KEY (id_especialidad) REFERENCES especialidad (id)
);

CREATE TABLE credenciales (
    usuario      VARCHAR(30) PRIMARY KEY,
    password     VARCHAR(30) NOT NULL,
    perfil       ENUM('SECRETARIADO','ENFERMERIA','CIRUGIA') NOT NULL,
    id_empleado  INT NOT NULL UNIQUE,
    FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE
);

-- Pacientes: las alergias de cada historial van en ficheros .dat, no aquí
CREATE TABLE paciente (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(150) NOT NULL,
    fecha_nac  DATE         NOT NULL,
    telefono   VARCHAR(15)  NOT NULL,
    email      VARCHAR(100),
    direccion  VARCHAR(150),
    nif_nie    CHAR(9)      NOT NULL UNIQUE
);

CREATE TABLE historial (
    num_historia  INT AUTO_INCREMENT PRIMARY KEY,
    descripcion   TEXT,
    id_paciente   INT NOT NULL UNIQUE,
    FOREIGN KEY (id_paciente) REFERENCES paciente (id) ON DELETE CASCADE
);

-- Tratamientos y citas: una tabla por subclase de cita
CREATE TABLE tratamiento (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    fecha_inicio    DATE         NOT NULL,
    consentimiento  BOOLEAN      NOT NULL DEFAULT FALSE,
    id_paciente     INT          NOT NULL,
    FOREIGN KEY (id_paciente) REFERENCES paciente (id) ON DELETE CASCADE
);

CREATE TABLE cita (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora      DATETIME NOT NULL,
    anotacion       TEXT     NOT NULL,
    id_tratamiento  INT      NOT NULL,
    id_enfermero    INT      NOT NULL,
    FOREIGN KEY (id_tratamiento) REFERENCES tratamiento (id) ON DELETE CASCADE,
    FOREIGN KEY (id_enfermero) REFERENCES enfermeria (id_empleado)
);

CREATE TABLE revision (
    id_cita  INT PRIMARY KEY,
    FOREIGN KEY (id_cita) REFERENCES cita (id) ON DELETE CASCADE
);

CREATE TABLE intervencion (
    id_cita           INT PRIMARY KEY,
    duracion_minutos  INT NOT NULL CHECK (duracion_minutos > 0),
    FOREIGN KEY (id_cita) REFERENCES cita (id) ON DELETE CASCADE
);

CREATE TABLE intervencion_cirujano (
    id_cita      INT,
    id_cirujano  INT,
    PRIMARY KEY (id_cita, id_cirujano),
    FOREIGN KEY (id_cita) REFERENCES intervencion (id_cita) ON DELETE CASCADE,
    FOREIGN KEY (id_cirujano) REFERENCES cirujano (id_empleado)
);

INSERT INTO especialidad VALUES
    (1, 'Odontología'), (2, 'Fisioterapia'), (3, 'Ginecología'), (4, 'Cirugía plástica'),
    (5, 'Digestivo'), (6, 'Cirugía pediátrica'), (7, 'Radiología'), (8, 'Geriatría');

-- Datos de prueba: un empleado de cada tipo con sus credenciales
INSERT INTO empleado VALUES
    (1, 'Laura',  'García Fernández', '600111222', 'laura@clinica.es',  '12345678Z', 'C/ Uría 10, Oviedo'),
    (2, 'Marcos', 'López Suárez',     '600333444', 'marcos@clinica.es', '87654321X', 'C/ Corrida 5, Gijón'),
    (3, 'Elena',  'Martínez Ruiz',    '600555666', 'elena@clinica.es',  'X1234567L', 'Av. Galicia 22, Oviedo');
INSERT INTO secretariado VALUES (1, 5);
INSERT INTO enfermeria VALUES (2, 'B');
INSERT INTO cirujano VALUES (3);
INSERT INTO cirujano_especialidad VALUES (3, 1), (3, 4);
INSERT INTO credenciales VALUES
    ('laura',  'laura123',  'SECRETARIADO', 1),
    ('marcos', 'marcos123', 'ENFERMERIA',   2),
    ('elena',  'elena123',  'CIRUGIA',      3);
