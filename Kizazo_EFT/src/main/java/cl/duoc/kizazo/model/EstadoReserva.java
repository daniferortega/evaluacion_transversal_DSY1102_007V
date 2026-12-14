package cl.duoc.kizazo.model;

/**
 * Estados posibles de una reserva, en el orden en que se muestran.
 */
public enum EstadoReserva {

    RESERVADA_PAGADA("Reservada y pagada"),
    RESERVADA_SIN_PAGAR("Reservada sin pagar"),
    IMPARTIDA("Impartida"),
    CANCELADA_REPROGRAMADA("Cancelada / reprogramada");

    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si una reserva en este estado ocupa un cupo de la clase.
     * Solo las reservas canceladas o reprogramadas liberan el cupo.
     */
    public boolean ocupaCupo() {
        return this != CANCELADA_REPROGRAMADA;
    }

    /**
     * Obtiene el estado a partir del código guardado en la BD (name()).
     */
    public static EstadoReserva desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El estado de la reserva es obligatorio.");
        }
        for (EstadoReserva e : values()) {
            if (e.name().equalsIgnoreCase(codigo.trim())) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de reserva desconocido: " + codigo);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
