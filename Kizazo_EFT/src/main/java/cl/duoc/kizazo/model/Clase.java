package cl.duoc.kizazo.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

/*
 * clase abstracta, es la plantilla base de una clase del taller Kizazo, contiene datos comunes para todas las clases
 * como id, nombre, cantidad de clases, profesor, si tiene experiencia. la fecha y el bloque horario de esta.
 * se declaran funciones getTipo() para ir diferenciando en el tipo de clases, calcularCosto, validar fechas y cantidades
 * de clases ingresadas, etc
 */
public abstract class Clase {

    /** Duración fija de cada sesión, en horas. */
    public static final int DURACION_HORAS = 2;
    public static final int MIN_SESIONES = 1;
    public static final int MAX_SESIONES = 6;
    public static final int MAX_NOMBRE = 60;

    /** Costo base de una sesión, compartido por todos los tipos. */
    protected static final double COSTO_BASE = 20000;

    private static final String PATRON_ID = "^[A-Z]{4}\\d{2}$";

    private String idClase;
    private String nombre;
    private int cantidadClases;
    private Profesor profesor;
    private boolean tieneExperiencia;
    private LocalDate fecha;
    private BloqueHorario bloqueHorario;

    protected Clase(String idClase, String nombre, int cantidadClases, Profesor profesor,
                    boolean tieneExperiencia, LocalDate fecha, BloqueHorario bloqueHorario) {
        setIdClase(idClase);
        setNombre(nombre);
        setCantidadClases(cantidadClases);
        setProfesor(profesor);
        setTieneExperiencia(tieneExperiencia);
        setFecha(fecha);
        setBloqueHorario(bloqueHorario);
    }

    /** Nombre del tipo de clase (Animación, Pintura o Dibujo). */
    public abstract String getTipo();

    /** Costo de una sola sesión según el tipo de clase. */
    public abstract double calcularCostoSesion();

    /** Costo total de las sesiones reservadas. */
    public double calcularCosto() {
        return calcularCostoSesion() * cantidadClases;
    }

    /** Sobrecarga: costo de una cantidad dada de sesiones. */
    public double calcularCosto(int sesiones) {
        validarSesiones(sesiones);
        return calcularCostoSesion() * sesiones;
    }

    /**
     * Valida que la fecha no sea anterior a hoy. Se usa solo al registrar una clase nueva
     * (las clases ya guardadas pueden tener fechas pasadas).
     */
    public void validarFechaParaRegistro() {
        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la clase no puede ser anterior a hoy.");
        }
    }

    private static void validarSesiones(int sesiones) {
        if (sesiones < MIN_SESIONES || sesiones > MAX_SESIONES) {
            throw new IllegalArgumentException("La cantidad de clases debe estar entre "
                    + MIN_SESIONES + " y " + MAX_SESIONES + ".");
        }
    }

    public String getIdClase() {
        return idClase;
    }

    public void setIdClase(String idClase) {
        if (idClase == null || idClase.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de la clase es obligatorio.");
        }
        String limpio = idClase.trim().toUpperCase();
        if (!limpio.matches(PATRON_ID)) {
            throw new IllegalArgumentException("El ID de la clase debe tener 4 letras y 2 números (ej: ANIM01).");
        }
        this.idClase = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la clase es obligatorio.");
        }
        if (nombre.trim().length() > MAX_NOMBRE) {
            throw new IllegalArgumentException("El nombre de la clase no puede superar los "
                    + MAX_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public int getDuracionHoras() {
        return DURACION_HORAS;
    }

    public int getCantidadClases() {
        return cantidadClases;
    }

    public void setCantidadClases(int cantidadClases) {
        validarSesiones(cantidadClases);
        this.cantidadClases = cantidadClases;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {
        if (profesor == null) {
            throw new IllegalArgumentException("La clase debe tener un profesor.");
        }
        this.profesor = profesor;
    }

    public boolean isTieneExperiencia() {
        return tieneExperiencia;
    }

    public void setTieneExperiencia(boolean tieneExperiencia) {
        this.tieneExperiencia = tieneExperiencia;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la clase es obligatoria.");
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("El taller no abre los domingos.");
        }
        this.fecha = fecha;
    }

    public BloqueHorario getBloqueHorario() {
        return bloqueHorario;
    }

    public void setBloqueHorario(BloqueHorario bloqueHorario) {
        if (bloqueHorario == null) {
            throw new IllegalArgumentException("El bloque horario es obligatorio.");
        }
        this.bloqueHorario = bloqueHorario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Clase)) {
            return false;
        }
        return Objects.equals(idClase, ((Clase) o).idClase);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idClase);
    }

    @Override
    public String toString() {
        return idClase + " - " + nombre;
    }
}
