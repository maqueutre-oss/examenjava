package cl.duoc.brumaaustral.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Formato de valores para mostrar en la interfaz. */
public final class Formato {

    private static final NumberFormat NUMERO_CHILE = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private Formato() {
        // Clase utilitaria: no se instancia
    }

    /** Ejemplo: 161500 -> "$161.500" */
    public static String moneda(int monto) {
        return "$" + NUMERO_CHILE.format(monto);
    }
}
