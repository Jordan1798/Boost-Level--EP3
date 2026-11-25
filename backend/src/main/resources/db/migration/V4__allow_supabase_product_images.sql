-- Preserve legacy img/... values and allow public URLs only below a Supabase
-- project host and the productos/ prefix. This migration does not rewrite rows.
ALTER TABLE producto DROP CONSTRAINT ck_producto_imagen_local;
ALTER TABLE producto ADD CONSTRAINT ck_producto_imagen_local CHECK (
    imagen LIKE 'img/%'
    OR imagen ~ '^https://[A-Za-z0-9.-]+\.supabase\.co/storage/v1/object/public/[A-Za-z0-9_-]+/productos/[A-Fa-f0-9-]+\.(jpg|png|webp)$'
);
