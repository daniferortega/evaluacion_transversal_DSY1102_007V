package cl.duoc.kizazo.model;

/*
 * Clase que diferencia si el soporte de pintura es papel o lienzo, validando que el campo no esté vacío
 * sin importar mayus/minuscula
 */
public enum SoportePintura {

    PAPEL("Papel"),
    LIENZO("Lienzo");

    private final String etiqueta;

    SoportePintura(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static SoportePintura desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El soporte es obligatorio.");
        }
        for (SoportePintura s : values()) {
            if (s.name().equalsIgnoreCase(codigo.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Soporte desconocido: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
