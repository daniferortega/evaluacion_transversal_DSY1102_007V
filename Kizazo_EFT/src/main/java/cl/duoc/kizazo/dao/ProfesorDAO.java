package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Profesor;

/*
 * Interfaz DATA ACCESS OBJECT  de la clase Profesor
 * define acciones CRUD sobre la TABLA en BD de profesor
 * Solo declara que hacer, pero no como.
 *
 */
public interface ProfesorDAO {

    List<Profesor> obtenerTodos() throws PersistenciaException;

    Profesor buscarPorRut(String rut) throws PersistenciaException;
}
