package cl.duoc.kizazo.model;

import java.time.LocalDate;

/*
 * Construye la reserva incorporando Alumno, Clase, EstadoReserva, calcula costo total de todas las sesiones
 */
public class Reserva {

    private int id;
    private Alumno alumno;
    private Clase clase;
    private EstadoReserva estado;
    private LocalDate fechaRegistro;

    /** Constructor para una reserva nueva (el id y la fecha de registro los pone la BD). */
    public Reserva(Alumno alumno, Clase clase, EstadoReserva estado) {
        this(0, alumno, clase, estado, null);
    }

    /** Constructor para una reserva leída desde la BD o en edición. */
    public Reserva(int id, Alumno alumno, Clase clase, EstadoReserva estado, LocalDate fechaRegistro) {
        setId(id);
        setAlumno(alumno);
        setClase(clase);
        setEstado(estado);
        this.fechaRegistro = fechaRegistro;
    }

    /** Costo total de la reserva: el costo de todas las sesiones de la clase. */
    public double getCostoTotal() {
        return clase.calcularCosto();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID de la reserva no puede ser negativo.");
        }
        this.id = id;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        if (alumno == null) {
            throw new IllegalArgumentException("Debes seleccionar un alumno.");
        }
        this.alumno = alumno;
    }

    public Clase getClase() {
        return clase;
    }

    public void setClase(Clase clase) {
        if (clase == null) {
            throw new IllegalArgumentException("Debes seleccionar una clase.");
        }
        this.clase = clase;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debes seleccionar el estado de la reserva.");
        }
        this.estado = estado;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }
}
