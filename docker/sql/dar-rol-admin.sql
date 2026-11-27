-- ---------------------------------------------------------------------------
-- Da ROLE_ADMIN y ROLE_AGENT a un usuario existente.
--
-- El registro publico asigna solo ROLE_USER. Normalmente el primer admin lo
-- crea el backend al arrancar (variables ADMIN_* del .env); este script sirve
-- para promover a admin una cuenta que ya existe.
--
-- Uso (cambia el username antes de correrlo):
--   docker exec -i sullivan-api-service-mysql-1 \
--     mysql -uroot -p"$DB_PASSWORD" sullivan_realty < docker/sql/dar-rol-admin.sql
-- ---------------------------------------------------------------------------

SET @username = 'CAMBIAR_POR_USERNAME';

-- INSERT ... SELECT en vez de valores fijos: resuelve los ids en la misma
-- sentencia, asi no hay que ir a buscarlos a mano.
-- NOT EXISTS lo hace idempotente: correrlo dos veces no rompe la PK compuesta.
INSERT INTO tbl_credential_role (credential_id, role_id)
SELECT c.id, r.role_id
FROM tbl_credential c
JOIN tbl_role r ON r.role_name IN ('ROLE_ADMIN', 'ROLE_AGENT')
WHERE c.credential_username = @username
  AND NOT EXISTS (
      SELECT 1 FROM tbl_credential_role cr
      WHERE cr.credential_id = c.id AND cr.role_id = r.role_id
  );

-- Verificacion: tiene que listar ROLE_USER (el original) + ROLE_ADMIN + ROLE_AGENT.
SELECT c.credential_username, r.role_name
FROM tbl_credential c
JOIN tbl_credential_role cr ON cr.credential_id = c.id
JOIN tbl_role r             ON r.role_id = cr.role_id
WHERE c.credential_username = @username;
