BEGIN
    FOR c IN (SELECT column_name FROM user_tab_columns
              WHERE table_name = 'DOMICILIO' AND nullable = 'N'
              AND column_name IN ('MUNICIPIO','CIUDAD','COLONIA','CALLE','NUM_EXTERIOR','CODIGO_POSTAL')) LOOP
        EXECUTE IMMEDIATE 'ALTER TABLE DOMICILIO MODIFY (' || c.column_name || ' NULL)';
    END LOOP;
END;
/
SELECT column_name, nullable FROM user_tab_columns WHERE table_name = 'DOMICILIO' ORDER BY column_id;
