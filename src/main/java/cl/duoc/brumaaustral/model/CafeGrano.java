package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.util.Validador;

/**
 * Pedido de café en grano. Datos propios: peso en gramos y nivel de tueste.
 * Precio: $32 por gramo + $1.500 si el tueste es oscuro o $1.000 si es claro.
 */
public class CafeGrano extends Pedido {

    public static final int PESO_MIN = 250;
    public static final int PESO_MAX = 5000;
    public static final int PRECIO_POR_GRAMO = 32;
    public static final int RECARGO_TUESTE_OSCURO = 1500;
    public static final int RECARGO_TUESTE_CLARO = 1000;

    private int pesoGramos;
    private NivelTueste tueste;

    public CafeGrano(String codigo, String variedad, Origen origen, int intensidad, Cliente cliente,
                     int pesoGramos, NivelTueste tueste) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, cliente);
        setPesoGramos(pesoGramos);
        setTueste(tueste);
    }

    public CafeGrano(String codigo, String variedad, Origen origen, int intensidad, EstadoPedido estado,
                     Cliente cliente, int pesoGramos, NivelTueste tueste) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setPesoGramos(pesoGramos);
        setTueste(tueste);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargo = switch (tueste) {
            case OSCURO -> RECARGO_TUESTE_OSCURO;
            case CLARO -> RECARGO_TUESTE_CLARO;
            case MEDIO -> 0;
        };
        return pesoGramos * PRECIO_POR_GRAMO + recargo;
    }

    /** 10 minutos base + 2 por cada bloque de 250 g; el tueste oscuro suma 5 minutos de reposo. */
    @Override
    public int calcularMinutosPreparacion() {
        int bloques = (int) Math.ceil(pesoGramos / 250.0);
        int minutos = 10 + bloques * 2;
        if (tueste == NivelTueste.OSCURO) {
            minutos += 5;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %,d g en bolsa valvulada | Tueste %s",
                pesoGramos, tueste.toString().toLowerCase());
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.GRANO;
    }

    @Override
    public String getDetalle() {
        return pesoGramos + " g · tueste " + tueste.toString().toLowerCase();
    }

    public int getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(int pesoGramos) throws ValidacionException {
        this.pesoGramos = Validador.validarRango(pesoGramos, PESO_MIN, PESO_MAX, "peso en gramos");
    }

    public NivelTueste getTueste() {
        return tueste;
    }

    public void setTueste(NivelTueste tueste) throws ValidacionException {
        this.tueste = Validador.validarSeleccion(tueste, "nivel de tueste");
    }
}
