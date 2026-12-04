-- =============================================================================
--  TP_U3_AD_script_completo.sql
--  Sistema de Control Escolar (proyecto TP_U3_A1) - Oracle 19c sin PDB (non-CDB)
--
--  Todo en un solo archivo: usuario, esquema (DDL), catalogos y datos de
--  prueba (DML) y consultas con JOIN.
--
--  COMO EJECUTARLO (SQL*Plus, en una terminal dentro de la carpeta del archivo):
--     sqlplus /nolog
--     CONN SYS/ORACLE AS SYSDBA
--     @TP_U3_AD_script_completo.sql
--  (ORACLE es la contrasena de SYS de los ejemplos del docente; usa la tuya.)
--  En SQL Developer: conexion SYS como SYSDBA, abrir este archivo y F5.
--
--  La seccion 1 se ejecuta como SYS; a partir de la seccion 2 el propio script
--  se conecta como TP_U3_AD / 123.
--
--  Solo para instalaciones nuevas. Si el usuario ya existe, se detiene.
--  Para bases existentes, usar 05_domicilio_solo_estado.sql como TP_U3_AD.
--  Archivo sin acentos (solo ASCII): no requiere configurar codificacion.
--
--  Modelo (las tablas de catalogo llevan el prefijo CAT_):
--
--     CAT_SEXOS 1 --< N ALUMNO >-- N - 1 CAT_CARRERAS
--                         | 1
--               +---------+----------+
--               | 1                  | N
--           DOMICILIO          ALUMNO_MATERIA >-- N - 1 CAT_MATERIAS
--               | N
--               +--> 1 CAT_ESTADOS
--
--  * ALUMNO - CAT_MATERIAS es N:M (un alumno lleva varias materias y una
--    materia la llevan varios alumnos), por eso se resuelve con ALUMNO_MATERIA.
--  * ALUMNO - DOMICILIO es 1:1 (UNIQUE en DOMICILIO.NO_CONTROL).
--  * El alumno se identifica por su numero de control (NO_CONTROL es la
--    llave primaria de ALUMNO y la llave foranea en DOMICILIO y ALUMNO_MATERIA).
--
--  GENERATED ALWAYS AS IDENTITY (el ID se genera solo y va sumando):
--    CAT_ESTADOS, CAT_CARRERAS, CAT_MATERIAS y DOMICILIO.
--    No lo llevan: CAT_SEXOS (su clave es fija: 'M' Mujer, 'H' Hombre),
--    ALUMNO (su llave es el numero de control que asigna la escuela) ni
--    ALUMNO_MATERIA (su llave es la pareja NO_CONTROL + ID_MATERIA, que ademas
--    evita inscribir la misma materia dos veces al mismo alumno).
--
--  Columna ESTATUS ('A' = Activo, 'I' = Inactivo):
--    ALUMNO       : la baja de un alumno es logica, no se borra su historial.
--    CAT_CARRERAS : una carrera puede dejar de ofertarse, pero los alumnos
--                   que ya la cursan siguen apuntando a ella.
--    CAT_MATERIAS : igual que carrera, se puede retirar del catalogo sin
--                   romper las inscripciones existentes.
--    No la llevan CAT_SEXOS y CAT_ESTADOS (catalogos fijos que no cambian),
--    DOMICILIO (depende del alumno y sigue su estatus) ni ALUMNO_MATERIA
--    (es solo la relacion; si el alumno deja la materia se borra la fila).
-- =============================================================================


-- #############################################################################
--  1. USUARIO TP_U3_AD (ejecutado como SYS)
-- #############################################################################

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



-- #############################################################################
--  2. ESQUEMA (DDL) - conectado como TP_U3_AD
-- #############################################################################

CONNECT TP_U3_AD/123

-- -----------------------------------------------------------------------------
--  CATALOGOS
-- -----------------------------------------------------------------------------
-- Clave fija de una letra: 'M' = Mujer, 'H' = Hombre
CREATE TABLE CAT_SEXOS (
   ID_SEXO      CHAR(1)       NOT NULL,
   DESCRIPCION  VARCHAR2(15)  NOT NULL,
   CONSTRAINT PK_CAT_SEXOS             PRIMARY KEY (ID_SEXO),
   CONSTRAINT UQ_CAT_SEXOS_DESCRIPCION UNIQUE (DESCRIPCION),
   CONSTRAINT CK_CAT_SEXOS_ID          CHECK (ID_SEXO IN ('M', 'H'))
);

