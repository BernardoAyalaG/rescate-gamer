-- =====================================================================
-- Rescate Gamer - Script de base de datos (Oracle)
-- Tablas: TIPO_PEDIDO (catalogo), CLIENTE y PEDIDO
-- Ejecutar completo (F5 en SQL Developer / "Ejecutar script" en Database Actions)
-- con el usuario del proyecto. Se puede volver a ejecutar: borra y recrea todo.
-- =====================================================================

-- 1. Limpieza (el orden respeta las claves foraneas)
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE pedido PURGE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE cliente PURGE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE tipo_pedido PURGE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

-- 2. Catalogo de tipos de pedido
CREATE TABLE tipo_pedido (
    id_tipo   NUMBER(1)    CONSTRAINT pk_tipo_pedido PRIMARY KEY,
    prefijo   VARCHAR2(2)  NOT NULL CONSTRAINT uq_tipo_pedido_prefijo UNIQUE,
    nombre    VARCHAR2(30) NOT NULL
);

-- 3. Clientes (un cliente puede tener varios pedidos)
CREATE TABLE cliente (
    rut              VARCHAR2(10)  CONSTRAINT pk_cliente PRIMARY KEY,
    nombre_completo  VARCHAR2(100) NOT NULL,
    telefono         VARCHAR2(9)   NOT NULL,
    CONSTRAINT ck_cliente_rut      CHECK (REGEXP_LIKE(rut, '^[0-9]{7,8}-[0-9kK]$')),
    CONSTRAINT ck_cliente_telefono CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
);

-- 4. Pedidos (una sola tabla para los tres tipos: las columnas propias de
--    cada tipo quedan en NULL cuando no corresponden).
--    El precio final NO se guarda: es un valor calculado por la aplicacion.
--    El limite superior del anio de lanzamiento se valida en Java, porque un
--    CHECK no puede usar la fecha actual.
CREATE TABLE pedido (
    codigo            VARCHAR2(7)   CONSTRAINT pk_pedido PRIMARY KEY,
    id_tipo           NUMBER(1)     NOT NULL,
    rut_cliente       VARCHAR2(10)  NOT NULL,
    nombre_producto   VARCHAR2(100) NOT NULL,
    plataforma        VARCHAR2(15)  NOT NULL,
    precio_base       NUMBER(6)     NOT NULL,
    estado            VARCHAR2(20)  DEFAULT 'SOLICITADO' NOT NULL,
    -- datos propios de Juego fisico/retro (id_tipo = 1)
    condicion         VARCHAR2(10),
    anio_lanzamiento  NUMBER(4),
    -- datos propios de Hardware/periferico (id_tipo = 2)
    tipo_dispositivo  VARCHAR2(15),
    meses_garantia    NUMBER(2),
    -- datos propios de Edicion especial (id_tipo = 3)
    formato           VARCHAR2(20),
    unidades          NUMBER(5),

    CONSTRAINT fk_pedido_tipo    FOREIGN KEY (id_tipo)     REFERENCES tipo_pedido (id_tipo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),

    CONSTRAINT ck_pedido_codigo       CHECK (REGEXP_LIKE(codigo, '^(JF|HW|ED)-[0-9]{4}$')),
    CONSTRAINT ck_pedido_codigo_tipo  CHECK (   (id_tipo = 1 AND codigo LIKE 'JF-%')
                                             OR (id_tipo = 2 AND codigo LIKE 'HW-%')
                                             OR (id_tipo = 3 AND codigo LIKE 'ED-%')),
    CONSTRAINT ck_pedido_plataforma   CHECK (plataforma IN ('PC', 'PLAYSTATION', 'XBOX', 'NINTENDO', 'OTRA')),
    CONSTRAINT ck_pedido_precio       CHECK (precio_base BETWEEN 1000 AND 500000),
    CONSTRAINT ck_pedido_estado       CHECK (estado IN ('SOLICITADO', 'EN_PREPARACION', 'LISTO_PARA_RETIRO', 'ENTREGADO')),
    CONSTRAINT ck_pedido_condicion    CHECK (condicion IN ('NUEVO', 'USADO', 'RETRO')),
    CONSTRAINT ck_pedido_anio         CHECK (anio_lanzamiento >= 1980),
    CONSTRAINT ck_pedido_dispositivo  CHECK (tipo_dispositivo IN ('CONTROL', 'TECLADO', 'AUDIFONOS', 'CONSOLA', 'OTRO')),
    CONSTRAINT ck_pedido_garantia     CHECK (meses_garantia IN (0, 6, 12, 18, 24)),
    CONSTRAINT ck_pedido_formato      CHECK (formato IN ('DIGITAL_DELUXE', 'COLECCIONISTA', 'LIMITADA')),
    CONSTRAINT ck_pedido_unidades     CHECK (unidades BETWEEN 1 AND 10000),

    -- Cada tipo usa solo sus propias columnas
    CONSTRAINT ck_pedido_datos_tipo CHECK (
           (id_tipo = 1 AND condicion IS NOT NULL AND anio_lanzamiento IS NOT NULL
                        AND tipo_dispositivo IS NULL AND meses_garantia IS NULL
                        AND formato IS NULL AND unidades IS NULL)
        OR (id_tipo = 2 AND tipo_dispositivo IS NOT NULL AND meses_garantia IS NOT NULL
                        AND condicion IS NULL AND anio_lanzamiento IS NULL
                        AND formato IS NULL AND unidades IS NULL)
        OR (id_tipo = 3 AND formato IS NOT NULL AND unidades IS NOT NULL
                        AND condicion IS NULL AND anio_lanzamiento IS NULL
                        AND tipo_dispositivo IS NULL AND meses_garantia IS NULL)
    )
);

