package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Clase;

/**
 * Contrato de acceso a datos para las clases del taller.
 */
public interface ClaseDAO {

    List<Clase> obtenerTodos() throws PersistenciaException;

    Clase buscarPorId(String idClase) throws PersistenciaException;

    void insertar(Clase c) throws PersistenciaException;

    void actualizar(Clase c) throws PersistenciaException;

    void eliminar(String idClase) throws PersistenciaException;
}
