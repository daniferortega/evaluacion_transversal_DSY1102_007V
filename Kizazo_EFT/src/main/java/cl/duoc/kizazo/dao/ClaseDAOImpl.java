package cl.duoc.kizazo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.kizazo.conexion.ConexionBD;
import cl.duoc.kizazo.model.Animacion;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.Dibujo;
import cl.duoc.kizazo.model.Pintura;

/*
 * Implementación de ClaseDAO usando JDBC sobre Oracle.
 * Construccion de metodos sobre interfaz para generar las acciones CRUD
 * PersistenciaException con mensajes entendibles para el usuario.
 * No valida datos de entrada: eso ocurre antes, en la capa controller/model.
 */
public class ClaseDAOImpl implements ClaseDAO {

    private static final int ORA_PK_DUPLICADA = 1;
    private static final int ORA_FK_HIJOS = 2292;

    private static final String SQL_SELECT = "SELECT " + ClaseMapper.COLUMNAS_CLASE
            + " FROM clase c JOIN profesor p ON p.rut = c.rut_profesor";

    private static final String SQL_LISTAR = SQL_SELECT + " ORDER BY c.fecha, c.bloque_horario, c.id_clase";

    private static final String SQL_BUSCAR = SQL_SELECT + " WHERE c.id_clase = ?";

    private static final String SQL_INSERTAR = "INSERT INTO clase (id_clase, id_tipo, nombre, duracion_horas, "
            + "cantidad_clases, rut_profesor, tiene_experiencia, fecha, bloque_horario, "
            + "tiene_licencia_propia, es_personalizada, tiene_equipo, tipo_pintura, soporte, tiene_material, modalidad) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR = "UPDATE clase SET id_tipo = ?, nombre = ?, duracion_horas = ?, "
            + "cantidad_clases = ?, rut_profesor = ?, tiene_experiencia = ?, fecha = ?, bloque_horario = ?, "
            + "tiene_licencia_propia = ?, es_personalizada = ?, tiene_equipo = ?, tipo_pintura = ?, soporte = ?, "
            + "tiene_material = ?, modalidad = ? WHERE id_clase = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM clase WHERE id_clase = ?";

    @Override
    public List<Clase> obtenerTodos() throws PersistenciaException {
        List<Clase> clases = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clases.add(ClaseMapper.desdeResultSet(rs));
            }
            return clases;
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al obtener las clases", ex);
        }
    }

    @Override
    public Clase buscarPorId(String idClase) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, idClase);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? ClaseMapper.desdeResultSet(rs) : null;
            }
        } catch (SQLException | IllegalArgumentException ex) {
            throw new PersistenciaException("Error al buscar la clase", ex);
        }
    }

    @Override
    public void insertar(Clase c) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, c.getIdClase());
            asignarDatos(ps, c, 2);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al insertar la clase");
        }
    }

    @Override
    public void actualizar(Clase c) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            int i = asignarDatos(ps, c, 1);
            ps.setString(i, c.getIdClase());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al actualizar la clase");
        }
    }

    @Override
    public void eliminar(String idClase) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, idClase);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw traducir(ex, "Error al eliminar la clase");
        }
    }

    /**
     * Asigna todas las columnas salvo id_clase, desde la posición indicada.
     * Las columnas propias de otro tipo de clase quedan en null.
     *
     * @return la siguiente posición libre
     */
    private int asignarDatos(PreparedStatement ps, Clase c, int inicio) throws SQLException {
        int i = inicio;
        ps.setInt(i++, ClaseMapper.idTipoDe(c));
        ps.setString(i++, c.getNombre());
        ps.setInt(i++, c.getDuracionHoras());
        ps.setInt(i++, c.getCantidadClases());
        ps.setString(i++, c.getProfesor().getRut());
        ps.setInt(i++, c.isTieneExperiencia() ? 1 : 0);
        ps.setDate(i++, Date.valueOf(c.getFecha()));
        ps.setString(i++, c.getBloqueHorario().name());

        Integer licencia = null;
        Integer personalizada = null;
        Integer equipo = null;
        String tipoPintura = null;
        String soporte = null;
        Integer material = null;
        String modalidad = null;

        if (c instanceof Animacion) {
            Animacion a = (Animacion) c;
            licencia = a.isTieneLicenciaPropia() ? 1 : 0;
            personalizada = a.isEsPersonalizada() ? 1 : 0;
            equipo = a.isTieneEquipo() ? 1 : 0;
        } else if (c instanceof Pintura) {
            Pintura p = (Pintura) c;
            tipoPintura = p.getTipoPintura().name();
            soporte = p.getSoporte().name();
            material = p.isTieneMaterial() ? 1 : 0;
        } else if (c instanceof Dibujo) {
            Dibujo d = (Dibujo) c;
            modalidad = d.getModalidad().name();
            equipo = d.isTieneEquipo() ? 1 : 0;
        }

        ps.setObject(i++, licencia, Types.NUMERIC);
        ps.setObject(i++, personalizada, Types.NUMERIC);
        ps.setObject(i++, equipo, Types.NUMERIC);
        ps.setObject(i++, tipoPintura, Types.VARCHAR);
        ps.setObject(i++, soporte, Types.VARCHAR);
        ps.setObject(i++, material, Types.NUMERIC);
        ps.setObject(i++, modalidad, Types.VARCHAR);
        return i;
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
