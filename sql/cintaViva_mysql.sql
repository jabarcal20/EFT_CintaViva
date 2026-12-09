-- 1. Tabla de Clientes (C4)
CREATE TABLE cliente (
                         rut VARCHAR(12) PRIMARY KEY,
                         nombre VARCHAR(60) NOT NULL,
                         correo VARCHAR(100) NOT NULL
);

-- 2. Tabla de Trabajos de Digitalización (C1, C5, C6)
CREATE TABLE trabajo_digitalizacion (
                                        id VARCHAR(10) PRIMARY KEY,
                                        tipo_trabajo VARCHAR(20) NOT NULL, -- 'VIDEO' o 'FOTO'
                                        descripcion VARCHAR(120) NOT NULL,
                                        tarifa_base INT NOT NULL CHECK (tarifa_base BETWEEN 3000 AND 50000),
                                        estado VARCHAR(25) NOT NULL DEFAULT 'RECIBIDO',
                                        rut_cliente VARCHAR(12) NOT NULL,

    -- Campos exclusivos de DigitalizacionVideo (NULL si es foto)
                                        formato_cinta VARCHAR(15) NULL,    -- 'VHS', 'MINIDV', 'HI8'
                                        duracion_minutos INT NULL CHECK (duracion_minutos BETWEEN 5 AND 240),

    -- Campos exclusivos de EscaneoFotografico (NULL si es video)
                                        soporte_foto VARCHAR(20) NULL,     -- 'PAPEL', 'NEGATIVO', 'DIAPOSITIVA'
                                        cantidad_fotos INT NULL CHECK (cantidad_fotos BETWEEN 1 AND 200),

                                        CONSTRAINT fk_trabajo_cliente
                                            FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
                                                ON UPDATE CASCADE
                                                ON DELETE RESTRICT,

                                        CONSTRAINT chk_tipo_trabajo
                                            CHECK (tipo_trabajo IN ('VIDEO', 'FOTO')),

                                        CONSTRAINT chk_estado
                                            CHECK (estado IN ('RECIBIDO', 'DIGITALIZANDO', 'LISTO_PARA_ENTREGA'))
);