CREATE TABLE CAT_ESTADOS (
   ID_ESTADO  NUMBER(2)     GENERATED ALWAYS AS IDENTITY,
   NOMBRE     VARCHAR2(30)  NOT NULL,
   CONSTRAINT PK_CAT_ESTADOS        PRIMARY KEY (ID_ESTADO),
   CONSTRAINT UQ_CAT_ESTADOS_NOMBRE UNIQUE (NOMBRE)
);

CREATE TABLE CAT_CARRERAS (
   ID_CARRERA  NUMBER(4)     GENERATED ALWAYS AS IDENTITY,
   NOMBRE      VARCHAR2(60)  NOT NULL,
   ESTATUS     CHAR(1)       DEFAULT 'A' NOT NULL,
   CONSTRAINT PK_CAT_CARRERAS         PRIMARY KEY (ID_CARRERA),
   CONSTRAINT UQ_CAT_CARRERAS_NOMBRE  UNIQUE (NOMBRE),
   CONSTRAINT CK_CAT_CARRERAS_ESTATUS CHECK (ESTATUS IN ('A', 'I'))
);

CREATE TABLE CAT_MATERIAS (
   ID_MATERIA  NUMBER(4)     GENERATED ALWAYS AS IDENTITY,
   NOMBRE      VARCHAR2(60)  NOT NULL,
   ESTATUS     CHAR(1)       DEFAULT 'A' NOT NULL,
   CONSTRAINT PK_CAT_MATERIAS         PRIMARY KEY (ID_MATERIA),
   CONSTRAINT UQ_CAT_MATERIAS_NOMBRE  UNIQUE (NOMBRE),
   CONSTRAINT CK_CAT_MATERIAS_ESTATUS CHECK (ESTATUS IN ('A', 'I'))
);


-- -----------------------------------------------------------------------------
--  ALUMNO
--  Reglas tomadas de ValidadorAlumno y AlumnoController:
--    - El numero de control identifica al alumno (llave primaria).
--    - Correo unico sin distinguir mayusculas (equalsIgnoreCase) y con
--      el mismo formato que valida la aplicacion.
--    - Semestre de 1 a 12, promedio de 0 a 10.
-- -----------------------------------------------------------------------------
CREATE TABLE ALUMNO (
   NO_CONTROL        VARCHAR2(10)   NOT NULL,
   NOMBRE            VARCHAR2(50)   NOT NULL,
   AP_PATERNO        VARCHAR2(50)   NOT NULL,
   AP_MATERNO        VARCHAR2(50)   NOT NULL,
   ID_SEXO           CHAR(1)        NOT NULL,
   FECHA_NACIMIENTO  DATE           NOT NULL,
   CORREO            VARCHAR2(100)  NOT NULL,
   ID_CARRERA        NUMBER(4)      NOT NULL,
   SEMESTRE          NUMBER(2)      NOT NULL,
   PROMEDIO          NUMBER(4,2)    NOT NULL,
   ESTATUS           CHAR(1)        DEFAULT 'A' NOT NULL,
   CONSTRAINT PK_ALUMNO            PRIMARY KEY (NO_CONTROL),
   CONSTRAINT FK_ALUMNO_SEXO       FOREIGN KEY (ID_SEXO)    REFERENCES CAT_SEXOS (ID_SEXO),
   CONSTRAINT FK_ALUMNO_CARRERA    FOREIGN KEY (ID_CARRERA) REFERENCES CAT_CARRERAS (ID_CARRERA),
   CONSTRAINT CK_ALUMNO_SEMESTRE   CHECK (SEMESTRE BETWEEN 1 AND 12),
   CONSTRAINT CK_ALUMNO_PROMEDIO   CHECK (PROMEDIO BETWEEN 0 AND 10),
   CONSTRAINT CK_ALUMNO_CORREO     CHECK (REGEXP_LIKE(CORREO, '^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')),
   CONSTRAINT CK_ALUMNO_ESTATUS    CHECK (ESTATUS IN ('A', 'I'))
);

