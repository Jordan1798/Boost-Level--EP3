CREATE TABLE sesion_jwt (
    id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL REFERENCES usuario(id) ON DELETE RESTRICT,
    creado_en TIMESTAMP WITH TIME ZONE NOT NULL,
    expira_en TIMESTAMP WITH TIME ZONE NOT NULL,
    revocado_en TIMESTAMP WITH TIME ZONE,
    CONSTRAINT ck_sesion_jwt_expiracion CHECK (expira_en > creado_en)
);

CREATE INDEX ix_sesion_jwt_usuario ON sesion_jwt (usuario_id, expira_en);

CREATE TABLE token_refresco (
    id UUID PRIMARY KEY,
    sesion_id UUID NOT NULL REFERENCES sesion_jwt(id) ON DELETE RESTRICT,
    token_hash CHAR(64) NOT NULL UNIQUE,
    creado_en TIMESTAMP WITH TIME ZONE NOT NULL,
    expira_en TIMESTAMP WITH TIME ZONE NOT NULL,
    revocado_en TIMESTAMP WITH TIME ZONE,
    CONSTRAINT ck_token_refresco_expiracion CHECK (expira_en > creado_en)
);

CREATE INDEX ix_token_refresco_sesion ON token_refresco (sesion_id, expira_en);
