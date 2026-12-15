package cl.duoc.brumaaustral.model;

import java.util.List;

public final class CatalogoCafe {

    public static final String TIPO_GRANO = "Cafe en grano";
    public static final String TIPO_MOLIDO = "Cafe molido";
    public static final String TIPO_CAPSULAS = "Capsulas";

    public static final String CODIGO_TIPO_GRANO = "GRANO";
    public static final String CODIGO_TIPO_MOLIDO = "MOLIDO";
    public static final String CODIGO_TIPO_CAPSULAS = "CAPSULAS";

    public static final String ESTADO_RECIBIDO = "Recibido";
    public static final String ESTADO_EN_PREPARACION = "En preparacion";
    public static final String ESTADO_LISTO = "Listo";
    public static final String ESTADO_ENTREGADO = "Entregado";

    public static final String TUESTE_CLARO = "Claro";
    public static final String TUESTE_MEDIO = "Medio";
    public static final String TUESTE_OSCURO = "Oscuro";

    public static final String MOLIENDA_ESPRESSO = "Espresso";
    public static final String MOLIENDA_FILTRADO = "Filtrado";
    public static final String MOLIENDA_PRENSA_FRANCESA = "Prensa francesa";
    public static final String MOLIENDA_MOKA = "Moka";

    public static final String COMPAT_NESPRESSO = "Nespresso";
    public static final String COMPAT_DOLCE_GUSTO = "Dolce Gusto";
    public static final String COMPAT_COMPOSTABLE_PRO = "Compostable Pro";

    public static final List<String> ORIGENES = List.of(
            "Colombia", "Brasil", "Etiopia", "Peru", "Guatemala"
    );

    public static final List<String> ESTADOS = List.of(
            ESTADO_RECIBIDO, ESTADO_EN_PREPARACION, ESTADO_LISTO, ESTADO_ENTREGADO
    );

    public static final List<String> TIPOS_PEDIDO = List.of(
            TIPO_GRANO, TIPO_MOLIDO, TIPO_CAPSULAS
    );

    public static final List<String> NIVELES_TUESTE = List.of(
            TUESTE_CLARO, TUESTE_MEDIO, TUESTE_OSCURO
    );

    public static final List<String> TIPOS_MOLIENDA = List.of(
            MOLIENDA_ESPRESSO, MOLIENDA_FILTRADO, MOLIENDA_PRENSA_FRANCESA, MOLIENDA_MOKA
    );

    public static final List<String> COMPATIBILIDADES = List.of(
            COMPAT_NESPRESSO, COMPAT_DOLCE_GUSTO, COMPAT_COMPOSTABLE_PRO
    );

    private CatalogoCafe() {
    }

    public static String origenDesdeId(int id) {
        return switch (id) {
            case 1 -> "Colombia";
            case 2 -> "Brasil";
            case 3 -> "Etiopia";
            case 4 -> "Peru";
            case 5 -> "Guatemala";
            default -> throw new IllegalArgumentException("No existe un origen con id " + id);
        };
    }

    public static int idDesdeOrigen(String origen) {
        String limpio = origen == null ? "" : origen.trim().toLowerCase();
        return switch (limpio) {
            case "colombia" -> 1;
            case "brasil" -> 2;
            case "etiopia", "etiopía" -> 3;
            case "peru", "perú" -> 4;
            case "guatemala" -> 5;
            default -> throw new IllegalArgumentException("No existe un id para el origen " + origen);
        };
    }

    public static String estadoDesdeId(int id) {
        return switch (id) {
            case 1 -> ESTADO_RECIBIDO;
            case 2 -> ESTADO_EN_PREPARACION;
            case 3 -> ESTADO_LISTO;
            case 4 -> ESTADO_ENTREGADO;
            default -> throw new IllegalArgumentException("No existe un estado con id " + id);
        };
    }

    public static int idDesdeEstado(String estado) {
        String limpio = estado == null ? "" : estado.trim().toLowerCase();
        return switch (limpio) {
            case "recibido" -> 1;
            case "en preparacion", "en preparación" -> 2;
            case "listo" -> 3;
            case "entregado" -> 4;
            default -> throw new IllegalArgumentException("No existe un id para el estado " + estado);
        };
    }

