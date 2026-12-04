package exception;

import java.sql.SQLException;

/**
 * Traduce los errores de Oracle (ORA-xxxxx) a mensajes para el usuario.
 * Los nombres de las restricciones son los de BaseDatos/01_DDL_esquema.sql.
 */
// Traduce los errores SQL a mensajes comprensibles para el usuario.
public class MensajesError
{

    public static String traducir(Exception e)
    {
        if (e instanceof SQLException)
        {
            SQLException sqlEx = (SQLException) e;
            String detalle = sqlEx.getMessage() == null ? "" : sqlEx.getMessage();

            if (detalle.startsWith("No se pudo hacer opcional el domicilio:")) return detalle;

            switch (sqlEx.getErrorCode())
            {
                case 1017:  // ORA-01017
                    return "El usuario o la contraseña de la base de datos son incorrectos.";

                case 28000: // ORA-28000
                    return "La cuenta de usuario se encuentra bloqueada. "
                            + "Comuníquese con el administrador del sistema.";

                case 12541: // ORA-12541: no hay listener (servidor apagado)
                case 17002: // ORA-17002: error de red
                    return "No se pudo conectar con la base de datos. "
                            + "Verifique que el servidor de Oracle esté encendido.";

                case 12505: // ORA-12505
                case 12514: // ORA-12514
                    return "La base de datos indicada en la conexión no está disponible.";

                case 1:     // ORA-00001: llave única duplicada
                    if (detalle.contains("UQ_ALUMNO_NO_CONTROL") || detalle.contains(".PK_ALUMNO)") || detalle.contains("\"PK_ALUMNO\""))
                    {
                        return "El número de control ya se encuentra registrado.";
                    }
                    if (detalle.contains("UQ_ALUMNO_CORREO"))
                    {
                        return "El correo electrónico ya se encuentra registrado.";
                    }
                    if (detalle.contains("PK_ALUMNO_MATERIA"))
                    {
                        return "Una materia está repetida en la selección.";
                    }
                    return "Ya existe un registro con los datos ingresados.";

                case 2290:  // ORA-02290: no cumple un CHECK
                    if (detalle.contains("CK_ALUMNO_SEMESTRE"))
                    {
                        return "El semestre debe estar entre 1 y 12.";
                    }
                    if (detalle.contains("CK_ALUMNO_PROMEDIO"))
                    {
                        return "El promedio debe estar entre 0 y 10.";
                    }
                    if (detalle.contains("CK_ALUMNO_CORREO"))
                    {
                        return "El correo electrónico no tiene un formato válido.";
                    }
                    if (detalle.contains("CK_DOMICILIO_CP"))
                    {
                        return "El código postal debe tener 5 dígitos.";
                    }
                    return "Uno de los datos ingresados no cumple con los valores permitidos.";

                case 2291:  // ORA-02291: no existe el registro padre
                    return "Uno de los datos seleccionados ya no existe en el catálogo.";

                case 1400:  // ORA-01400: insertar NULL en una columna obligatoria
                case 1407:  // ORA-01407: actualizar una columna obligatoria a NULL
                    return datoObligatorio(detalle);

                case 12899: // ORA-12899: valor demasiado grande
                    return "Uno de los datos excede el tamaño permitido.";
            }
        }
        return "Ocurrió un error inesperado. Intente de nuevo.";
    }
    // Oracle incluye el nombre de la columna entre comillas en ORA-01400/01407.
    private static String datoObligatorio(String detalle)
    {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"([^\"]+)\"").matcher(detalle);
        String columna = "";
        while (m.find()) columna = m.group(1).toUpperCase(java.util.Locale.ROOT);
        if (columna.isEmpty())
        {
            // Si el controlador no proporciona la columna, se conserva el detalle real.
            return "Oracle rechazó un dato obligatorio: " + detalle;
        }
        String campo = switch (columna)
        {
            case "NO_CONTROL" -> "Número de control";
            case "NOMBRE" -> "Nombre";
            case "AP_PATERNO" -> "Apellido paterno";
            case "AP_MATERNO" -> "Apellido materno";
            case "ID_SEXO" -> "Sexo";
            case "FECHA_NACIMIENTO" -> "Fecha de nacimiento";
            case "CORREO" -> "Correo electrónico";
            case "ID_CARRERA" -> "Carrera";
            case "SEMESTRE" -> "Semestre";
            case "PROMEDIO" -> "Promedio";
            case "ID_ESTADO" -> "Estado";
            case "MUNICIPIO" -> "Municipio / Alcaldía";
            case "CIUDAD" -> "Ciudad";
            case "COLONIA" -> "Colonia";
            case "CALLE" -> "Calle";
            case "NUM_EXTERIOR" -> "Número exterior";
            case "NUM_INTERIOR" -> "Número interior";
            case "CODIGO_POSTAL" -> "Código postal";
            case "ID_MATERIA" -> "Materia";
            default -> columna;
        };
        return "Falta un dato obligatorio: " + campo + " (" + columna + ").";
    }
}
