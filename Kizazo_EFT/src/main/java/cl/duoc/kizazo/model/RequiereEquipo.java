package cl.duoc.kizazo.model;

/*
 * Interfaz que es implementada en Animación y Dibujo para ver si los alumnos tienen equipo o se aplicará recargo
 * de acuerdo a los parámetros en cada clase.
 */
public interface RequiereEquipo {

    boolean isTieneEquipo();

    void setTieneEquipo(boolean tieneEquipo);
}
