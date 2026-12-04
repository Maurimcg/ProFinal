package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Distingue el esquema original del esquema del script completo del docente.
final class EsquemaOracle
{
    private EsquemaOracle() { }

    static String claveAlumno(Connection con) throws SQLException
    {
        String sql = "SELECT COUNT(*) FROM USER_TAB_COLUMNS "
                + "WHERE TABLE_NAME = 'ALUMNO' AND COLUMN_NAME = 'ID_ALUMNO'";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            rs.next();
            return rs.getInt(1) > 0 ? "ID_ALUMNO" : "NO_CONTROL";
        }
    }

    // En el nuevo script H y M son claves CHAR. Se usan sus códigos en ItemCatalogo
    // para conservar el modelo de catálogos numéricos del proyecto.
    static void asignarSexo(PreparedStatement ps, int posicion, int id, String clave) throws SQLException
    {
        if ("NO_CONTROL".equals(clave)) ps.setString(posicion, String.valueOf((char) id));
        else ps.setInt(posicion, id);
    }

    // Se ejecuta antes de iniciar la transacción de alta/edición. Oracle confirma
    // automáticamente los DDL; no se deben ejecutar dentro de la transacción del alumno.
    static synchronized void prepararDomicilio(Connection con) throws SQLException
    {
        String sql = "SELECT COLUMN_NAME FROM USER_TAB_COLUMNS WHERE TABLE_NAME = 'DOMICILIO' "
                + "AND NULLABLE = 'N' AND COLUMN_NAME IN "
                + "('MUNICIPIO','CIUDAD','COLONIA','CALLE','NUM_EXTERIOR','CODIGO_POSTAL')";
        List<String> cambios = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next()) cambios.add(rs.getString(1) + " NULL");
        }
        if (!cambios.isEmpty())
        {
            // Solo modifica la obligatoriedad; no elimina columnas ni registros.
            try (java.sql.Statement st = con.createStatement())
            {
                st.executeUpdate("ALTER TABLE DOMICILIO MODIFY (" + String.join(", ", cambios) + ")");
            }
            catch (SQLException e)
            {
                throw new SQLException("No se pudo hacer opcional el domicilio: " + String.join(", ", cambios)
                        + ". Ejecute BaseDatos/05_domicilio_solo_estado.sql como TP_U3_AD. " + e.getMessage(), e);
            }
        }
    }
}
