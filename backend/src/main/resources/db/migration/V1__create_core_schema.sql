CREATE TABLE categoria (
    id VARCHAR(36) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX uk_categoria_nombre_normalizado
    ON categoria (LOWER(BTRIM(nombre)));
ALTER TABLE categoria ADD CONSTRAINT ck_categoria_nombre_no_vacio
    CHECK (LENGTH(BTRIM(nombre)) > 0);

CREATE TABLE producto (
    id VARCHAR(30) PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500) NOT NULL DEFAULT '',
    imagen VARCHAR(200) NOT NULL,
    precio BIGINT NOT NULL,
    precio_oferta BIGINT,
    stock INTEGER NOT NULL,
    umbral_critico INTEGER,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0,
    categoria_id VARCHAR(36) NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria (id) ON DELETE RESTRICT,
    CONSTRAINT ck_producto_codigo_normalizado CHECK (codigo = UPPER(BTRIM(codigo))),
    CONSTRAINT ck_producto_id_es_codigo CHECK (id = codigo),
    CONSTRAINT ck_producto_nombre_no_vacio CHECK (LENGTH(BTRIM(nombre)) > 0),
    CONSTRAINT ck_producto_imagen_local CHECK (imagen LIKE 'img/%'),
    CONSTRAINT ck_producto_precio CHECK (precio BETWEEN 0 AND 9007199254740991),
    CONSTRAINT ck_producto_precio_oferta CHECK (
        precio_oferta IS NULL OR (precio_oferta BETWEEN 0 AND 9007199254740991 AND precio_oferta < precio)
    ),
    CONSTRAINT ck_producto_stock CHECK (stock >= 0),
    CONSTRAINT ck_producto_umbral CHECK (umbral_critico IS NULL OR umbral_critico >= 0)
);

CREATE INDEX ix_producto_categoria_activo ON producto (categoria_id, activo);
CREATE INDEX ix_producto_critico ON producto (activo, stock) WHERE umbral_critico IS NOT NULL;

CREATE TABLE usuario (
    id UUID PRIMARY KEY,
    run VARCHAR(10) NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    region VARCHAR(100) NOT NULL,
    comuna VARCHAR(100) NOT NULL,
    direccion VARCHAR(300) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_usuario_run_normalizado CHECK (
        run = UPPER(REGEXP_REPLACE(BTRIM(run), '[.[:space:]-]', '', 'g'))
        AND run ~ '^[0-9]{7,8}[0-9K]$'
    ),
    CONSTRAINT ck_usuario_nombre CHECK (LENGTH(BTRIM(nombre)) > 0),
    CONSTRAINT ck_usuario_apellidos CHECK (LENGTH(BTRIM(apellidos)) > 0),
    CONSTRAINT ck_usuario_correo_normalizado CHECK (
        correo = LOWER(BTRIM(correo))
        AND correo ~ '^[^[:space:]@]+@(duoc\.cl|profesor\.duoc\.cl|gmail\.com)$'
    ),
    CONSTRAINT ck_usuario_region CHECK (LENGTH(BTRIM(region)) > 0),
    CONSTRAINT ck_usuario_comuna CHECK (LENGTH(BTRIM(comuna)) > 0),
    CONSTRAINT ck_usuario_direccion CHECK (LENGTH(BTRIM(direccion)) > 0),
    CONSTRAINT ck_usuario_password_hash CHECK (LENGTH(BTRIM(password_hash)) > 0),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN', 'VENDEDOR', 'CLIENTE'))
);

CREATE UNIQUE INDEX uk_usuario_run_normalizado ON usuario (UPPER(BTRIM(run)));
CREATE UNIQUE INDEX uk_usuario_correo_normalizado ON usuario (LOWER(BTRIM(correo)));

