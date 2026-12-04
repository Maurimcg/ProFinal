-- 01_DDL_esquema.sql
-- Instalacion nueva; ejecutar en orden 00, 01, 02, 03 y 04.
-- Conectar como TP_U3_AD / 123.
-- No combinar estos pasos con el script completo.

WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK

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
