package cl.duoc.kizazo.model;

/**
 * Tipos de pintura disponibles. Cada tipo conoce el recargo que se cobra
 * cuando el alumno no trae su propio material (y el soporte no es papel).
 */
public enum TipoPintura {

    ACRILICO("Acrílico", 0),
    OLEO("Óleo", 10000),
    ACUARELA("Acuarela", 5000);

    private final String etiqueta;
    private final double recargoSinMaterial;

    TipoPintura(String etiqueta, double recargoSinMaterial) {
        this.etiqueta = etiqueta;
        this.recargoSinMaterial = recargoSinMaterial;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getRecargoSinMaterial() {
        return recargoSinMaterial;
    }

    /**
     * Obtiene el tipo a partir del código guardado en la BD (name()).
     */
    public static TipoPintura desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El tipo de pintura es obligatorio.");
        }
        for (TipoPintura t : values()) {
            if (t.name().equalsIgnoreCase(codigo.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de pintura desconocido: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
