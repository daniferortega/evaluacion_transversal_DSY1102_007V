package cl.duoc.kizazo.dao;

import java.time.LocalDate;
import java.util.List;

import cl.duoc.kizazo.model.Reserva;

/*
 *  * Interfaz DATA ACCESS OBJECT  de la clase Reserva
 * define acciones CRUD sobre la TABLA en BD de reserva
 * Solo declara que hacer, pero no como.
 *
 */
public interface ReservaDAO {

    List<Reserva> obtenerTodos() throws PersistenciaException;

    void insertar(Reserva r) throws PersistenciaException;

    void actualizar(Reserva r) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    /** Cuenta las reservas de la clase con estado distinto de CANCELADA_REPROGRAMADA. */
    int contarCuposOcupados(String idClase) throws PersistenciaException;

    /**
     * Indica si el alumno ya tiene una reserva activa en una clase con esa fecha,
     * sin contar la reserva idReservaExcluir (0 si es una reserva nueva).
     */
    boolean alumnoTieneClaseEnFecha(String rutAlumno, LocalDate fecha, int idReservaExcluir)
            throws PersistenciaException;
}