    public static String tipoDesdeCodigoBD(String codigoBd) {
        String limpio = codigoBd == null ? "" : codigoBd.trim().toUpperCase();
        return switch (limpio) {
            case CODIGO_TIPO_GRANO -> TIPO_GRANO;
            case CODIGO_TIPO_MOLIDO -> TIPO_MOLIDO;
            case CODIGO_TIPO_CAPSULAS -> TIPO_CAPSULAS;
            default -> throw new IllegalArgumentException("Tipo de pedido no valido en BD: " + codigoBd);
        };
    }

    public static String codigoBDDesdeTipo(String tipo) {
        String limpio = tipo == null ? "" : tipo.trim().toLowerCase();
        return switch (limpio) {
            case "cafe en grano", "café en grano", "grano" -> CODIGO_TIPO_GRANO;
            case "cafe molido", "café molido", "molido" -> CODIGO_TIPO_MOLIDO;
            case "capsulas", "cápsulas" -> CODIGO_TIPO_CAPSULAS;
            default -> throw new IllegalArgumentException("Tipo de pedido no valido: " + tipo);
        };
    }

    public static String tuesteDesdeCodigoBD(String valor) {
        String limpio = valor == null ? "" : valor.trim().toUpperCase();
        return switch (limpio) {
            case "CLARO" -> TUESTE_CLARO;
            case "MEDIO" -> TUESTE_MEDIO;
            case "OSCURO" -> TUESTE_OSCURO;
            default -> throw new IllegalArgumentException("Nivel de tueste no valido: " + valor);
        };
    }

    public static String codigoBDDesdeTueste(String tueste) {
        String limpio = tueste == null ? "" : tueste.trim().toLowerCase();
        return switch (limpio) {
            case "claro" -> "CLARO";
            case "medio" -> "MEDIO";
            case "oscuro" -> "OSCURO";
            default -> throw new IllegalArgumentException("Nivel de tueste no valido: " + tueste);
        };
    }

    public static String moliendaDesdeCodigoBD(String valor) {
        String limpio = valor == null ? "" : valor.trim().toUpperCase();
        return switch (limpio) {
            case "ESPRESSO" -> MOLIENDA_ESPRESSO;
            case "FILTRADO" -> MOLIENDA_FILTRADO;
            case "PRENSA_FRANCESA" -> MOLIENDA_PRENSA_FRANCESA;
            case "MOKA" -> MOLIENDA_MOKA;
            default -> throw new IllegalArgumentException("Tipo de molienda no valido: " + valor);
        };
    }

    public static String codigoBDDesdeMolienda(String molienda) {
        String limpio = molienda == null ? "" : molienda.trim().toLowerCase();
        return switch (limpio) {
            case "espresso" -> "ESPRESSO";
            case "filtrado" -> "FILTRADO";
            case "prensa francesa", "prensa_francesa" -> "PRENSA_FRANCESA";
            case "moka" -> "MOKA";
            default -> throw new IllegalArgumentException("Tipo de molienda no valido: " + molienda);
        };
    }

    public static String compatibilidadDesdeCodigoBD(String valor) {
        String limpio = valor == null ? "" : valor.trim().toUpperCase();
        return switch (limpio) {
            case "NESPRESSO" -> COMPAT_NESPRESSO;
            case "DOLCE_GUSTO" -> COMPAT_DOLCE_GUSTO;
            case "COMPOSTABLE_PRO" -> COMPAT_COMPOSTABLE_PRO;
            default -> throw new IllegalArgumentException("Compatibilidad no valida: " + valor);
        };
    }

    public static String codigoBDDesdeCompatibilidad(String compat) {
        String limpio = compat == null ? "" : compat.trim().toLowerCase();
        return switch (limpio) {
            case "nespresso" -> "NESPRESSO";
            case "dolce gusto", "dolce_gusto" -> "DOLCE_GUSTO";
            case "compostable pro", "compostable_pro" -> "COMPOSTABLE_PRO";
            default -> throw new IllegalArgumentException("Compatibilidad no valida: " + compat);
        };
    }
}
