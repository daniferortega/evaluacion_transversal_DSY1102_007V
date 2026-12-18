package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Clase;

/*
 * Interfaz DATA ACCESS OBJECT de la CLASE CLASE
 * define acciones CRUD sobre la TABLA en BD de clase
 * Solo declara que hacer, pero no como.
 *
 */
public interface ClaseDAO {

    List<Clase> obtenerTodos() throws PersistenciaException;

    Clase buscarPorId(String idClase) throws PersistenciaException;

    void insertar(Clase c) throws PersistenciaException;

    void actualizar(Clase c) throws PersistenciaException;

    void eliminar(String idClase) throws PersistenciaException;
}
