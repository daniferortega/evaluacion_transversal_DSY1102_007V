package cl.duoc.kizazo.model;

/*
 * tipo de clase que va a determinar los bloques horarios disponibles para las clases del taller,
 * valida que no esté vacío
 */
public enum BloqueHorario {

    B1("09:00 - 11:00"),
    B2("11:00 - 13:00"),
    B3("15:00 - 17:00"),
    B4("17:00 - 19:00"),
    B5("19:00 - 21:00");

    private final String etiqueta;

    BloqueHorario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static BloqueHorario desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El bloque horario es obligatorio.");
        }
        for (BloqueHorario b : values()) {
            if (b.name().equalsIgnoreCase(codigo.trim())) {
                return b;
            }
        }
        throw new IllegalArgumentException("Bloque horario desconocido: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
