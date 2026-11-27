-- ---------------------------------------------------------------------------
-- Unifica el tipo de propiedad duplicado "Terreno" (id viejo, generado por un
-- DataInitializer anterior) hacia "Lote" (el que ya traia el dump original).
--
-- UPDATE antes que DELETE: si alguna propiedad quedo con property_type_id
-- apuntando a "Terreno", el UPDATE la reapunta a "Lote" primero. Borrar
-- "Terreno" directo sin este paso habria dejado esas propiedades huerfanas
-- (property_type_id apuntando a una fila que ya no existe).
--
-- Uso:
--   docker exec -i sullivan-api-service-mysql-1 \
--     mysql -uroot -p"$DB_PASSWORD" sullivan_realty < docker/sql/unificar-lote-terreno.sql
-- ---------------------------------------------------------------------------

UPDATE tbl_property p
JOIN tbl_property_type terreno ON terreno.type_name = 'Terreno'
JOIN tbl_property_type lote    ON lote.type_name = 'Lote'
SET p.property_type_id = lote.id
WHERE p.property_type_id = terreno.id;

-- Ahora "Terreno" no tiene ninguna propiedad apuntandolo: se puede borrar sin
-- dejar huerfanos.
DELETE FROM tbl_property_type WHERE type_name = 'Terreno';

-- Verificacion: un solo tipo de propiedad para lotes/terrenos, sin duplicados.
SELECT id, type_name FROM tbl_property_type ORDER BY id;
