package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.util.Validador;

public class Capsulas extends Pedido {

    public static final int CAJAS_MIN = 1;
    public static final int CAJAS_MAX = 15;
    public static final int PRECIO_POR_CAJA = 6200;
    public static final int RECARGO_COMPOSTABLE_PRO = 1800;
    public static final int RECARGO_DOLCE_GUSTO = 900;

    private int cantidadCajas;
    private String compatibilidad;

    public Capsulas(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                    int cantidadCajas, String compatibilidad) {
        super(codigo, variedad, origen, intensidad, cliente);
        setCantidadCajas(cantidadCajas);
        setCompatibilidad(compatibilidad);
    }

    public Capsulas(String codigo, String variedad, String origen, int intensidad, String estado,
                    Cliente cliente, int cantidadCajas, String compatibilidad) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setCantidadCajas(cantidadCajas);
        setCompatibilidad(compatibilidad);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorCaja = 0;
        if (CatalogoCafe.COMPAT_COMPOSTABLE_PRO.equalsIgnoreCase(compatibilidad)) {
            recargoPorCaja = RECARGO_COMPOSTABLE_PRO;
        } else if (CatalogoCafe.COMPAT_DOLCE_GUSTO.equalsIgnoreCase(compatibilidad)) {
            recargoPorCaja = RECARGO_DOLCE_GUSTO;
        }
        return cantidadCajas * (PRECIO_POR_CAJA + recargoPorCaja);
    }

    @Override
    public int calcularMinutosPreparacion() {
        return 5 + cantidadCajas * 2;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %d caja(s) x 10 capsulas | Compatible con %s",
                cantidadCajas, compatibilidad);
    }

    @Override
    public String getTipo() {
        return CatalogoCafe.TIPO_CAPSULAS;
    }

    @Override
    public String getDetalle() {
        return cantidadCajas + " caja(s) · " + compatibilidad;
    }

    public int getCantidadCajas() {
        return cantidadCajas;
    }

    public void setCantidadCajas(int cantidadCajas) {
        this.cantidadCajas = Validador.validarRango(cantidadCajas, CAJAS_MIN, CAJAS_MAX, "cantidad de cajas");
    }

    public String getCompatibilidad() {
        return compatibilidad;
    }

    public void setCompatibilidad(String compatibilidad) {
        this.compatibilidad = Validador.validarOpcion(compatibilidad, CatalogoCafe.COMPATIBILIDADES, "compatibilidad");
    }
}
