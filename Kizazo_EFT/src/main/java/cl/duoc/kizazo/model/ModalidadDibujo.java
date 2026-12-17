package cl.duoc.kizazo.model;

/*
 * Esta clase hace la diferencia de modalidades para el taller de Dibujo en dos tipos, tradicional y digital, la cual
 * es implementada en la clase Dibujo. También verifica que el campo no esté en blanco o lanza un error de modalidad
 * desconocida.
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
