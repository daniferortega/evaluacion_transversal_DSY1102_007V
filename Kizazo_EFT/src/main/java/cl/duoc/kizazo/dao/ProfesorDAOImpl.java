package cl.duoc.kizazo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.kizazo.conexion.ConexionBD;
import cl.duoc.kizazo.model.Profesor;

/*
 * Implementación de ProfesorDAO usando JDBC sobre Oracle.
 * Construccion de metodos sobre interfaz para generar las acciones CRUD
 * PersistenciaException con mensajes entendibles para el usuario.
 * No valida datos de entrada: eso ocurre antes, en la capa controller/model.
 */
public class ProfesorDAOImpl implements ProfesorDAO {

    private static final String SQL_LISTAR = "SELECT rut, nombre_completo FROM profesor ORDER BY nombre_completo";
    private static final String SQL_BUSCAR = "SELECT rut, nombre_completo FROM profesor WHERE rut = ?";

    @Override
    public List<Profesor> obtenerTodos() throws PersistenciaException {
        List<Profesor> profesores = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                profesores.add(new Profesor(rs.getString("rut"), rs.getString("nombre_completo")));
            }
            return profesores;
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al obtener los profesores", ex);
        }
    }

    @Override
    public Profesor buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Profesor(rs.getString("rut"), rs.getString("nombre_completo")) : null;
            }
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al buscar el profesor", ex);
        }
    }
}
