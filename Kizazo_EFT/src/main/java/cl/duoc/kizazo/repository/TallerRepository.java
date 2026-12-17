package cl.duoc.kizazo.repository;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cl.duoc.kizazo.dao.AlumnoDAO;
import cl.duoc.kizazo.dao.AlumnoDAOImpl;
import cl.duoc.kizazo.dao.ClaseDAO;
import cl.duoc.kizazo.dao.ClaseDAOImpl;
import cl.duoc.kizazo.dao.PersistenciaException;
import cl.duoc.kizazo.dao.ProfesorDAO;
import cl.duoc.kizazo.dao.ProfesorDAOImpl;
import cl.duoc.kizazo.dao.ReservaDAO;
import cl.duoc.kizazo.dao.ReservaDAOImpl;
import cl.duoc.kizazo.model.Alumno;
import cl.duoc.kizazo.model.Animacion;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.Dibujo;
import cl.duoc.kizazo.model.EstadoReserva;
import cl.duoc.kizazo.model.Pintura;
import cl.duoc.kizazo.model.Profesor;
import cl.duoc.kizazo.model.Reserva;

/*
 * La clase TallerRepository corresponde a un Singleton (patrón de diseño) y su función es coordinar a los
 * distintos DAOs sin duplicar estados, entonces verifica que cada función en el dao cumpla los requisitos,
 * que no hayan por ejemplo reservas duplicadas, entre otras funciones presentes en la capa DAO.
 */
public class TallerRepository {

    /** Máximo de cupos por clase (todos los tipos). */
    public static final int CUPO_MAXIMO = 20;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static TallerRepository instancia;

    private final ClaseDAO claseDAO;
    private final ProfesorDAO profesorDAO;
    private final AlumnoDAO alumnoDAO;
    private final ReservaDAO reservaDAO;

    private TallerRepository() {
        this.claseDAO = new ClaseDAOImpl();
        this.profesorDAO = new ProfesorDAOImpl();
        this.alumnoDAO = new AlumnoDAOImpl();
        this.reservaDAO = new ReservaDAOImpl();
    }

    public static synchronized TallerRepository getInstance() {
        if (instancia == null) {
            instancia = new TallerRepository();
        }
        return instancia;
    }

    /** Hace una consulta simple para comprobar que la base de datos responde. */
    public void probarConexion() throws PersistenciaException {
        profesorDAO.obtenerTodos();
    }

    public List<Clase> listarClases() throws PersistenciaException {
        return claseDAO.obtenerTodos();
    }

    public void guardarClase(Clase clase, boolean esNueva) throws PersistenciaException, ReglaNegocioException {
        if (clase.getProfesor() == null) {
            throw new ReglaNegocioException("La clase debe tener un profesor.");
        }
        if (esNueva) {
            clase.validarFechaParaRegistro();
            if (claseDAO.buscarPorId(clase.getIdClase()) != null) {
                throw new ReglaNegocioException("Ya existe una clase con el ID " + clase.getIdClase() + ".");
            }
        }
        if (profesorDAO.buscarPorRut(clase.getProfesor().getRut()) == null) {
            throw new ReglaNegocioException("El profesor seleccionado no existe.");
        }
        // Un profesor no puede tener dos clases en la misma fecha y bloque horario
        for (Clase otra : claseDAO.obtenerTodos()) {
            boolean esOtraClase = !otra.getIdClase().equals(clase.getIdClase());
            if (esOtraClase
                    && otra.getProfesor().equals(clase.getProfesor())
                    && otra.getFecha().equals(clase.getFecha())
                    && otra.getBloqueHorario() == clase.getBloqueHorario()) {
                throw new ReglaNegocioException("El profesor ya tiene una clase en ese horario.");
            }
        }
        if (esNueva) {
            claseDAO.insertar(clase);
        } else {
            claseDAO.actualizar(clase);
        }
    }

