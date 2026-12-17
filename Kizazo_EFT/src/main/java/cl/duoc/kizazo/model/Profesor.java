package cl.duoc.kizazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/*
 * Construye profesor con sus datos respectivos, validando cada uno de ellos, que los campos no estén vacíos
 * se agregan clases que imparte el profesor
 * utiliza clase ValidadorRut para validar este dato
 */
public class Profesor {

    private String rut;
    private String nombreCompleto;
    private final List<Clase> clases = new ArrayList<>();

    public Profesor(String rut, String nombreCompleto) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String limpio = ValidadorRut.normalizar(rut);
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El RUT del profesor es obligatorio.");
        }
        if (!ValidadorRut.esValido(limpio)) {
            throw new IllegalArgumentException("El RUT del profesor no es válido (formato 12345678-K).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del profesor es obligatorio.");
        }
        if (nombreCompleto.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre del profesor no puede superar los 80 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    /**
     * Clases que imparte el profesor (solo lectura). La llena el Repository.
     */
    public List<Clase> getClases() {
        return Collections.unmodifiableList(clases);
    }

    public void agregarClase(Clase clase) {
        if (clase == null) {
            throw new IllegalArgumentException("La clase no puede ser nula.");
        }
        clases.add(clase);
    }

    public int getCantidadClases() {
        return clases.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Profesor)) {
            return false;
        }
        return Objects.equals(rut, ((Profesor) o).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
