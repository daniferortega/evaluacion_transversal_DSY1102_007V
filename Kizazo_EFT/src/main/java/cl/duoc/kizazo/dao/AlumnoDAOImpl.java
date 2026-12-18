package cl.duoc.kizazo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.kizazo.conexion.ConexionBD;
import cl.duoc.kizazo.model.Alumno;

/*
 * Implementación de AlumnoDAO usando JDBC sobre Oracle.
 * Construccion de metodos sobre interfaz para generar las acciones CRUD
 * PersistenciaException con mensajes entendibles para el usuario.
 * No valida datos de entrada: eso ocurre antes, en la capa controller/model.
 */
public class AlumnoDAOImpl implements AlumnoDAO {

    private static final int ORA_PK_DUPLICADA = 1;
    private static final int ORA_FK_HIJOS = 2292;

    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM alumno ORDER BY nombre_completo";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono FROM alumno WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO alumno (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE alumno SET nombre_completo = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM alumno WHERE rut = ?";

    @Override
    public List<Alumno> obtenerTodos() throws PersistenciaException {
        List<Alumno> alumnos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                alumnos.add(leer(rs));
            }
            return alumnos;
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al obtener los alumnos", ex);
        }
    }

    @Override
    public Alumno buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al buscar el alumno", ex);
        }
    }

    @Override
    public void insertar(Alumno a) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, a.getRut());
            ps.setString(2, a.getNombreCompleto());
            ps.setString(3, a.getTelefono());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al insertar el alumno");
        }
    }

    @Override
    public void actualizar(Alumno a) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, a.getNombreCompleto());
            ps.setString(2, a.getTelefono());
            ps.setString(3, a.getRut());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al actualizar el alumno");
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al eliminar el alumno");
        }
    }

    private Alumno leer(ResultSet rs) throws SQLException {
        return new Alumno(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
    }

    private PersistenciaException traducir(SQLException ex, String mensaje) {
        if (ex.getErrorCode() == ORA_FK_HIJOS) {
            return new PersistenciaException("No se puede eliminar: tiene registros asociados.", ex);
        }
        if (ex.getErrorCode() == ORA_PK_DUPLICADA) {
            return new PersistenciaException("Ya existe un registro con ese identificador.", ex);
        }
        return new PersistenciaException(mensaje, ex);
    }
}
