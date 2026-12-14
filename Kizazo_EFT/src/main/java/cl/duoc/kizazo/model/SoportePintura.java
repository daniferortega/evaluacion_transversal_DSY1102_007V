package cl.duoc.kizazo.model;

/**
 * Soporte sobre el que se pinta. En papel el material es gratis.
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

    /**
     * Obtiene el soporte a partir del código guardado en la BD (name()).
     */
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
