package cl.duoc.kizazo.model;

/*
 * Aquí va la explicación del código de abajo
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