    /**
     * Registra una clase nueva e inscribe en ella al alumno elegido (pantalla "Inscribir en clase").
     * Antes de guardar nada valida que el alumno pueda tomar la clase, para no dejar
     * una clase creada sin su inscripción.
     */
    public void inscribirEnClaseNueva(Clase clase, Alumno alumno)
            throws PersistenciaException, ReglaNegocioException {
        if (alumno == null) {
            throw new ReglaNegocioException("Debes seleccionar el alumno que se inscribe en la clase.");
        }
        if (alumnoDAO.buscarPorRut(alumno.getRut()) == null) {
            throw new ReglaNegocioException("El alumno seleccionado no existe.");
        }
        // R2: una sola clase por día para cada alumno
        if (reservaDAO.alumnoTieneClaseEnFecha(alumno.getRut(), clase.getFecha(), 0)) {
            throw new ReglaNegocioException("El alumno ya tiene una clase el "
                    + clase.getFecha().format(FORMATO_FECHA) + ".");
        }
        guardarClase(clase, true);
        guardarReserva(new Reserva(alumno, clase, EstadoReserva.RESERVADA_SIN_PAGAR), true);
    }

    /**
     * Genera el siguiente ID libre para el tipo de clase: 4 letras del tipo + 2 números
     * (ej: ANIM01, PINT02, DIBU03).
     */
    public String generarIdClase(String tipo) throws PersistenciaException, ReglaNegocioException {
        String prefijo = prefijoId(tipo);
        int mayor = 0;
        for (Clase c : claseDAO.obtenerTodos()) {
            String id = c.getIdClase();
            if (id.startsWith(prefijo)) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(id.substring(prefijo.length())));
                } catch (NumberFormatException ex) {
                    // ID con otro formato: se ignora
                }
            }
        }
        if (mayor >= 99) {
            throw new ReglaNegocioException("Se alcanzó el máximo de clases de " + tipo + " (99).");
        }
        return String.format("%s%02d", prefijo, mayor + 1);
    }

    private String prefijoId(String tipo) {
        if (Animacion.TIPO.equals(tipo)) {
            return "ANIM";
        }
        if (Pintura.TIPO.equals(tipo)) {
            return "PINT";
        }
        if (Dibujo.TIPO.equals(tipo)) {
            return "DIBU";
        }
        throw new IllegalArgumentException("Debes seleccionar el tipo de clase.");
    }

    /**
     * Elimina la clase junto con sus inscripciones (reservas), ya que las
     * inscripciones se crean desde la misma pantalla de clases.
     */
    public void eliminarClase(String idClase) throws PersistenciaException, ReglaNegocioException {
        for (Reserva r : reservaDAO.obtenerTodos()) {
            if (r.getClase().getIdClase().equals(idClase)) {
                reservaDAO.eliminar(r.getId());
            }
        }
        claseDAO.eliminar(idClase);
    }

    /** Alumnos inscritos en cada clase (reservas que ocupan cupo), por ID de clase. */
    public Map<String, List<Alumno>> alumnosPorClase() throws PersistenciaException {
        Map<String, List<Alumno>> mapa = new HashMap<>();
        for (Reserva r : reservaDAO.obtenerTodos()) {
            if (r.getEstado().ocupaCupo()) {
                mapa.computeIfAbsent(r.getClase().getIdClase(), k -> new ArrayList<>()).add(r.getAlumno());
            }
        }
        return mapa;
    }

    /** Clases en que está inscrito cada alumno (reservas que ocupan cupo), por RUT. */
    public Map<String, List<Clase>> clasesPorAlumno() throws PersistenciaException {
        Map<String, List<Clase>> mapa = new HashMap<>();
        for (Reserva r : reservaDAO.obtenerTodos()) {
            if (r.getEstado().ocupaCupo()) {
                mapa.computeIfAbsent(r.getAlumno().getRut(), k -> new ArrayList<>()).add(r.getClase());
            }
        }
        return mapa;
    }

    /** Cupos ocupados de una clase (reservas que no están canceladas). */
    public int cuposOcupados(String idClase) throws PersistenciaException {
        return reservaDAO.contarCuposOcupados(idClase);
    }

    /** Cupos ocupados de todas las clases, en una sola consulta (para las tablas). */
    public Map<String, Integer> contarCuposPorClase() throws PersistenciaException {
        Map<String, Integer> cupos = new HashMap<>();
        for (Reserva r : reservaDAO.obtenerTodos()) {
            if (r.getEstado().ocupaCupo()) {
                cupos.merge(r.getClase().getIdClase(), 1, Integer::sum);
            }
        }
        return cupos;
    }

    /**
     * Lista los dos profesores fijos del taller (Daniela Ortega y Federico Furrencio)
     * con la colección de clases que imparte cada uno. Se usan en el ComboBox de Clases.
     */
    public List<Profesor> listarProfesores() throws PersistenciaException {
        List<Profesor> profesores = profesorDAO.obtenerTodos();
        Map<String, Profesor> porRut = new LinkedHashMap<>();
        for (Profesor p : profesores) {
            porRut.put(p.getRut(), p);
        }
        for (Clase c : claseDAO.obtenerTodos()) {
            Profesor p = porRut.get(c.getProfesor().getRut());
            if (p != null) {
                p.agregarClase(c);
            }
        }
        return profesores;
    }

    public List<Alumno> listarAlumnos() throws PersistenciaException {
        return alumnoDAO.obtenerTodos();
    }

    public void guardarAlumno(Alumno alumno, boolean esNuevo) throws PersistenciaException, ReglaNegocioException {
        if (esNuevo) {
            if (alumnoDAO.buscarPorRut(alumno.getRut()) != null) {
                throw new ReglaNegocioException("Ya existe un alumno con el RUT " + alumno.getRut() + ".");
            }
            alumnoDAO.insertar(alumno);
        } else {
            alumnoDAO.actualizar(alumno);
        }
    }

    public void eliminarAlumno(String rut) throws PersistenciaException, ReglaNegocioException {
        long reservas = reservaDAO.obtenerTodos().stream()
                .filter(r -> r.getAlumno().getRut().equals(rut))
                .count();
        if (reservas > 0) {
            throw new ReglaNegocioException("No se puede eliminar al alumno: está inscrito en "
                    + reservas + " clase(s). Elimina primero esas clases.");
        }
        alumnoDAO.eliminar(rut);
    }

    public List<Reserva> listarReservas() throws PersistenciaException {
        return reservaDAO.obtenerTodos();
    }

    public void guardarReserva(Reserva reserva, boolean esNueva) throws PersistenciaException, ReglaNegocioException {
        List<Reserva> existentes = reservaDAO.obtenerTodos();
        String rutAlumno = reserva.getAlumno().getRut();
        String idClase = reserva.getClase().getIdClase();

        // Reserva anterior (solo al editar), para saber si antes ocupaba cupo en esta clase
        Reserva anterior = null;
        if (!esNueva) {
            for (Reserva r : existentes) {
                if (r.getId() == reserva.getId()) {
                    anterior = r;
                }
            }
            if (anterior == null) {
                throw new ReglaNegocioException("La reserva que intentas editar ya no existe.");
            }
        }

        // No se puede reservar dos veces la misma clase para el mismo alumno
        for (Reserva r : existentes) {
            if (r.getId() != reserva.getId()
                    && r.getAlumno().getRut().equals(rutAlumno)
                    && r.getClase().getIdClase().equals(idClase)) {
                throw new ReglaNegocioException("El alumno ya tiene reservada la clase " + idClase + ".");
            }
        }

        if (reserva.getEstado().ocupaCupo()) {
            // R3: máximo de cupos por clase
            boolean yaOcupabaCupo = anterior != null
                    && anterior.getEstado().ocupaCupo()
                    && anterior.getClase().getIdClase().equals(idClase);
            if (!yaOcupabaCupo && reservaDAO.contarCuposOcupados(idClase) >= CUPO_MAXIMO) {
                throw new ReglaNegocioException("La clase " + idClase + " no tiene cupos disponibles ("
                        + CUPO_MAXIMO + "/" + CUPO_MAXIMO + ").");
            }
            // R2: una sola clase por día para cada alumno
            int idExcluir = esNueva ? 0 : reserva.getId();
            if (reservaDAO.alumnoTieneClaseEnFecha(rutAlumno, reserva.getClase().getFecha(), idExcluir)) {
                throw new ReglaNegocioException("El alumno ya tiene una clase el "
                        + reserva.getClase().getFecha().format(FORMATO_FECHA) + ".");
            }
        }

        if (esNueva) {
            reservaDAO.insertar(reserva);
        } else {
            reservaDAO.actualizar(reserva);
        }
    }

    public void eliminarReserva(int id) throws PersistenciaException {
        reservaDAO.eliminar(id);
    }
}
