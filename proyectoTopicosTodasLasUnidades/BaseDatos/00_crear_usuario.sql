-- 00_crear_usuario.sql
-- Instalacion nueva; ejecutar en orden 00, 01, 02, 03 y 04.
-- Conectar como SYS AS SYSDBA.
-- No combinar estos pasos con el script completo.

WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
-- No se borra un usuario existente.

-- La contrasena va entre comillas dobles porque empieza con un numero
CREATE USER TP_U3_AD IDENTIFIED BY "123"
   DEFAULT TABLESPACE USERS
   TEMPORARY TABLESPACE TEMP
   QUOTA UNLIMITED ON USERS;

-- CONNECT  = iniciar sesion
-- RESOURCE = crear tablas, secuencias, triggers, procedimientos
GRANT CONNECT, RESOURCE TO TP_U3_AD;
