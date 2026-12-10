CREATE DATABASE IF NOT EXISTS cintaviva_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cintaviva_db;

-- 1. tabla Cliente
CREATE TABLE IF NOT EXISTS cliente (
                                       rut VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    correo VARCHAR(80) NOT NULL
    );

-- 2. tabla clase padre: TrabajoDigitalizacion
CREATE TABLE IF NOT EXISTS trabajo_digitalizacion (
                                                      codigo VARCHAR(8) PRIMARY KEY,
    tipo VARCHAR(25) NOT NULL,
    descripcion VARCHAR(120) NOT NULL,
    tarifa_base INT NOT NULL CHECK (tarifa_base BETWEEN 3000 AND 50000),
    estado VARCHAR(20) NOT NULL DEFAULT 'RECIBIDO',
    rut_cliente VARCHAR(10) NOT NULL,

    CONSTRAINT fk_trabajo_cliente
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT chk_tipo
    CHECK (tipo IN ('DIGITALIZACION DE VIDEO', 'ESCANEO FOTOGRAFICO')),

    CONSTRAINT chk_estado
    CHECK (estado IN ('RECIBIDO', 'DIGITALIZANDO', 'LISTO'))
    );

-- 3. tabla clase hija: DigitalizacionVideo
CREATE TABLE IF NOT EXISTS digitalizacion_video (
                                                    codigo VARCHAR(8) PRIMARY KEY,
    formato VARCHAR(10) NOT NULL CHECK (formato IN ('VHS', 'MINIDV', 'HI8')),
    duracion INT NOT NULL CHECK (duracion BETWEEN 5 AND 240),

    CONSTRAINT fk_video_trabajo
    FOREIGN KEY (codigo) REFERENCES trabajo_digitalizacion(codigo)
    ON DELETE CASCADE
    );

-- 4. tabla clase hija: EscaneoFotografico
CREATE TABLE IF NOT EXISTS escaneo_fotografico (
                                                   codigo VARCHAR(8) PRIMARY KEY,
    soporte VARCHAR(15) NOT NULL CHECK (soporte IN ('PAPEL', 'NEGATIVO', 'DIAPOSITIVA')),
    cantidad_fotos INT NOT NULL CHECK (cantidad_fotos BETWEEN 1 AND 200),

    CONSTRAINT fk_escaneo_trabajo
    FOREIGN KEY (codigo) REFERENCES trabajo_digitalizacion(codigo)
    ON DELETE CASCADE
    );