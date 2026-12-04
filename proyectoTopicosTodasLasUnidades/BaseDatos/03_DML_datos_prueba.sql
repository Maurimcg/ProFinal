-- 03_DML_datos_prueba.sql
-- Instalacion nueva; ejecutar en orden 00, 01, 02, 03 y 04.
-- Conectar como TP_U3_AD / 123.
-- No combinar estos pasos con el script completo.

WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK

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
