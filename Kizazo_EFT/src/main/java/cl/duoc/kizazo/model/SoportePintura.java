package cl.duoc.kizazo.model;

/*
 * Aquí va la explicación del código de abajo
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
