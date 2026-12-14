package cl.duoc.kizazo.model;

import java.time.LocalDate;

/**
 * Clase de pintura. Se cobra un recargo de material según el tipo de pintura,
 * salvo que el alumno traiga su material o que el soporte sea papel.
 */
public class Pintura extends Clase {

    public static final String TIPO = "Pintura";

    private TipoPintura tipoPintura;
    private SoportePintura soporte;
    private boolean tieneMaterial;

    public Pintura(String idClase, String nombre, int cantidadClases, Profesor profesor,
                   boolean tieneExperiencia, LocalDate fecha, BloqueHorario bloqueHorario,
                   TipoPintura tipoPintura, SoportePintura soporte, boolean tieneMaterial) {
        super(idClase, nombre, cantidadClases, profesor, tieneExperiencia, fecha, bloqueHorario);
        setTipoPintura(tipoPintura);
        setSoporte(soporte);
        setTieneMaterial(tieneMaterial);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoSesion() {
        if (tieneMaterial || soporte == SoportePintura.PAPEL) {
            return COSTO_BASE;
        }
        return COSTO_BASE + tipoPintura.getRecargoSinMaterial();
    }

    public TipoPintura getTipoPintura() {
        return tipoPintura;
    }

    public void setTipoPintura(TipoPintura tipoPintura) {
        if (tipoPintura == null) {
            throw new IllegalArgumentException("Debes seleccionar el tipo de pintura.");
        }
        this.tipoPintura = tipoPintura;
    }

    public SoportePintura getSoporte() {
        return soporte;
    }

    public void setSoporte(SoportePintura soporte) {
        if (soporte == null) {
            throw new IllegalArgumentException("Debes seleccionar el soporte.");
        }
        this.soporte = soporte;
    }

    public boolean isTieneMaterial() {
        return tieneMaterial;
    }

    public void setTieneMaterial(boolean tieneMaterial) {
        this.tieneMaterial = tieneMaterial;
    }
}
