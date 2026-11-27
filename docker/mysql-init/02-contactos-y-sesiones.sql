-- ---------------------------------------------------------------------------
-- Migracion: consultas con datos de contacto propios + tablas de sesion.
--
-- 1. Las consultas (tbl_inquiries, tbl_general_inquiries) pasan a guardar
--    nombre, apellido, email y telefono de quien escribe. Antes cada consulta
--    anonima creaba un "usuario fantasma" en tbl_users; ahora tbl_users es solo
--    para cuentas registradas.
-- 2. user_id de las consultas pasa a ser opcional: solo se completa si quien
--    escribio tenia sesion iniciada.
-- 3. Se borran los usuarios fantasma (credencial generica, sin hash BCrypt).
-- 4. Tablas de Spring Session (sesiones guardadas en la base).
--
-- Se ejecuta solo en una base nueva (docker-entrypoint-initdb.d, despues del
-- seed 01). Para una base existente, correrlo una vez a mano:
--   docker exec -i sullivan-api-service-mysql-1 sh -c \
--     'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" sullivan_realty' \
--     < docker/mysql-init/02-contactos-y-sesiones.sql
-- Es idempotente: correrlo dos veces no rompe nada.
-- ---------------------------------------------------------------------------

USE sullivan_realty;

DROP PROCEDURE IF EXISTS add_column_if_missing;
DELIMITER //
CREATE PROCEDURE add_column_if_missing(IN tbl VARCHAR(64), IN col VARCHAR(64), IN ddl VARCHAR(255))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl AND COLUMN_NAME = col) THEN
        SET @s = CONCAT('ALTER TABLE ', tbl, ' ADD COLUMN ', col, ' ', ddl);
        PREPARE stmt FROM @s;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

CALL add_column_if_missing('tbl_inquiries', 'contact_first_name', 'VARCHAR(100) NULL');
CALL add_column_if_missing('tbl_inquiries', 'contact_surname', 'VARCHAR(100) NULL');
CALL add_column_if_missing('tbl_inquiries', 'contact_email', 'VARCHAR(200) NULL');
CALL add_column_if_missing('tbl_inquiries', 'contact_phone', 'VARCHAR(50) NULL');
CALL add_column_if_missing('tbl_general_inquiries', 'contact_first_name', 'VARCHAR(100) NULL');
CALL add_column_if_missing('tbl_general_inquiries', 'contact_surname', 'VARCHAR(100) NULL');
CALL add_column_if_missing('tbl_general_inquiries', 'contact_email', 'VARCHAR(200) NULL');
CALL add_column_if_missing('tbl_general_inquiries', 'contact_phone', 'VARCHAR(50) NULL');
DROP PROCEDURE add_column_if_missing;

-- Copia los datos de contacto desde el usuario al que apuntaba cada consulta.
UPDATE tbl_inquiries i JOIN tbl_users u ON u.user_id = i.user_id
SET i.contact_first_name = u.user_first_name,
    i.contact_surname    = u.user_surname,
    i.contact_email      = u.user_email,
    i.contact_phone      = u.user_phone
WHERE i.contact_email IS NULL OR i.contact_email = '';

UPDATE tbl_general_inquiries g JOIN tbl_users u ON u.user_id = g.user_id
SET g.contact_first_name = u.user_first_name,
    g.contact_surname    = u.user_surname,
    g.contact_email      = u.user_email,
    g.contact_phone      = u.user_phone
WHERE g.contact_email IS NULL OR g.contact_email = '';

-- Ya tienen todos sus datos: los campos de contacto pasan a ser obligatorios
-- y el vinculo con una cuenta, opcional.
ALTER TABLE tbl_inquiries
    MODIFY contact_first_name VARCHAR(100) NOT NULL,
    MODIFY contact_surname    VARCHAR(100) NOT NULL,
    MODIFY contact_email      VARCHAR(200) NOT NULL,
    MODIFY contact_phone      VARCHAR(50)  NOT NULL,
    MODIFY user_id BIGINT NULL;

ALTER TABLE tbl_general_inquiries
    MODIFY contact_first_name VARCHAR(100) NOT NULL,
    MODIFY contact_surname    VARCHAR(100) NOT NULL,
    MODIFY contact_email      VARCHAR(200) NOT NULL,
    MODIFY contact_phone      VARCHAR(50)  NOT NULL,
    MODIFY user_id BIGINT NULL;

-- Usuarios fantasma: los creaba una consulta anonima, con una credencial
-- generica cuya "contrasena" no es un hash BCrypt. Nadie puede iniciar sesion
-- con ellos. Se desvinculan sus consultas y se borran.
CREATE TEMPORARY TABLE ghost_users AS
SELECT u.user_id, u.credential_id
FROM tbl_users u
LEFT JOIN tbl_credential c ON c.id = u.credential_id
WHERE c.id IS NULL OR c.password NOT LIKE '$2%';

UPDATE tbl_inquiries SET user_id = NULL WHERE user_id IN (SELECT user_id FROM ghost_users);
UPDATE tbl_general_inquiries SET user_id = NULL WHERE user_id IN (SELECT user_id FROM ghost_users);
DELETE FROM tbl_users WHERE user_id IN (SELECT user_id FROM ghost_users);
DELETE FROM tbl_credential_role WHERE credential_id IN (SELECT credential_id FROM ghost_users);
DELETE FROM tbl_credential WHERE id IN (SELECT credential_id FROM ghost_users);
DROP TEMPORARY TABLE ghost_users;

-- Tablas de Spring Session (esquema oficial de spring-session-jdbc para MySQL).
CREATE TABLE IF NOT EXISTS SPRING_SESSION (
    PRIMARY_ID            CHAR(36)     NOT NULL,
    SESSION_ID            CHAR(36)     NOT NULL,
    CREATION_TIME         BIGINT       NOT NULL,
    LAST_ACCESS_TIME      BIGINT       NOT NULL,
    MAX_INACTIVE_INTERVAL INT          NOT NULL,
    EXPIRY_TIME           BIGINT       NOT NULL,
    PRINCIPAL_NAME        VARCHAR(100),
    CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID),
    UNIQUE INDEX SPRING_SESSION_IX1 (SESSION_ID),
    INDEX SPRING_SESSION_IX2 (EXPIRY_TIME),
    INDEX SPRING_SESSION_IX3 (PRINCIPAL_NAME)
) ENGINE = InnoDB ROW_FORMAT = DYNAMIC;

CREATE TABLE IF NOT EXISTS SPRING_SESSION_ATTRIBUTES (
    SESSION_PRIMARY_ID CHAR(36)     NOT NULL,
    ATTRIBUTE_NAME     VARCHAR(200) NOT NULL,
    ATTRIBUTE_BYTES    BLOB         NOT NULL,
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID)
        REFERENCES SPRING_SESSION (PRIMARY_ID) ON DELETE CASCADE
) ENGINE = InnoDB ROW_FORMAT = DYNAMIC;