-- Correo unico sin importar mayusculas/minusculas
CREATE UNIQUE INDEX UQ_ALUMNO_CORREO ON ALUMNO (LOWER(CORREO));


-- -----------------------------------------------------------------------------
--  DOMICILIO (1:1 con ALUMNO)
--  Solo Estado es obligatorio en el formulario. Los demas campos son opcionales
--  y se conservan para compatibilidad e historial.
--  Si se borra fisicamente un alumno, su domicilio se borra con el.
-- -----------------------------------------------------------------------------
CREATE TABLE DOMICILIO (
   ID_DOMICILIO   NUMBER(10)    GENERATED ALWAYS AS IDENTITY,
   NO_CONTROL     VARCHAR2(10)  NOT NULL,
   ID_ESTADO      NUMBER(2)     NOT NULL,
   MUNICIPIO      VARCHAR2(60),
   CIUDAD         VARCHAR2(60),
   COLONIA        VARCHAR2(60),
   CALLE          VARCHAR2(80),
   NUM_EXTERIOR   VARCHAR2(10),
   NUM_INTERIOR   VARCHAR2(10),
   CODIGO_POSTAL  CHAR(5),
   CONSTRAINT PK_DOMICILIO        PRIMARY KEY (ID_DOMICILIO),
   CONSTRAINT UQ_DOMICILIO_ALUMNO UNIQUE (NO_CONTROL),
   CONSTRAINT FK_DOMICILIO_ALUMNO FOREIGN KEY (NO_CONTROL) REFERENCES ALUMNO (NO_CONTROL) ON DELETE CASCADE,
   CONSTRAINT FK_DOMICILIO_ESTADO FOREIGN KEY (ID_ESTADO) REFERENCES CAT_ESTADOS (ID_ESTADO),
   CONSTRAINT CK_DOMICILIO_CP     CHECK (REGEXP_LIKE(CODIGO_POSTAL, '^[0-9]{5}$'))
);


-- -----------------------------------------------------------------------------
--  ALUMNO_MATERIA (N:M entre ALUMNO y CAT_MATERIAS)
--  El maximo de 7 materias por alumno lo sigue validando la aplicacion.
-- -----------------------------------------------------------------------------
CREATE TABLE ALUMNO_MATERIA (
   NO_CONTROL  VARCHAR2(10)  NOT NULL,
   ID_MATERIA  NUMBER(4)     NOT NULL,
   CONSTRAINT PK_ALUMNO_MATERIA PRIMARY KEY (NO_CONTROL, ID_MATERIA),
   CONSTRAINT FK_AM_ALUMNO      FOREIGN KEY (NO_CONTROL) REFERENCES ALUMNO (NO_CONTROL) ON DELETE CASCADE,
   CONSTRAINT FK_AM_MATERIA     FOREIGN KEY (ID_MATERIA) REFERENCES CAT_MATERIAS (ID_MATERIA)
);



-- #############################################################################
--  3. CATALOGOS (DML)
-- #############################################################################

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



-- #############################################################################
--  4. DATOS DE PRUEBA: 5 ALUMNOS CON DOMICILIO Y MATERIAS (DML)
-- #############################################################################

-- -----------------------------------------------------------------------------
--  ALUMNOS
-- -----------------------------------------------------------------------------
INSERT INTO ALUMNO (NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                    CORREO, ID_CARRERA, SEMESTRE, PROMEDIO)
VALUES ('22130001', 'Ana Sofia', 'Lopez', 'Martinez',
        'M',
        DATE '2004-03-15', 'ana.lopez@example.com',
        (SELECT ID_CARRERA FROM CAT_CARRERAS WHERE NOMBRE = 'Ing. Sistemas Computacionales'),
        5, 9.10);

