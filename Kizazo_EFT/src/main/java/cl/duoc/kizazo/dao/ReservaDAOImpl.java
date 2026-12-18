package cl.duoc.kizazo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.kizazo.conexion.ConexionBD;
import cl.duoc.kizazo.model.Alumno;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.EstadoReserva;
import cl.duoc.kizazo.model.Reserva;

/*
 * Implementación de ReservaDAO usando JDBC sobre Oracle.
 * Construccion de metodos sobre interfaz para generar las acciones CRUD
 * PersistenciaException con mensajes entendibles para el usuario.
 * No valida datos de entrada: eso ocurre antes, en la capa controller/model.
 */
public class ReservaDAOImpl implements ReservaDAO {

    private static final int ORA_PK_DUPLICADA = 1;
    private static final int ORA_FK_HIJOS = 2292;

    private static final String SQL_LISTAR = "SELECT r.id, r.estado, r.fecha_registro, "
            + "a.rut AS rut_alumno, a.nombre_completo AS nombre_alumno, a.telefono, "
            + ClaseMapper.COLUMNAS_CLASE
            + " FROM reserva r"
            + " JOIN alumno a ON a.rut = r.rut_alumno"
            + " JOIN clase c ON c.id_clase = r.id_clase"
            + " JOIN profesor p ON p.rut = c.rut_profesor"
            + " ORDER BY r.id";

    private static final String SQL_INSERTAR =
            "INSERT INTO reserva (rut_alumno, id_clase, estado) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE reserva SET rut_alumno = ?, id_clase = ?, estado = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM reserva WHERE id = ?";

    private static final String SQL_CONTAR_CUPOS =
            "SELECT COUNT(*) FROM reserva WHERE id_clase = ? AND estado <> ?";

    private static final String SQL_CLASE_EN_FECHA = "SELECT COUNT(*) FROM reserva r"
            + " JOIN clase c ON c.id_clase = r.id_clase"
            + " WHERE r.rut_alumno = ? AND c.fecha = ? AND r.estado <> ? AND r.id <> ?";

    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Alumno alumno = new Alumno(rs.getString("rut_alumno"), rs.getString("nombre_alumno"),
                        rs.getString("telefono"));
                Clase clase = ClaseMapper.desdeResultSet(rs);
                Date registro = rs.getDate("fecha_registro");
                reservas.add(new Reserva(rs.getInt("id"), alumno, clase,
                        EstadoReserva.desdeCodigo(rs.getString("estado")),
                        registro == null ? null : registro.toLocalDate()));
            }
            return reservas;
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al obtener las reservas", ex);
        }
    }

    @Override
    public void insertar(Reserva r) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, r.getAlumno().getRut());
            ps.setString(2, r.getClase().getIdClase());
            ps.setString(3, r.getEstado().name());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al insertar la reserva");
        }
    }

    @Override
    public void actualizar(Reserva r) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, r.getAlumno().getRut());
            ps.setString(2, r.getClase().getIdClase());
            ps.setString(3, r.getEstado().name());
            ps.setInt(4, r.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al actualizar la reserva");
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al eliminar la reserva");
        }
    }

    @Override
    public int contarCuposOcupados(String idClase) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_CUPOS)) {
            ps.setString(1, idClase);
            ps.setString(2, EstadoReserva.CANCELADA_REPROGRAMADA.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al contar los cupos de la clase", ex);
        }
    }

    @Override
    public boolean alumnoTieneClaseEnFecha(String rutAlumno, LocalDate fecha, int idReservaExcluir)
            throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CLASE_EN_FECHA)) {
            ps.setString(1, rutAlumno);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setString(3, EstadoReserva.CANCELADA_REPROGRAMADA.name());
            ps.setInt(4, idReservaExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al revisar las clases del alumno", ex);
        }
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
