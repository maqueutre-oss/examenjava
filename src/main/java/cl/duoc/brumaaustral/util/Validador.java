package cl.duoc.brumaaustral.util;

import cl.duoc.brumaaustral.exception.ValidacionException;

import java.util.regex.Pattern;

/**
 * Validaciones reutilizables (C7). Cada método lanza ValidacionException
 * con un mensaje que indica qué debe corregir el usuario.
 * Varios métodos están sobrecargados (mismo nombre, distintos parámetros).
 */
public final class Validador {

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
        // Clase utilitaria: no se instancia
    }

    /** Verifica que un texto obligatorio no venga vacío. */
    public static String validarTexto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor.trim();
    }

    /** Sobrecarga: además del vacío, valida el largo mínimo y máximo. */
    public static String validarTexto(String valor, String campo, int minimo, int maximo) throws ValidacionException {
        String texto = validarTexto(valor, campo);
        if (texto.length() < minimo || texto.length() > maximo) {
            throw new ValidacionException(String.format(
                    "El campo \"%s\" debe tener entre %d y %d caracteres (tiene %d).",
                    campo, minimo, maximo, texto.length()));
        }
        return texto;
    }

    /** Valida que un número entero esté dentro de un rango. */
    public static int validarRango(int valor, int minimo, int maximo, String campo) throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(String.format(
                    "El campo \"%s\" debe estar entre %d y %d (se ingresó %d).",
                    campo, minimo, maximo, valor));
        }
        return valor;
    }

    /** Sobrecarga: recibe el texto de un formulario, lo convierte a entero y valida su rango. */
    public static int validarRango(String texto, int minimo, int maximo, String campo) throws ValidacionException {
        String limpio = validarTexto(texto, campo).replace(".", "");
        int valor;
        try {
            valor = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número entero (se ingresó \"" + texto.trim() + "\").");
        }
        return validarRango(valor, minimo, maximo, campo);
    }

    /** Valida que un texto cumpla un formato (expresión regular). */
    public static String validarFormato(String valor, Pattern patron, String campo, String formatoEsperado)
            throws ValidacionException {
        String texto = validarTexto(valor, campo);
        if (!patron.matcher(texto).matches()) {
            throw new ValidacionException("El campo \"" + campo + "\" no tiene un formato válido. Formato esperado: " + formatoEsperado + ".");
        }
        return texto;
    }

    /** Valida que se haya elegido una opción de una lista cerrada (ComboBox). */
    public static <T> T validarSeleccion(T valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar una opción en \"" + campo + "\".");
        }
        return valor;
    }

    /** Valida un RUT chileno con guion y dígito verificador. Devuelve el RUT normalizado. */
    public static String validarRut(String rut) throws ValidacionException {
        String limpio = validarTexto(rut, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException("El RUT debe escribirse con guion y sin puntos, por ejemplo 12345678-5.");
        }
        String[] partes = limpio.split("-");
        char esperado = calcularDigitoVerificador(Integer.parseInt(partes[0]));
        if (esperado != partes[1].charAt(0)) {
            throw new ValidacionException("El dígito verificador del RUT " + limpio + " no es válido.");
        }
        return limpio;
    }

    /** Algoritmo módulo 11 para calcular el dígito verificador de un RUT. */
    public static char calcularDigitoVerificador(int numero) {
        int suma = 0;
        int multiplicador = 2;
        while (numero > 0) {
            suma += (numero % 10) * multiplicador;
            numero /= 10;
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

    public static String validarTelefono(String telefono) throws ValidacionException {
        String limpio = validarTexto(telefono, "teléfono").replace(" ", "");
        return validarFormato(limpio, PATRON_TELEFONO, "teléfono", "9 dígitos numéricos, por ejemplo 912345678");
    }

    public static String validarCorreo(String correo) throws ValidacionException {
        String texto = validarTexto(correo, "correo electrónico", 6, 100);
        return validarFormato(texto.toLowerCase(), PATRON_CORREO, "correo electrónico", "nombre@dominio.cl");
    }
}
