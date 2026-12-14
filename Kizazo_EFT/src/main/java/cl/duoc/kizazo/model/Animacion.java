package cl.duoc.kizazo.model;

import java.time.LocalDate;

/**
 * Clase de animación. Si es personalizada tiene precio cerrado; si no, se cobran
 * recargos cuando el alumno no tiene licencia propia del software o no trae equipo.
 */
public class Animacion extends Clase implements RequiereEquipo {

    public static final String TIPO = "Animación";
    public static final double PRECIO_PERSONALIZADA = 50000;
    public static final double RECARGO_SIN_LICENCIA = 5000;
    public static final double RECARGO_SIN_EQUIPO = 5000;

    private boolean tieneLicenciaPropia;
    private boolean esPersonalizada;
    private boolean tieneEquipo;

    public Animacion(String idClase, String nombre, int cantidadClases, Profesor profesor,
                     boolean tieneExperiencia, LocalDate fecha, BloqueHorario bloqueHorario,
                     boolean tieneLicenciaPropia, boolean esPersonalizada, boolean tieneEquipo) {
        super(idClase, nombre, cantidadClases, profesor, tieneExperiencia, fecha, bloqueHorario);
        setTieneLicenciaPropia(tieneLicenciaPropia);
        setEsPersonalizada(esPersonalizada);
        setTieneEquipo(tieneEquipo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoSesion() {
        if (esPersonalizada) {
            return PRECIO_PERSONALIZADA;
        }
        double costo = COSTO_BASE;
        if (!tieneLicenciaPropia) {
            costo += RECARGO_SIN_LICENCIA;
        }
        if (!tieneEquipo) {
            costo += RECARGO_SIN_EQUIPO;
        }
        return costo;
    }

    public boolean isTieneLicenciaPropia() {
        return tieneLicenciaPropia;
    }

    public void setTieneLicenciaPropia(boolean tieneLicenciaPropia) {
        this.tieneLicenciaPropia = tieneLicenciaPropia;
    }

    public boolean isEsPersonalizada() {
        return esPersonalizada;
    }

    public void setEsPersonalizada(boolean esPersonalizada) {
        this.esPersonalizada = esPersonalizada;
    }

    @Override
    public boolean isTieneEquipo() {
        return tieneEquipo;
    }

    @Override
    public void setTieneEquipo(boolean tieneEquipo) {
        this.tieneEquipo = tieneEquipo;
    }
}
