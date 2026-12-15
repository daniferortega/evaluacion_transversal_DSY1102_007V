package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Alumno;

/*
 * Aquí va la explicación del código de abajo
 */
public interface AlumnoDAO {

    List<Alumno> obtenerTodos() throws PersistenciaException;

    Alumno buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Alumno a) throws PersistenciaException;

    void actualizar(Alumno a) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
