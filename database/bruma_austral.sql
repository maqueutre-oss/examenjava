-- =====================================================================
--  Bruma Austral - Tostaduría y tienda de café
--  Script de creación de la base de datos (MySQL 8.0 o superior)
--  Esquema normalizado hasta 3FN. El precio total NO se guarda porque
--  es un valor derivado: lo calcula cada clase del modelo (polimorfismo).
-- =====================================================================

DROP DATABASE IF EXISTS bruma_austral;
CREATE DATABASE bruma_austral CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bruma_austral;

-- ---------------------------------------------------------------------
-- Catálogo de países de origen (lista cerrada)
-- ---------------------------------------------------------------------
CREATE TABLE origen (
    id_origen   TINYINT      NOT NULL,
    nombre      VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_origen PRIMARY KEY (id_origen),
    CONSTRAINT uq_origen_nombre UNIQUE (nombre)
);

-- ---------------------------------------------------------------------
-- Catálogo de estados del pedido. El id define el orden del flujo:
-- 1 Recibido -> 2 En preparación -> 3 Listo -> 4 Entregado
-- ---------------------------------------------------------------------
CREATE TABLE estado_pedido (
    id_estado   TINYINT      NOT NULL,
    nombre      VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_pedido PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_nombre UNIQUE (nombre)
);

-- ---------------------------------------------------------------------
-- Entidad relacionada: cliente (1 cliente -> N pedidos)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente       INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    correo           VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT chk_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- ---------------------------------------------------------------------
-- Elemento principal: pedido (datos comunes a los tres tipos)
-- ---------------------------------------------------------------------
CREATE TABLE pedido (
    codigo       CHAR(8)                            NOT NULL,
    tipo         ENUM('GRANO', 'MOLIDO', 'CAPSULAS') NOT NULL,
    variedad     VARCHAR(60)                        NOT NULL,
    id_origen    TINYINT                            NOT NULL,
    intensidad   TINYINT                            NOT NULL,
    id_estado    TINYINT                            NOT NULL DEFAULT 1,
    id_cliente   INT                                NOT NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (codigo),
    CONSTRAINT chk_pedido_codigo CHECK (codigo REGEXP '^CAF-[0-9]{4}$'),
    CONSTRAINT chk_pedido_intensidad CHECK (intensidad BETWEEN 1 AND 10),
    CONSTRAINT fk_pedido_origen FOREIGN KEY (id_origen) REFERENCES origen (id_origen),
    CONSTRAINT fk_pedido_estado FOREIGN KEY (id_estado) REFERENCES estado_pedido (id_estado),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

-- ---------------------------------------------------------------------
-- Datos propios de cada tipo (una tabla por subclase).
-- La PK es a la vez FK hacia pedido: relación 1 a 0..1.
-- ---------------------------------------------------------------------
CREATE TABLE pedido_grano (
    codigo        CHAR(8)                          NOT NULL,
    peso_gramos   SMALLINT                         NOT NULL,
    nivel_tueste  ENUM('CLARO', 'MEDIO', 'OSCURO') NOT NULL,
    CONSTRAINT pk_pedido_grano PRIMARY KEY (codigo),
    CONSTRAINT chk_grano_peso CHECK (peso_gramos BETWEEN 250 AND 5000),
    CONSTRAINT fk_grano_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
);

CREATE TABLE pedido_molido (
    codigo           CHAR(8)                                                NOT NULL,
    cantidad_bolsas  TINYINT                                                NOT NULL,
    tipo_molienda    ENUM('ESPRESSO', 'FILTRADO', 'PRENSA_FRANCESA', 'MOKA') NOT NULL,
    CONSTRAINT pk_pedido_molido PRIMARY KEY (codigo),
    CONSTRAINT chk_molido_bolsas CHECK (cantidad_bolsas BETWEEN 1 AND 20),
    CONSTRAINT fk_molido_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
);

CREATE TABLE pedido_capsulas (
    codigo          CHAR(8)                                          NOT NULL,
    cantidad_cajas  TINYINT                                          NOT NULL,
    compatibilidad  ENUM('NESPRESSO', 'DOLCE_GUSTO', 'COMPOSTABLE_PRO') NOT NULL,
    CONSTRAINT pk_pedido_capsulas PRIMARY KEY (codigo),
    CONSTRAINT chk_capsulas_cajas CHECK (cantidad_cajas BETWEEN 1 AND 15),
    CONSTRAINT fk_capsulas_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Datos de los catálogos
-- ---------------------------------------------------------------------
INSERT INTO origen (id_origen, nombre) VALUES
    (1, 'Colombia'),
    (2, 'Brasil'),
    (3, 'Etiopía'),
    (4, 'Perú'),
    (5, 'Guatemala');

INSERT INTO estado_pedido (id_estado, nombre) VALUES
    (1, 'Recibido'),
    (2, 'En preparación'),
    (3, 'Listo'),
    (4, 'Entregado');
