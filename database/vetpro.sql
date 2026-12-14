DROP DATABASE IF EXISTS vetpro;
CREATE DATABASE vetpro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vetpro;

CREATE TABLE estado (
    id_estado TINYINT     NOT NULL,
    nombre    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_estado PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_nombre UNIQUE (nombre)
);

CREATE TABLE tipo_paciente (
    id_tipo TINYINT     NOT NULL,
    nombre  VARCHAR(20) NOT NULL,
    CONSTRAINT pk_tipo_paciente PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_nombre UNIQUE (nombre)
);

CREATE TABLE tutor (
    rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_tutor PRIMARY KEY (rut),
    CONSTRAINT ck_tutor_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9Kk]$'),
    CONSTRAINT ck_tutor_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE paciente (
    codigo          VARCHAR(7)   NOT NULL,
    id_tipo         TINYINT      NOT NULL,
    nombre          VARCHAR(40)  NOT NULL,
    raza            VARCHAR(40)  NOT NULL,
    anio_nacimiento SMALLINT     NOT NULL,
    peso_kg         DECIMAL(5,2) NOT NULL,
    id_estado       TINYINT      NOT NULL,
    rut_tutor       VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (codigo),
    CONSTRAINT fk_paciente_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_paciente (id_tipo),
    CONSTRAINT fk_paciente_estado FOREIGN KEY (id_estado) REFERENCES estado (id_estado),
    CONSTRAINT fk_paciente_tutor FOREIGN KEY (rut_tutor)
        REFERENCES tutor (rut) ON DELETE RESTRICT,
    CONSTRAINT ck_paciente_codigo CHECK (codigo REGEXP '^(PER[0-9]{4}|GAT[0-9]{4}|AVE[0-9]{3})$'),
    CONSTRAINT ck_paciente_anio CHECK (anio_nacimiento >= 1990),
    CONSTRAINT ck_paciente_peso CHECK (peso_kg > 0 AND peso_kg <= 120)
);

CREATE TABLE perro (
    codigo  VARCHAR(7)  NOT NULL,
    tamano  VARCHAR(10) NOT NULL,
    vacunas TINYINT     NOT NULL,
    CONSTRAINT pk_perro PRIMARY KEY (codigo),
    CONSTRAINT fk_perro_paciente FOREIGN KEY (codigo)
        REFERENCES paciente (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_perro_tamano CHECK (tamano IN ('Pequeño', 'Mediano', 'Grande')),
    CONSTRAINT ck_perro_vacunas CHECK (vacunas BETWEEN 0 AND 15)
);

CREATE TABLE gato (
    codigo       VARCHAR(7)  NOT NULL,
    pelaje       VARCHAR(10) NOT NULL,
    esterilizado BOOLEAN     NOT NULL,
    CONSTRAINT pk_gato PRIMARY KEY (codigo),
    CONSTRAINT fk_gato_paciente FOREIGN KEY (codigo)
        REFERENCES paciente (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_gato_pelaje CHECK (pelaje IN ('Corto', 'Largo', 'Sin pelo'))
);

CREATE TABLE ave (
    codigo         VARCHAR(7)   NOT NULL,
    envergadura_cm DECIMAL(5,1) NOT NULL,
    dieta          VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_ave PRIMARY KEY (codigo),
    CONSTRAINT fk_ave_paciente FOREIGN KEY (codigo)
        REFERENCES paciente (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_ave_envergadura CHECK (envergadura_cm > 0 AND envergadura_cm <= 300),
    CONSTRAINT ck_ave_dieta CHECK (dieta IN ('Granívora', 'Frugívora', 'Insectívora'))
);

INSERT INTO estado (id_estado, nombre) VALUES
    (1, 'Ingresado'), (2, 'En tratamiento'), (3, 'Recuperado'), (4, 'Dado de alta');

INSERT INTO tipo_paciente (id_tipo, nombre) VALUES
    (1, 'Perro'), (2, 'Gato'), (3, 'Ave');

INSERT INTO tutor (rut, nombre_completo, telefono) VALUES
    ('12345678-5', 'Camila Rojas Soto',     '912345678'),
    ('15678234-3', 'Matías Fuentes Vera',   '987654321'),
    ('17890123-0', 'Constanza Pérez Lagos', '955512345'),
    ('9876543-3',  'Fundación Huellas del Sur', '944433221');

INSERT INTO paciente (codigo, id_tipo, nombre, raza, anio_nacimiento, peso_kg, id_estado, rut_tutor) VALUES
    ('PER0001', 1, 'Toby',   'Labrador',        2019, 29.50, 1, '12345678-5'),
    ('PER0002', 1, 'Luna',   'Poodle',          2021,  6.20, 2, '15678234-3'),
    ('PER0003', 1, 'Rocky',  'Pastor alemán',   2018, 34.00, 3, '17890123-0'),
    ('PER0004', 1, 'Canela', 'Quiltro',         2017, 12.80, 4, '12345678-5'),
    ('GAT0001', 2, 'Michi',  'Siamés',          2022,  4.10, 1, '15678234-3'),
    ('GAT0002', 2, 'Nube',   'Angora',          2020,  3.90, 2, '17890123-0'),
    ('AVE001',  3, 'Kiwi',   'Cacatúa',         2016,  0.55, 2, '9876543-3'),
    ('AVE002',  3, 'Pepa',   'Agapornis',       2023,  0.05, 1, '9876543-3');

INSERT INTO perro (codigo, tamano, vacunas) VALUES
    ('PER0001', 'Grande',  4),
    ('PER0002', 'Pequeño', 3),
    ('PER0003', 'Grande',  0),
    ('PER0004', 'Mediano', 6);

INSERT INTO gato (codigo, pelaje, esterilizado) VALUES
    ('GAT0001', 'Corto', TRUE),
    ('GAT0002', 'Largo', FALSE);

INSERT INTO ave (codigo, envergadura_cm, dieta) VALUES
    ('AVE001', 62.0, 'Granívora'),
    ('AVE002', 22.5, 'Frugívora');
