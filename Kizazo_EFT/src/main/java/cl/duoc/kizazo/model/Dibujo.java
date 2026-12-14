package cl.duoc.kizazo.model;

import java.time.LocalDate;

/**
 * Clase de dibujo. El equipo solo tiene sentido en la modalidad digital:
 * si es tradicional, tieneEquipo se fuerza a false.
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
