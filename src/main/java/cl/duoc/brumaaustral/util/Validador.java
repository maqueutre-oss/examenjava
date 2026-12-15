package cl.duoc.brumaaustral.util;

import java.util.List;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    public static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor.trim();
    }

    public static String validarTexto(String valor, String campo, int minimo, int maximo) {
        String texto = validarTexto(valor, campo);
        if (texto.length() < minimo || texto.length() > maximo) {
            throw new IllegalArgumentException(String.format(
                    "El campo \"%s\" debe tener entre %d y %d caracteres (tiene %d).",
                    campo, minimo, maximo, texto.length()));
        }
        return texto;
    }

    public static int validarRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(String.format(
                    "El campo \"%s\" debe estar entre %d y %d (se ingreso %d).",
                    campo, minimo, maximo, valor));
        }
        return valor;
    }

    public static int validarRango(String texto, int minimo, int maximo, String campo) {
        String limpio = validarTexto(texto, campo).replace(".", "");
        int valor;
        try {
            valor = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" debe ser un numero entero (se ingreso \"" + texto.trim() + "\").");
        }
        return validarRango(valor, minimo, maximo, campo);
    }

    public static String validarFormato(String valor, Pattern patron, String campo, String formatoEsperado) {
        String texto = validarTexto(valor, campo);
        if (!patron.matcher(texto).matches()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" no tiene un formato valido. Formato esperado: " + formatoEsperado + ".");
        }
        return texto;
    }

    public static <T> T validarSeleccion(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("Debe seleccionar una opcion en \"" + campo + "\".");
        }
        return valor;
    }

    public static String validarOpcion(String valor, List<String> opcionesValidas, String campo) {
        String texto = validarTexto(valor, campo);
        for (String opcion : opcionesValidas) {
            if (opcion.equalsIgnoreCase(texto)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("El valor \"" + texto + "\" no es valido para \"" + campo + "\".");
    }

    public static String validarRut(String rut) {
        String limpio = validarTexto(rut, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El RUT debe escribirse con guion y sin puntos, por ejemplo 12345678-5.");
        }
        String[] partes = limpio.split("-");
        char esperado = calcularDigitoVerificador(Integer.parseInt(partes[0]));
        if (esperado != partes[1].charAt(0)) {
            throw new IllegalArgumentException("El digito verificador del RUT " + limpio + " no es valido.");
        }
        return limpio;
    }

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

    public static String validarTelefono(String telefono) {
        String limpio = validarTexto(telefono, "telefono").replace(" ", "");
        return validarFormato(limpio, PATRON_TELEFONO, "telefono", "9 digitos numericos, por ejemplo 912345678");
    }

    public static String validarCorreo(String correo) {
        String texto = validarTexto(correo, "correo electronico", 6, 100);
        return validarFormato(texto.toLowerCase(), PATRON_CORREO, "correo electronico", "nombre@dominio.cl");
    }
}