CREATE INDEX idx_pedido_cliente ON pedido (rut_cliente);

-- 5. Datos iniciales (todos ficticios)
INSERT INTO tipo_pedido (id_tipo, prefijo, nombre) VALUES (1, 'JF', 'Juego físico/retro');
INSERT INTO tipo_pedido (id_tipo, prefijo, nombre) VALUES (2, 'HW', 'Hardware/periférico');
INSERT INTO tipo_pedido (id_tipo, prefijo, nombre) VALUES (3, 'ED', 'Edición especial');

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES ('11111111-1', 'Camila Rojas Soto', '911111111');
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES ('22222222-2', 'Diego Fuentes Mena', '922222222');
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES ('15678901-K', 'Valentina Mora Díaz', '933333333');

INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, condicion, anio_lanzamiento)
VALUES ('JF-0001', 1, '11111111-1', 'Ocarina of Time', 'NINTENDO', 35000, 'SOLICITADO', 'RETRO', 1998);
INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, condicion, anio_lanzamiento)
VALUES ('JF-0002', 1, '22222222-2', 'Resident Evil 4', 'PLAYSTATION', 18000, 'EN_PREPARACION', 'USADO', 2005);

INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, tipo_dispositivo, meses_garantia)
VALUES ('HW-0001', 2, '11111111-1', 'Control inalámbrico', 'PLAYSTATION', 55000, 'SOLICITADO', 'CONTROL', 12);
INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, tipo_dispositivo, meses_garantia)
VALUES ('HW-0002', 2, '15678901-K', 'Teclado mecánico', 'PC', 40000, 'LISTO_PARA_RETIRO', 'TECLADO', 6);

INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, formato, unidades)
VALUES ('ED-0001', 3, '15678901-K', 'Elden Ring edición coleccionista', 'PC', 60000, 'SOLICITADO', 'COLECCIONISTA', 500);
INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, formato, unidades)
VALUES ('ED-0002', 3, '22222222-2', 'Hogwarts Legacy digital deluxe', 'XBOX', 45000, 'ENTREGADO', 'DIGITAL_DELUXE', 5000);

COMMIT;

-- 6. Consulta de verificacion (opcional)
-- SELECT p.codigo, t.nombre AS tipo, c.nombre_completo AS cliente, p.estado
-- FROM pedido p
-- JOIN tipo_pedido t ON t.id_tipo = p.id_tipo
-- JOIN cliente c     ON c.rut = p.rut_cliente
-- ORDER BY p.codigo;
