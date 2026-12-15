package cl.duoc.brumaaustral.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {

    private static final NumberFormat NUMERO_CHILE = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private Formato() {
    }

    public static String moneda(int monto) {
        return "$" + NUMERO_CHILE.format(monto);
    }
}
