package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Profesor;

/*
 * Aquí va la explicación del código de abajo
 */
public interface ProfesorDAO {

    List<Profesor> obtenerTodos() throws PersistenciaException;

    Profesor buscarPorRut(String rut) throws PersistenciaException;
}
