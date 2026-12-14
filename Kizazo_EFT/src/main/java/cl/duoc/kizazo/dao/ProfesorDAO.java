package cl.duoc.kizazo.dao;

import java.util.List;

import cl.duoc.kizazo.model.Profesor;

/**
 * Contrato de acceso a datos para los profesores.
 * El taller tiene dos profesores fijos (cargados por el script SQL),
 * por eso solo hay operaciones de lectura.
 */
public interface ProfesorDAO {

    List<Profesor> obtenerTodos() throws PersistenciaException;

    Profesor buscarPorRut(String rut) throws PersistenciaException;
}