CREATE TABLE boleta (
    id UUID PRIMARY KEY,
    intento_id VARCHAR(100) NOT NULL UNIQUE,
    creado_en TIMESTAMP WITH TIME ZONE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    cliente_id UUID,
    contacto_nombre VARCHAR(50) NOT NULL,
    contacto_apellidos VARCHAR(100) NOT NULL,
    contacto_correo VARCHAR(100) NOT NULL,
    modalidad_entrega VARCHAR(20) NOT NULL,
    region_entrega VARCHAR(100) NOT NULL DEFAULT '',
    comuna_entrega VARCHAR(100) NOT NULL DEFAULT '',
    direccion_entrega VARCHAR(300) NOT NULL DEFAULT '',
    subtotal BIGINT NOT NULL,
    descuento BIGINT NOT NULL,
    costo_entrega BIGINT NOT NULL DEFAULT 0,
    total BIGINT NOT NULL,
    CONSTRAINT fk_boleta_cliente FOREIGN KEY (cliente_id)
        REFERENCES usuario (id) ON DELETE RESTRICT,
    CONSTRAINT ck_boleta_intento CHECK (LENGTH(BTRIM(intento_id)) > 0),
    CONSTRAINT ck_boleta_estado CHECK (estado = 'CONFIRMADO'),
    CONSTRAINT ck_boleta_contacto CHECK (
        LENGTH(BTRIM(contacto_nombre)) > 0 AND LENGTH(BTRIM(contacto_apellidos)) > 0
        AND contacto_correo = LOWER(BTRIM(contacto_correo))
        AND contacto_correo ~ '^[^[:space:]@]+@(duoc\.cl|profesor\.duoc\.cl|gmail\.com)$'
    ),
    CONSTRAINT ck_boleta_entrega CHECK (
        (modalidad_entrega = 'DOMICILIO'
            AND LENGTH(BTRIM(region_entrega)) > 0
            AND LENGTH(BTRIM(comuna_entrega)) > 0
            AND LENGTH(BTRIM(direccion_entrega)) > 0)
        OR (modalidad_entrega = 'RETIRO'
            AND region_entrega = '' AND comuna_entrega = '' AND direccion_entrega = '')
    ),
    CONSTRAINT ck_boleta_modalidad CHECK (modalidad_entrega IN ('DOMICILIO', 'RETIRO')),
    CONSTRAINT ck_boleta_subtotal CHECK (subtotal BETWEEN 0 AND 9007199254740991),
    CONSTRAINT ck_boleta_descuento CHECK (descuento BETWEEN 0 AND subtotal),
    CONSTRAINT ck_boleta_costo_entrega CHECK (costo_entrega BETWEEN 0 AND 9007199254740991),
    CONSTRAINT ck_boleta_total CHECK (
        total BETWEEN 0 AND 9007199254740991 AND total = subtotal - descuento + costo_entrega
    )
);

CREATE INDEX ix_boleta_cliente_fecha ON boleta (cliente_id, creado_en DESC);
CREATE INDEX ix_boleta_estado_fecha ON boleta (estado, creado_en DESC);

CREATE TABLE detalle_boleta (
    id UUID PRIMARY KEY,
    boleta_id UUID NOT NULL,
    producto_id VARCHAR(30) NOT NULL,
    posicion INTEGER NOT NULL,
    codigo_producto VARCHAR(30) NOT NULL,
    nombre_producto VARCHAR(100) NOT NULL,
    precio_lista BIGINT NOT NULL,
    precio_unitario BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,
    subtotal BIGINT NOT NULL,
    CONSTRAINT fk_detalle_boleta FOREIGN KEY (boleta_id)
        REFERENCES boleta (id) ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE RESTRICT,
    CONSTRAINT uk_detalle_boleta_producto UNIQUE (boleta_id, producto_id),
    CONSTRAINT uk_detalle_boleta_posicion UNIQUE (boleta_id, posicion),
    CONSTRAINT ck_detalle_posicion CHECK (posicion >= 0),
    CONSTRAINT ck_detalle_codigo CHECK (codigo_producto = UPPER(BTRIM(codigo_producto))),
    CONSTRAINT ck_detalle_nombre CHECK (LENGTH(BTRIM(nombre_producto)) > 0),
    CONSTRAINT ck_detalle_precios CHECK (
        precio_lista BETWEEN 0 AND 9007199254740991
        AND precio_unitario BETWEEN 0 AND precio_lista
    ),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_subtotal CHECK (subtotal = precio_unitario * cantidad)
);
