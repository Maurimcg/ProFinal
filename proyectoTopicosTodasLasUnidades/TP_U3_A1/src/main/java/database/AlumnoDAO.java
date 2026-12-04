package database;

import exception.AppException;
import exception.MensajesError;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Alumno;
import model.AlumnoResumen;
import model.Domicilio;
import model.ItemCatalogo;

// Acceso a Oracle: consultas y operaciones de alumnos con sentencias preparadas.
public class AlumnoDAO
{

    // CONSULTA: alumnos activos para la tabla de VentanaConsulta

    public List<AlumnoResumen> consultarAlumnos() throws AppException
    {
        List<AlumnoResumen> lista = new ArrayList<>();

        String sql = "SELECT A.NO_CONTROL, A.NOMBRE, A.AP_PATERNO, A.AP_MATERNO, "
                + "C.NOMBRE AS CARRERA, A.SEMESTRE, A.PROMEDIO, A.CORREO, "
                + "S.DESCRIPCION AS SEXO, E.NOMBRE AS ESTADO "
                + "FROM ALUMNO A "
                + "JOIN CAT_CARRERAS C ON C.ID_CARRERA = A.ID_CARRERA "
                + "JOIN CAT_SEXOS S ON S.ID_SEXO = A.ID_SEXO "
                + "LEFT JOIN DOMICILIO D ON D.ID_ALUMNO = A.ID_ALUMNO "
                + "LEFT JOIN CAT_ESTADOS E ON E.ID_ESTADO = D.ID_ESTADO "
                + "WHERE A.ESTATUS = 'A' "
                + "ORDER BY A.NO_CONTROL";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.replace("ID_ALUMNO", EsquemaOracle.claveAlumno(con)));
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                String estado = rs.getString("ESTADO");
                lista.add(new AlumnoResumen(
                        rs.getString("NO_CONTROL"),
                        rs.getString("NOMBRE"),
                        rs.getString("AP_PATERNO"),
                        rs.getString("AP_MATERNO"),
                        rs.getString("CARRERA"),
                        rs.getInt("SEMESTRE"),
                        rs.getDouble("PROMEDIO"),
                        rs.getString("CORREO"),
                        rs.getString("SEXO"),
                        estado == null ? "" : estado));
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return lista;
    }

    // CONSULTA: un alumno activo completo (con domicilio y materias)
    //           Regresa null si no existe.

    public Alumno consultarPorNoControl(String noControl) throws AppException
    {
        String sql = "SELECT A.NO_CONTROL, A.NOMBRE, A.AP_PATERNO, A.AP_MATERNO, "
                + "CASE CAST(A.ID_SEXO AS VARCHAR2(20)) WHEN 'H' THEN 72 WHEN 'M' THEN 77 ELSE TO_NUMBER(CAST(A.ID_SEXO AS VARCHAR2(20))) END AS ID_SEXO, S.DESCRIPCION AS SEXO, A.FECHA_NACIMIENTO, A.CORREO, "
                + "A.ID_CARRERA, C.NOMBRE AS CARRERA, A.SEMESTRE, A.PROMEDIO, "
                + "D.ID_ESTADO, E.NOMBRE AS ESTADO, D.MUNICIPIO, D.CIUDAD, D.COLONIA, "
                + "D.CALLE, D.NUM_EXTERIOR, D.NUM_INTERIOR, D.CODIGO_POSTAL "
                + "FROM ALUMNO A "
                + "JOIN CAT_SEXOS S ON S.ID_SEXO = A.ID_SEXO "
                + "JOIN CAT_CARRERAS C ON C.ID_CARRERA = A.ID_CARRERA "
                + "LEFT JOIN DOMICILIO D ON D.ID_ALUMNO = A.ID_ALUMNO "
                + "LEFT JOIN CAT_ESTADOS E ON E.ID_ESTADO = D.ID_ESTADO "
                + "WHERE A.NO_CONTROL = ? AND A.ESTATUS = 'A'";

        Alumno alumno = null;
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.replace("ID_ALUMNO", EsquemaOracle.claveAlumno(con))))
        {
            ps.setString(1, noControl);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    Domicilio domicilio = null;
                    int idEstado = rs.getInt("ID_ESTADO");
                    if (!rs.wasNull())
                    {
                        domicilio = new Domicilio(
                                new ItemCatalogo(idEstado, rs.getString("ESTADO")),
                                rs.getString("MUNICIPIO"),
                                rs.getString("CIUDAD"),
                                rs.getString("COLONIA"),
                                rs.getString("CALLE"),
                                rs.getString("NUM_EXTERIOR"),
                                rs.getString("NUM_INTERIOR"),
                                rs.getString("CODIGO_POSTAL"));
                    }
                    alumno = new Alumno(
                            rs.getString("NOMBRE"),
                            rs.getString("AP_PATERNO"),
                            rs.getString("AP_MATERNO"),
                            new ItemCatalogo(rs.getInt("ID_SEXO"), rs.getString("SEXO")),
                            rs.getDate("FECHA_NACIMIENTO"),
                            rs.getString("NO_CONTROL"),
                            rs.getString("CORREO"),
                            new ItemCatalogo(rs.getInt("ID_CARRERA"), rs.getString("CARRERA")),
                            rs.getInt("SEMESTRE"),
                            rs.getDouble("PROMEDIO"),
                            null,
                            domicilio);
                }
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }

        if (alumno != null)
        {
            alumno.setMaterias(consultarMaterias(noControl));
        }
        return alumno;
    }

    // CONSULTA: materias de un alumno

    public List<ItemCatalogo> consultarMaterias(String noControl) throws AppException
    {
        List<ItemCatalogo> materias = new ArrayList<>();

        String sql = "SELECT M.ID_MATERIA, M.NOMBRE "
                + "FROM ALUMNO_MATERIA AM "
                + "JOIN ALUMNO A ON A.ID_ALUMNO = AM.ID_ALUMNO "
                + "JOIN CAT_MATERIAS M ON M.ID_MATERIA = AM.ID_MATERIA "
                + "WHERE A.NO_CONTROL = ? "
                + "ORDER BY M.ID_MATERIA";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.replace("ID_ALUMNO", EsquemaOracle.claveAlumno(con))))
        {
            ps.setString(1, noControl);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    materias.add(new ItemCatalogo(rs.getInt("ID_MATERIA"),
                            rs.getString("NOMBRE")));
                }
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return materias;
    }

    // ALTA: ALUMNO + DOMICILIO + ALUMNO_MATERIA en una sola transacción.
    // Regresa el ID generado en el esquema anterior, o 1 si se insertó por NO_CONTROL.

    public int agregarAlumno(Alumno alumno) throws AppException
    {
        String sqlAlumno = "INSERT INTO ALUMNO "
                + "(NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO, "
                + "CORREO, ID_CARRERA, SEMESTRE, PROMEDIO) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion())
        {
            String clave = EsquemaOracle.claveAlumno(con);
            EsquemaOracle.prepararDomicilio(con);
            // Se desactiva autocommit para que todo se guarde o nada.
            con.setAutoCommit(false);

            try (PreparedStatement psAlumno = "ID_ALUMNO".equals(clave)
                    ? con.prepareStatement(sqlAlumno, new String[]{"ID_ALUMNO"})
                    : con.prepareStatement(sqlAlumno))
            {
                // NO_CONTROL, NOMBRE, AP_PATERNO, AP_MATERNO, ID_SEXO, FECHA_NACIMIENTO,
                //     1         2         3          4         5           6
                // CORREO, ID_CARRERA, SEMESTRE, PROMEDIO
                //    7        8          9         10
                psAlumno.setString(1, alumno.getNoControl());
                psAlumno.setString(2, alumno.getNombre());
                psAlumno.setString(3, alumno.getApPaterno());
                psAlumno.setString(4, alumno.getApMaterno());
                EsquemaOracle.asignarSexo(psAlumno, 5, alumno.getSexo().getId(), clave);
                psAlumno.setDate(6, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
                psAlumno.setString(7, alumno.getCorreo());
                psAlumno.setInt(8, alumno.getCarrera().getId());
                psAlumno.setInt(9, alumno.getSemestre());
                psAlumno.setDouble(10, alumno.getPromedio());
                psAlumno.executeUpdate();

                // El esquema nuevo identifica al alumno por su número de control.
                Object idAlumno = alumno.getNoControl();
                int resultado = 1;
                if ("ID_ALUMNO".equals(clave))
                {
                    try (ResultSet rs = psAlumno.getGeneratedKeys())
                    {
                        if (!rs.next()) throw new SQLException("No se obtuvo el ID del alumno.");
                        resultado = rs.getInt(1);
                        idAlumno = resultado;
                    }
                }
                if (alumno.getDomicilio() != null)
                {
                    insertarDomicilio(con, clave, idAlumno, alumno.getDomicilio());
                }
                insertarMaterias(con, clave, idAlumno, alumno.getMaterias());

                con.commit();
                return resultado;

            } catch (SQLException e)
            {
                con.rollback();
                throw e;
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }

    // EDICIÓN: actualiza alumno, domicilio y materias en una sola transacción.
    //          Regresa false si no existe un alumno activo con ese No. control.

    public boolean actualizarAlumno(Alumno alumno) throws AppException
    {
        String sqlId = "SELECT ID_ALUMNO FROM ALUMNO WHERE NO_CONTROL = ? AND ESTATUS = 'A'";
        String sqlAlumno = "UPDATE ALUMNO SET NOMBRE = ?, AP_PATERNO = ?, AP_MATERNO = ?, "
                + "ID_SEXO = ?, FECHA_NACIMIENTO = ?, CORREO = ?, ID_CARRERA = ?, "
                + "SEMESTRE = ?, PROMEDIO = ? "
                + "WHERE ID_ALUMNO = ?";
        // No sobrescribe los datos históricos que ya no aparecen en Edición.
        String sqlDomicilio = "UPDATE DOMICILIO SET ID_ESTADO = ? WHERE ID_ALUMNO = ?";
        String sqlBorrarMaterias = "DELETE FROM ALUMNO_MATERIA WHERE ID_ALUMNO = ?";

        try (Connection con = Conexion.obtenerConexion())
        {
            String clave = EsquemaOracle.claveAlumno(con);
            EsquemaOracle.prepararDomicilio(con);
            con.setAutoCommit(false);

            try (PreparedStatement psId = con.prepareStatement(sqlId.replace("ID_ALUMNO", clave));
                 PreparedStatement psAlumno = con.prepareStatement(sqlAlumno.replace("ID_ALUMNO", clave));
                 PreparedStatement psDomicilio = con.prepareStatement(sqlDomicilio.replace("ID_ALUMNO", clave));
                 PreparedStatement psBorrar = con.prepareStatement(sqlBorrarMaterias.replace("ID_ALUMNO", clave)))
            {
                // 1) ID del alumno
                Object idAlumno;
                psId.setString(1, alumno.getNoControl());
                try (ResultSet rs = psId.executeQuery())
                {
                    if (!rs.next())
                    {
                        con.rollback();
                        return false;
                    }
                    idAlumno = "ID_ALUMNO".equals(clave) ? rs.getInt(1) : rs.getString(1);
                }

                // 2) ALUMNO
                psAlumno.setString(1, alumno.getNombre());
                psAlumno.setString(2, alumno.getApPaterno());
                psAlumno.setString(3, alumno.getApMaterno());
                EsquemaOracle.asignarSexo(psAlumno, 4, alumno.getSexo().getId(), clave);
                psAlumno.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
                psAlumno.setString(6, alumno.getCorreo());
                psAlumno.setInt(7, alumno.getCarrera().getId());
                psAlumno.setInt(8, alumno.getSemestre());
                psAlumno.setDouble(9, alumno.getPromedio());
                psAlumno.setObject(10, idAlumno);
                psAlumno.executeUpdate();

                // 3) DOMICILIO: se actualiza; si el alumno no tenía, se inserta
                Domicilio domicilio = alumno.getDomicilio();
                if (domicilio != null)
                {
                    psDomicilio.setInt(1, domicilio.getEstado().getId());
                    psDomicilio.setObject(2, idAlumno);
                    if (psDomicilio.executeUpdate() == 0)
                    {
                        insertarDomicilio(con, clave, idAlumno, domicilio);
                    }
                }

                // 4) MATERIAS: se borran las anteriores y se insertan las nuevas
                psBorrar.setObject(1, idAlumno);
                psBorrar.executeUpdate();
                insertarMaterias(con, clave, idAlumno, alumno.getMaterias());

                con.commit();
                return true;

            } catch (SQLException e)
            {
                con.rollback();
                throw e;
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }

    // BAJA LÓGICA: el alumno pasa a ESTATUS = 'I' (no se borra su historial).
    //              Regresa false si no existe un alumno activo con ese No. control.

    public boolean eliminarAlumno(String noControl) throws AppException
    {
        String sql = "UPDATE ALUMNO SET ESTATUS = 'I' WHERE NO_CONTROL = ? AND ESTATUS = 'A'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, noControl);
            return ps.executeUpdate() > 0;
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }

    // Auxiliares (usan la conexión de la transacción que las llama)

    private void insertarDomicilio(Connection con, String clave, Object idAlumno, Domicilio domicilio) throws SQLException
    {
        String sql = "INSERT INTO DOMICILIO (ID_ALUMNO, ID_ESTADO, MUNICIPIO, CIUDAD, COLONIA, "
                + "CALLE, NUM_EXTERIOR, NUM_INTERIOR, CODIGO_POSTAL) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql.replace("ID_ALUMNO", clave)))
        {
            ps.setObject(1, idAlumno);
            ps.setInt(2, domicilio.getEstado().getId());
            ps.setString(3, domicilio.getMunicipio());
            ps.setString(4, domicilio.getCiudad());
            ps.setString(5, domicilio.getColonia());
            ps.setString(6, domicilio.getCalle());
            ps.setString(7, domicilio.getNumExterior());
            ps.setString(8, domicilio.getNumInterior());
            ps.setString(9, domicilio.getCodigoPostal());
            ps.executeUpdate();
        }
    }

    private void insertarMaterias(Connection con, String clave, Object idAlumno, List<ItemCatalogo> materias) throws SQLException
    {
        String sql = "INSERT INTO ALUMNO_MATERIA (ID_ALUMNO, ID_MATERIA) VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql.replace("ID_ALUMNO", clave)))
        {
            for (ItemCatalogo materia : materias)
            {
                ps.setObject(1, idAlumno);
                ps.setInt(2, materia.getId());
                ps.executeUpdate();
            }
        }
    }
}
