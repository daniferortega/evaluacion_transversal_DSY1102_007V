package cl.duoc.kizazo.model;

/**
 * Utilidad para validar RUT chilenos con el algoritmo módulo 11.
 * Formato aceptado: 12345678-K (sin puntos, con guion).
 */
public final class ValidadorRut {

    private static final String PATRON = "^\\d{7,8}-[\\dK]$";

    private ValidadorRut() {
    }

    /**
     * Quita puntos y espacios y pasa el texto a mayúscula.
     */
    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replace(".", "").replace(" ", "").trim().toUpperCase();
    }

    /**
     * Valida el formato y el dígito verificador del RUT.
     */
    public static boolean esValido(String rut) {
        String limpio = normalizar(rut);
        if (!limpio.matches(PATRON)) {
            return false;
        }
        String[] partes = limpio.split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);
        return calcularDigitoVerificador(cuerpo) == dvIngresado;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }
}