INSERT INTO ALUMNO (NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                    CORREO, ID_CARRERA, SEMESTRE, PROMEDIO)
VALUES ('22130002', 'Carlos Eduardo', 'Hernandez', 'Ruiz',
        'H',
        DATE '2003-11-02', 'carlos.hernandez@example.com',
        (SELECT ID_CARRERA FROM CAT_CARRERAS WHERE NOMBRE = 'Ing. Industrial'),
        6, 8.45);

INSERT INTO ALUMNO (NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                    CORREO, ID_CARRERA, SEMESTRE, PROMEDIO)
VALUES ('23130003', 'Maria Fernanda', 'Garcia', 'Torres',
        'M',
        DATE '2005-07-21', 'maria.garcia@example.com',
        (SELECT ID_CARRERA FROM CAT_CARRERAS WHERE NOMBRE = 'Ing. Quimica'),
        3, 8.90);

INSERT INTO ALUMNO (NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                    CORREO, ID_CARRERA, SEMESTRE, PROMEDIO)
VALUES ('23130004', 'Jose Luis', 'Ramirez', 'Castillo',
        'H',
        DATE '2005-01-09', 'jose.ramirez@example.com',
        (SELECT ID_CARRERA FROM CAT_CARRERAS WHERE NOMBRE = 'Ing. Sistemas Computacionales'),
        3, 7.80);

INSERT INTO ALUMNO (NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                    CORREO, ID_CARRERA, SEMESTRE, PROMEDIO)
VALUES ('24130005', 'Valeria', 'Sanchez', 'Morales',
        'M',
        DATE '2006-09-30', 'valeria.sanchez@example.com',
        (SELECT ID_CARRERA FROM CAT_CARRERAS WHERE NOMBRE = 'Ing. Gestion Empresarial'),
        1, 9.50);


-- -----------------------------------------------------------------------------
--  DOMICILIOS (uno por alumno)
-- -----------------------------------------------------------------------------
INSERT INTO DOMICILIO (NO_CONTROL, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, CALLE,
                       NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL)
VALUES ('22130001',
        (SELECT ID_ESTADO FROM CAT_ESTADOS WHERE NOMBRE = 'Coahuila'),
        'Torreon', 'Torreon', 'Centro', 'Av. Morelos', '1250', NULL, '27000');

INSERT INTO DOMICILIO (NO_CONTROL, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, CALLE,
                       NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL)
VALUES ('22130002',
        (SELECT ID_ESTADO FROM CAT_ESTADOS WHERE NOMBRE = 'Durango'),
        'Gomez Palacio', 'Gomez Palacio', 'Centro', 'Calle Independencia', '340', 'B', '35000');

INSERT INTO DOMICILIO (NO_CONTROL, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, CALLE,
                       NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL)
VALUES ('23130003',
        (SELECT ID_ESTADO FROM CAT_ESTADOS WHERE NOMBRE = 'Nuevo Leon'),
        'Monterrey', 'Monterrey', 'Centro', 'Calle Zaragoza', '815', NULL, '64000');

INSERT INTO DOMICILIO (NO_CONTROL, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, CALLE,
                       NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL)
VALUES ('23130004',
        (SELECT ID_ESTADO FROM CAT_ESTADOS WHERE NOMBRE = 'Jalisco'),
        'Guadalajara', 'Guadalajara', 'Centro', 'Av. Juarez', '77', '3', '44100');

INSERT INTO DOMICILIO (NO_CONTROL, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, CALLE,
                       NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL)
VALUES ('24130005',
        (SELECT ID_ESTADO FROM CAT_ESTADOS WHERE NOMBRE = 'Ciudad de Mexico'),
        'Coyoacan', 'Ciudad de Mexico', 'Del Carmen', 'Calle Allende', '24', NULL, '04100');


-- -----------------------------------------------------------------------------
--  MATERIAS DE CADA ALUMNO (entre 1 y 7, como en la aplicacion)
-- -----------------------------------------------------------------------------
-- Ana Sofia (5 materias)
INSERT INTO ALUMNO_MATERIA (NO_CONTROL, ID_MATERIA)
SELECT A.NO_CONTROL, M.ID_MATERIA
  FROM ALUMNO A, CAT_MATERIAS M
 WHERE A.NO_CONTROL = '22130001'
   AND M.NOMBRE IN ('Matematicas discretas', 'Fundamentos de programacion',
                    'Calculo integral', 'Ingles I', 'Taller de investigacion');

