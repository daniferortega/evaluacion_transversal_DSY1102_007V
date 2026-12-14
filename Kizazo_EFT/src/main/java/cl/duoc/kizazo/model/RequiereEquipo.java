package cl.duoc.kizazo.model;

/**
 * Comportamiento común de las clases en las que el alumno puede traer su propio equipo
 * (computador, tableta, etc.). La implementan Animacion y Dibujo.
 */
public interface RequiereEquipo {

    boolean isTieneEquipo();

    void setTieneEquipo(boolean tieneEquipo);
}
