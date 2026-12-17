package cl.duoc.kizazo.model;

import java.util.Objects;

/*
 * Construye Alumnos con sus datos respectivos, validando que no estén vacíos, tengan un largo que no sobrepase 80
 * caracteres (nombre completo) o sigan el formato (en caso de teléfono)
 */
public class Alumno {

    private static final String PATRON_TELEFONO = "^9\\d{8}$";

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Alumno(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String limpio = ValidadorRut.normalizar(rut);
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El RUT del alumno es obligatorio.");
        }
        if (!ValidadorRut.esValido(limpio)) {
            throw new IllegalArgumentException("El RUT del alumno no es válido (formato 12345678-K).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del alumno es obligatorio.");
        }
        if (nombreCompleto.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre del alumno no puede superar los 80 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String limpio = (telefono == null) ? "" : telefono.trim();
        if (!limpio.matches(PATRON_TELEFONO)) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos y comenzar con 9.");
        }
        this.telefono = limpio;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Alumno)) {
            return false;
        }
        return Objects.equals(rut, ((Alumno) o).rut);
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
