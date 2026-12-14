package cl.duoc.kizazo.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import cl.duoc.kizazo.model.Animacion;
import cl.duoc.kizazo.model.BloqueHorario;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.Dibujo;
import cl.duoc.kizazo.model.ModalidadDibujo;
import cl.duoc.kizazo.model.Pintura;
import cl.duoc.kizazo.model.Profesor;
import cl.duoc.kizazo.model.SoportePintura;
import cl.duoc.kizazo.model.TipoPintura;

/**
 * Construye objetos Clase a partir de una fila de ResultSet.
 * La columna id_tipo decide qué subclase se crea.
 * Lo usan ClaseDAOImpl y ReservaDAOImpl.
 */
final class ClaseMapper {

    static final int ID_ANIMACION = 1;
    static final int ID_PINTURA = 2;
    static final int ID_DIBUJO = 3;

    /** Columnas de clase y profesor que necesita desdeResultSet (alias c = clase, p = profesor). */
    static final String COLUMNAS_CLASE =
            "c.id_clase, c.id_tipo, c.nombre, c.cantidad_clases, c.rut_profesor, "
            + "p.nombre_completo AS nombre_profesor, c.tiene_experiencia, c.fecha, c.bloque_horario, "
            + "c.tiene_licencia_propia, c.es_personalizada, c.tiene_equipo, "
            + "c.tipo_pintura, c.soporte, c.tiene_material, c.modalidad";

    private ClaseMapper() {
    }

    /** Devuelve el id_tipo que corresponde a la subclase. */
    static int idTipoDe(Clase clase) {
        if (clase instanceof Animacion) {
            return ID_ANIMACION;
        }
        if (clase instanceof Pintura) {
            return ID_PINTURA;
        }
        if (clase instanceof Dibujo) {
            return ID_DIBUJO;
        }
        throw new IllegalArgumentException("Tipo de clase no soportado: " + clase.getClass().getSimpleName());
    }

    static Clase desdeResultSet(ResultSet rs) throws SQLException {
        String idClase = rs.getString("id_clase");
        int idTipo = rs.getInt("id_tipo");
        String nombre = rs.getString("nombre");
        int cantidad = rs.getInt("cantidad_clases");
        Profesor profesor = new Profesor(rs.getString("rut_profesor"), rs.getString("nombre_profesor"));
        boolean experiencia = rs.getInt("tiene_experiencia") == 1;
        LocalDate fecha = rs.getDate("fecha").toLocalDate();
        BloqueHorario bloque = BloqueHorario.desdeCodigo(rs.getString("bloque_horario"));

        switch (idTipo) {
            case ID_ANIMACION:
                return new Animacion(idClase, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        rs.getInt("tiene_licencia_propia") == 1,
                        rs.getInt("es_personalizada") == 1,
                        rs.getInt("tiene_equipo") == 1);
            case ID_PINTURA:
                return new Pintura(idClase, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        TipoPintura.desdeCodigo(rs.getString("tipo_pintura")),
                        SoportePintura.desdeCodigo(rs.getString("soporte")),
                        rs.getInt("tiene_material") == 1);
            case ID_DIBUJO:
                return new Dibujo(idClase, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        ModalidadDibujo.desdeCodigo(rs.getString("modalidad")),
                        rs.getInt("tiene_equipo") == 1);
            default:
                throw new SQLException("Tipo de clase desconocido: " + idTipo);
        }
    }
}
