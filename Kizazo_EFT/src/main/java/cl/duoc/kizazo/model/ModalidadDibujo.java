package cl.duoc.kizazo.model;

/**
 * Modalidad de una clase de dibujo.
 */
public enum ModalidadDibujo {

    TRADICIONAL("Tradicional"),
    DIGITAL("Digital");

    private final String etiqueta;

    ModalidadDibujo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Obtiene la modalidad a partir del código guardado en la BD (name()).
     */
    public static ModalidadDibujo desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("La modalidad es obligatoria.");
        }
        for (ModalidadDibujo m : values()) {
            if (m.name().equalsIgnoreCase(codigo.trim())) {
                return m;
            }
        }
        throw new IllegalArgumentException("Modalidad desconocida: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
