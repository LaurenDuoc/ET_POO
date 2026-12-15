-- SCRIPT SQL DE RESPALDO
-- CREACIÓN DE TABLAS
CREATE DATABASE IF NOT EXISTS copihue_express
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE copihue_express;

DROP TABLE IF EXISTS SOBRE;
DROP TABLE IF EXISTS PAQUETE;
DROP TABLE IF EXISTS CARGA;
DROP TABLE IF EXISTS ENVIO;
DROP TABLE IF EXISTS REMITENTE;

CREATE TABLE REMITENTE (
    rut              VARCHAR(10)  NOT NULL,
    rem_nom_completo VARCHAR(100) NOT NULL,
    rem_telefono     CHAR(9)      NOT NULL,
    CONSTRAINT REMITENTE_PK PRIMARY KEY (rut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ENVIO (
    cod_seguimiento    CHAR(9)       NOT NULL,
    REMITENTE_rut      VARCHAR(10)   NOT NULL,
    envio_tipo         VARCHAR(10)   NOT NULL CHECK (envio_tipo IN ('Sobre', 'Paquete', 'Carga')),
    envio_desc         VARCHAR(60)   NOT NULL,
    envio_destinatario VARCHAR(100)  NOT NULL,
    envio_c_destino    VARCHAR(60)   NOT NULL,
    envio_zona         VARCHAR(15)   NOT NULL CHECK (envio_zona IN ('Local', 'Regional', 'Nacional')),
    envio_estado       VARCHAR(15)   NOT NULL CHECK (envio_estado IN ('Admitido', 'En bodega', 'En ruta', 'Entregado')),
    CONSTRAINT ENVIO_PK PRIMARY KEY (cod_seguimiento),
    CONSTRAINT ENVIO_REMITENTE_FK FOREIGN KEY (REMITENTE_rut)
        REFERENCES REMITENTE (rut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE SOBRE (
    cod_seguimiento  CHAR(9)     NOT NULL,
    sobre_cant_hojas INT         NOT NULL CHECK (sobre_cant_hojas BETWEEN 1 AND 100),
    sobre_servicio   VARCHAR(15) NOT NULL CHECK (sobre_servicio IN ('Certificado', 'Normal')),
    CONSTRAINT SOBRE_PK PRIMARY KEY (cod_seguimiento),
    CONSTRAINT SOBRE_ENVIO_FK FOREIGN KEY (cod_seguimiento)
        REFERENCES ENVIO (cod_seguimiento) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE PAQUETE (
    cod_seguimiento CHAR(9)     NOT NULL,
    paquete_peso    INT         NOT NULL CHECK (paquete_peso BETWEEN 1 AND 30),
    paquete_tamano  VARCHAR(15) NOT NULL CHECK (paquete_tamano IN ('Grande', 'Mediano', 'PequeÃ±o')),
    CONSTRAINT PAQUETE_PK PRIMARY KEY (cod_seguimiento),
    CONSTRAINT PAQUETE_ENVIO_FK FOREIGN KEY (cod_seguimiento)
        REFERENCES ENVIO (cod_seguimiento) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE CARGA (
    cod_seguimiento   CHAR(9) NOT NULL,
    carga_peso        INT     NOT NULL CHECK (carga_peso BETWEEN 31 AND 1000),
    carga_cant_bultos INT     NOT NULL CHECK (carga_cant_bultos BETWEEN 1 AND 10),
    CONSTRAINT CARGA_PK PRIMARY KEY (cod_seguimiento),
    CONSTRAINT CARGA_ENVIO_FK FOREIGN KEY (cod_seguimiento)
        REFERENCES ENVIO (cod_seguimiento) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- DATOS DE PRUEBA PARA LA BD
-- INSERCION DE REMITENTES
INSERT INTO REMITENTE (rut, rem_nom_completo, rem_telefono) VALUES
    ('12345678-5', 'Camila Rojas Muñoz', '987654321'),
    ('18456789-K', 'Matías Soto Contreras', '912345678'),
    ('15987654-3', 'Valeria Fuentes Díaz', '956781234');

-- INSERCION DE ENVIOS
INSERT INTO ENVIO (cod_seguimiento, REMITENTE_rut, envio_tipo, envio_desc, envio_destinatario, envio_c_destino, envio_zona, envio_estado) VALUES
    ('SB-000125', '12345678-5', 'Sobre',   'Contrato notarial y escrituras',   'Andrés Silva Pérez',   'Los Ángeles', 'Regional', 'En bodega'),
    ('PQ-104233', '12345678-5', 'Paquete', 'Repuestos electrónicos delicados', 'Fernanda Tapia Ruiz',  'Talcahuano',  'Local',    'En ruta'),
    ('CG-020001', '12345678-5', 'Carga',   'Equipamiento industrial embalado', 'Constructora Sur Ltda', 'Santiago',    'Nacional', 'Admitido'),
    ('SB-000126', '18456789-K', 'Sobre',   'Certificados académicos originales', 'Jorge Morales Vera',   'Concepción',  'Local',    'Entregado'),
    ('PQ-104234', '18456789-K', 'Paquete', 'Caja con libros técnicos',         'Paula Herrera Gómez',  'Chillán',     'Regional', 'En bodega'),
    ('CG-020002', '15987654-3', 'Carga',   'Mobiliario de oficina desarmado',  'Clínica Biobío',       'San Pedro',   'Local',    'Admitido');

-- 3. Inserción en subtablas según el tipo de envío
INSERT INTO SOBRE (cod_seguimiento, sobre_cant_hojas, sobre_servicio) VALUES
    ('SB-000125', 60, 'Certificado'),
    ('SB-000126', 25, 'Normal');

INSERT INTO PAQUETE (cod_seguimiento, paquete_peso, paquete_tamano) VALUES
    ('PQ-104233', 8,  'Mediano'),
    ('PQ-104234', 15, 'Grande');

INSERT INTO CARGA (cod_seguimiento, carga_peso, carga_cant_bultos) VALUES
    ('CG-020001', 120, 3),
    ('CG-020002', 50,  2);