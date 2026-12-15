package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.util.Validador;

/**
 * Pedido de cápsulas. Datos propios: cantidad de cajas de 10 unidades y compatibilidad.
 * Precio: $6.200 por caja + $1.800 por caja si es Compostable Pro o $900 por caja si es Dolce Gusto.
 */
public class Capsulas extends Pedido {

    public static final int CAJAS_MIN = 1;
    public static final int CAJAS_MAX = 15;
    public static final int PRECIO_POR_CAJA = 6200;
    public static final int RECARGO_COMPOSTABLE_PRO = 1800;
    public static final int RECARGO_DOLCE_GUSTO = 900;

    private int cantidadCajas;
    private Compatibilidad compatibilidad;

    public Capsulas(String codigo, String variedad, Origen origen, int intensidad, Cliente cliente,
                    int cantidadCajas, Compatibilidad compatibilidad) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, cliente);
        setCantidadCajas(cantidadCajas);
        setCompatibilidad(compatibilidad);
    }

    public Capsulas(String codigo, String variedad, Origen origen, int intensidad, EstadoPedido estado,
                    Cliente cliente, int cantidadCajas, Compatibilidad compatibilidad) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setCantidadCajas(cantidadCajas);
        setCompatibilidad(compatibilidad);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorCaja = switch (compatibilidad) {
            case COMPOSTABLE_PRO -> RECARGO_COMPOSTABLE_PRO;
            case DOLCE_GUSTO -> RECARGO_DOLCE_GUSTO;
            case NESPRESSO -> 0;
        };
        return cantidadCajas * (PRECIO_POR_CAJA + recargoPorCaja);
    }

    /** 5 minutos base + 2 por caja (las cápsulas ya vienen selladas, solo se arman las cajas). */
    @Override
    public int calcularMinutosPreparacion() {
        return 5 + cantidadCajas * 2;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %d caja(s) x 10 cápsulas | Compatible con %s",
                cantidadCajas, compatibilidad);
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.CAPSULAS;
    }

    @Override
    public String getDetalle() {
        return cantidadCajas + " caja(s) · " + compatibilidad;
    }

    public int getCantidadCajas() {
        return cantidadCajas;
    }

    public void setCantidadCajas(int cantidadCajas) throws ValidacionException {
        this.cantidadCajas = Validador.validarRango(cantidadCajas, CAJAS_MIN, CAJAS_MAX, "cantidad de cajas");
    }

    public Compatibilidad getCompatibilidad() {
        return compatibilidad;
    }

    public void setCompatibilidad(Compatibilidad compatibilidad) throws ValidacionException {
        this.compatibilidad = Validador.validarSeleccion(compatibilidad, "compatibilidad");
    }
}
