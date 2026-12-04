-- 02_DML_catalogos.sql
-- Instalacion nueva; ejecutar en orden 00, 01, 02, 03 y 04.
-- Conectar como TP_U3_AD / 123.
-- No combinar estos pasos con el script completo.

WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK

-- -----------------------------------------------------------------------------
--  CAT_SEXOS
-- -----------------------------------------------------------------------------
INSERT INTO CAT_SEXOS (ID_SEXO, DESCRIPCION) VALUES ('M', 'Mujer');
INSERT INTO CAT_SEXOS (ID_SEXO, DESCRIPCION) VALUES ('H', 'Hombre');

-- -----------------------------------------------------------------------------
--  CAT_ESTADOS (32 entidades federativas)
-- -----------------------------------------------------------------------------
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Aguascalientes');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Baja California');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Baja California Sur');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Campeche');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Chiapas');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Chihuahua');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Ciudad de Mexico');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Coahuila');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Colima');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Durango');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Estado de Mexico');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Guanajuato');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Guerrero');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Hidalgo');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Jalisco');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Michoacan');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Morelos');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Nayarit');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Nuevo Leon');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Oaxaca');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Puebla');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Queretaro');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Quintana Roo');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('San Luis Potosi');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Sinaloa');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Sonora');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Tabasco');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Tamaulipas');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Tlaxcala');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Veracruz');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Yucatan');
INSERT INTO CAT_ESTADOS (NOMBRE) VALUES ('Zacatecas');

-- -----------------------------------------------------------------------------
--  CAT_CARRERAS
-- -----------------------------------------------------------------------------
INSERT INTO CAT_CARRERAS (NOMBRE) VALUES ('Ing. Sistemas Computacionales');
INSERT INTO CAT_CARRERAS (NOMBRE) VALUES ('Ing. Quimica');
INSERT INTO CAT_CARRERAS (NOMBRE) VALUES ('Ing. Industrial');
INSERT INTO CAT_CARRERAS (NOMBRE) VALUES ('Ing. Gestion Empresarial');
INSERT INTO CAT_CARRERAS (NOMBRE) VALUES ('Ing. Logistica');

-- -----------------------------------------------------------------------------
--  CAT_MATERIAS (catalogo de CatalogoController + checkboxes de los formularios)
-- -----------------------------------------------------------------------------
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Matematicas discretas');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Fundamentos de programacion');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Fisica general');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Ingles I');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Quimica');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Calculo diferencial');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Taller de etica');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Taller de investigacion');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Ciencias naturales');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Investigacion de operaciones');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Robotica');
INSERT INTO CAT_MATERIAS (NOMBRE) VALUES ('Calculo integral');

COMMIT;