-- Carlos Eduardo (4 materias)
INSERT INTO ALUMNO_MATERIA (NO_CONTROL, ID_MATERIA)
SELECT A.NO_CONTROL, M.ID_MATERIA
  FROM ALUMNO A, CAT_MATERIAS M
 WHERE A.NO_CONTROL = '22130002'
   AND M.NOMBRE IN ('Investigacion de operaciones', 'Fisica general',
                    'Taller de etica', 'Calculo diferencial');

-- Maria Fernanda (6 materias)
INSERT INTO ALUMNO_MATERIA (NO_CONTROL, ID_MATERIA)
SELECT A.NO_CONTROL, M.ID_MATERIA
  FROM ALUMNO A, CAT_MATERIAS M
 WHERE A.NO_CONTROL = '23130003'
   AND M.NOMBRE IN ('Quimica', 'Calculo diferencial', 'Fisica general',
                    'Ciencias naturales', 'Taller de etica', 'Ingles I');

-- Jose Luis (3 materias)
INSERT INTO ALUMNO_MATERIA (NO_CONTROL, ID_MATERIA)
SELECT A.NO_CONTROL, M.ID_MATERIA
  FROM ALUMNO A, CAT_MATERIAS M
 WHERE A.NO_CONTROL = '23130004'
   AND M.NOMBRE IN ('Fundamentos de programacion', 'Matematicas discretas', 'Robotica');

-- Valeria (7 materias, el maximo)
INSERT INTO ALUMNO_MATERIA (NO_CONTROL, ID_MATERIA)
SELECT A.NO_CONTROL, M.ID_MATERIA
  FROM ALUMNO A, CAT_MATERIAS M
 WHERE A.NO_CONTROL = '24130005'
   AND M.NOMBRE IN ('Taller de etica', 'Ingles I', 'Calculo diferencial',
                    'Taller de investigacion', 'Investigacion de operaciones',
                    'Fundamentos de programacion', 'Ciencias naturales');

COMMIT;



-- #############################################################################
--  5. CONSULTAS CON JOIN
-- #############################################################################

SET LINESIZE 250
SET PAGESIZE 100

-- 1. Alumnos con su carrera y sexo (INNER JOIN)
SELECT A.NO_CONTROL,
       A.NOMBRE || ' ' || A.AP_PATERNO || ' ' || A.AP_MATERNO AS ALUMNO,
       C.NOMBRE      AS CARRERA,
       S.DESCRIPCION AS SEXO,
       A.SEMESTRE,
       A.PROMEDIO
  FROM ALUMNO A
  JOIN CAT_CARRERAS C ON C.ID_CARRERA = A.ID_CARRERA
  JOIN CAT_SEXOS    S ON S.ID_SEXO    = A.ID_SEXO
 WHERE A.ESTATUS = 'A'
 ORDER BY C.NOMBRE, A.AP_PATERNO;


-- 2. Total de alumnos por carrera y sexo (JOIN + GROUP BY)
SELECT C.NOMBRE      AS CARRERA,
       S.DESCRIPCION AS SEXO,
       COUNT(*)      AS TOTAL_ALUMNOS
  FROM ALUMNO A
  JOIN CAT_CARRERAS C ON C.ID_CARRERA = A.ID_CARRERA
  JOIN CAT_SEXOS    S ON S.ID_SEXO    = A.ID_SEXO
 WHERE A.ESTATUS = 'A'
 GROUP BY C.NOMBRE, S.DESCRIPCION
 ORDER BY C.NOMBRE, S.DESCRIPCION;


-- 3. Mujeres inscritas en Ing. Sistemas Computacionales (filtro por carrera y sexo)
SELECT A.NO_CONTROL,
       A.NOMBRE || ' ' || A.AP_PATERNO || ' ' || A.AP_MATERNO AS ALUMNO,
       A.CORREO
  FROM ALUMNO A
  JOIN CAT_CARRERAS C ON C.ID_CARRERA = A.ID_CARRERA
  JOIN CAT_SEXOS    S ON S.ID_SEXO    = A.ID_SEXO
 WHERE C.NOMBRE = 'Ing. Sistemas Computacionales'
   AND S.ID_SEXO = 'M'
   AND A.ESTATUS = 'A';


