package cl.duoc.kizazo.model;

import java.time.LocalDate;

/*
 * clase hija de Clase, implementa RequiereEquipo para diferenciar costos si el alumno tiene o no tiene equipo,
 * estableciendo un recargo de 2000 en digital. Tambien diferencia el tipo de modalidad de dibujo (tradicional y digital) con
 * la clase ModalidadDIbujo.
 */
public class Dibujo extends Clase implements RequiereEquipo {

    public static final String TIPO = "Dibujo";
    public static final double RECARGO_DIGITAL_SIN_EQUIPO = 2000;

    private ModalidadDibujo modalidad;
    private boolean tieneEquipo;

    public Dibujo(String idClase, String nombre, int cantidadClases, Profesor profesor,
                  boolean tieneExperiencia, LocalDate fecha, BloqueHorario bloqueHorario,
                  ModalidadDibujo modalidad, boolean tieneEquipo) {
        super(idClase, nombre, cantidadClases, profesor, tieneExperiencia, fecha, bloqueHorario);
        setModalidad(modalidad);
        setTieneEquipo(tieneEquipo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoSesion() {
        if (modalidad == ModalidadDibujo.DIGITAL && !tieneEquipo) {
            return COSTO_BASE + RECARGO_DIGITAL_SIN_EQUIPO;
        }
        return COSTO_BASE;
    }

    public ModalidadDibujo getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadDibujo modalidad) {
        if (modalidad == null) {
            throw new IllegalArgumentException("Debes seleccionar la modalidad de dibujo.");
        }
        this.modalidad = modalidad;
        if (modalidad == ModalidadDibujo.TRADICIONAL) {
            this.tieneEquipo = false;
        }
    }

    @Override
    public boolean isTieneEquipo() {
        return tieneEquipo;
    }

    @Override
    public void setTieneEquipo(boolean tieneEquipo) {
        // En modalidad tradicional el equipo no aplica
        this.tieneEquipo = modalidad == ModalidadDibujo.DIGITAL && tieneEquipo;
    }
}
