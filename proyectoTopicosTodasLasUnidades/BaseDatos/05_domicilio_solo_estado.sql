-- Ejecutar conectado como el propietario de las tablas del proyecto.
-- Permite altas con solo estado, sin alterar los datos existentes.
-- Repetible: solo modifica columnas que todavía son NOT NULL.
BEGIN
    FOR c IN (SELECT column_name FROM user_tab_columns
              WHERE table_name = 'DOMICILIO' AND nullable = 'N'
              AND column_name IN ('MUNICIPIO','CIUDAD','COLONIA','CALLE','NUM_EXTERIOR','CODIGO_POSTAL')) LOOP
        EXECUTE IMMEDIATE 'ALTER TABLE DOMICILIO MODIFY (' || c.column_name || ' NULL)';
    END LOOP;
END;
/
-- El estado y las claves siguen siendo obligatorios.
-- CK_DOMICILIO_CP sigue verificando los cinco dígitos cuando se proporciona un CP.
SELECT column_name, nullable FROM user_tab_columns WHERE table_name = 'DOMICILIO' ORDER BY column_id;