-- 4. Alumnos con su estado (ALUMNO + DOMICILIO + CAT_ESTADOS)
SELECT A.NO_CONTROL,
       A.NOMBRE || ' ' || A.AP_PATERNO || ' ' || A.AP_MATERNO AS ALUMNO,
       E.NOMBRE AS ESTADO
  FROM ALUMNO A
  JOIN DOMICILIO   D ON D.NO_CONTROL = A.NO_CONTROL
  JOIN CAT_ESTADOS E ON E.ID_ESTADO = D.ID_ESTADO
 ORDER BY E.NOMBRE;


-- 5. Materias de cada alumno en una sola fila (ALUMNO + ALUMNO_MATERIA + CAT_MATERIAS)
SELECT A.NO_CONTROL,
       A.NOMBRE || ' ' || A.AP_PATERNO AS ALUMNO,
       COUNT(*) AS NUM_MATERIAS,
       LISTAGG(M.NOMBRE, ', ') WITHIN GROUP (ORDER BY M.NOMBRE) AS MATERIAS
  FROM ALUMNO A
  JOIN ALUMNO_MATERIA AM ON AM.NO_CONTROL = A.NO_CONTROL
  JOIN CAT_MATERIAS   M  ON M.ID_MATERIA = AM.ID_MATERIA
 GROUP BY A.NO_CONTROL, A.NOMBRE, A.AP_PATERNO
 ORDER BY A.NO_CONTROL;


-- 6. Alumnos inscritos por materia, incluyendo materias sin alumnos (LEFT JOIN)
SELECT M.NOMBRE            AS MATERIA,
       COUNT(AM.NO_CONTROL) AS ALUMNOS_INSCRITOS
  FROM CAT_MATERIAS M
  LEFT JOIN ALUMNO_MATERIA AM ON AM.ID_MATERIA = M.ID_MATERIA
 GROUP BY M.NOMBRE
 ORDER BY ALUMNOS_INSCRITOS DESC, M.NOMBRE;


-- 7. Carreras activas con numero de alumnos y promedio general (LEFT JOIN)
--    Las carreras sin alumnos aparecen con 0.
SELECT C.NOMBRE                   AS CARRERA,
       COUNT(A.NO_CONTROL)         AS TOTAL_ALUMNOS,
       NVL(ROUND(AVG(A.PROMEDIO), 2), 0) AS PROMEDIO_GENERAL
  FROM CAT_CARRERAS C
  LEFT JOIN ALUMNO A ON A.ID_CARRERA = C.ID_CARRERA
                    AND A.ESTATUS = 'A'
 WHERE C.ESTATUS = 'A'
 GROUP BY C.NOMBRE
 ORDER BY TOTAL_ALUMNOS DESC, C.NOMBRE;


-- 8. Vista completa: alumno, sexo, carrera, estado y numero de materias
SELECT A.NO_CONTROL,
       A.NOMBRE || ' ' || A.AP_PATERNO || ' ' || A.AP_MATERNO AS ALUMNO,
       S.DESCRIPCION AS SEXO,
       C.NOMBRE      AS CARRERA,
       E.NOMBRE      AS ESTADO,
       (SELECT COUNT(*) FROM ALUMNO_MATERIA AM WHERE AM.NO_CONTROL = A.NO_CONTROL) AS NUM_MATERIAS
  FROM ALUMNO A
  JOIN CAT_SEXOS         S ON S.ID_SEXO    = A.ID_SEXO
  JOIN CAT_CARRERAS      C ON C.ID_CARRERA = A.ID_CARRERA
  LEFT JOIN DOMICILIO   D ON D.NO_CONTROL = A.NO_CONTROL
  LEFT JOIN CAT_ESTADOS E ON E.ID_ESTADO = D.ID_ESTADO
 ORDER BY A.NO_CONTROL;
