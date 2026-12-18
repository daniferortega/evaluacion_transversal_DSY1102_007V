package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Alumno;

/*
 * Interfaz DATA ACCESS OBJECT  de la clase Alumno
 * define acciones CRUD sobre la TABLA en BD de alumno
 * Solo declara que hacer, pero no como.
 *
 */
public interface AlumnoDAO {

    List<Alumno> obtenerTodos() throws PersistenciaException;

    Alumno buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Alumno a) throws PersistenciaException;

    void actualizar(Alumno a) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
