package controller;

import database.AlumnoDAO;
import exception.AppException;
import java.util.List;
import model.Alumno;
import model.AlumnoResumen;
import model.ItemCatalogo;

// Conecta las ventanas con el DAO que realiza las operaciones en Oracle.
public class AlumnoController
{

    private final AlumnoDAO alumnoDao = new AlumnoDAO();

    // Registra un alumno y sus datos relacionados.
    public int agregarAlumno(Alumno alumno) throws AppException
    {
        return alumnoDao.agregarAlumno(alumno);
    }

    // Obtiene los alumnos activos para la tabla.
    public List<AlumnoResumen> consultarAlumnos() throws AppException
    {
        return alumnoDao.consultarAlumnos();
    }

    // Busca el detalle del alumno a partir de su número de control.
    public Alumno consultarPorNoControl(String noControl) throws AppException
    {
        return alumnoDao.consultarPorNoControl(noControl);
    }

    // Obtiene las materias inscritas.
    public List<ItemCatalogo> consultarMaterias(String noControl) throws AppException
    {
        return alumnoDao.consultarMaterias(noControl);
    }

    // Envía los cambios del alumno al DAO.
    public boolean actualizarAlumno(Alumno alumno) throws AppException
    {
        return alumnoDao.actualizarAlumno(alumno);
    }

    // Solicita una baja lógica del registro.
    public boolean eliminarAlumno(String noControl) throws AppException
    {
        return alumnoDao.eliminarAlumno(noControl);
    }
}
