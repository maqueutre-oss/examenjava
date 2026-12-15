package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.util.Validador;

public class CafeMolido extends Pedido {

    public static final int BOLSAS_MIN = 1;
    public static final int BOLSAS_MAX = 20;
    public static final int PRECIO_POR_BOLSA = 8500;
    public static final int RECARGO_ESPRESSO = 1200;
    public static final int RECARGO_MOKA = 600;

    private int cantidadBolsas;
    private String molienda;

    public CafeMolido(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                      int cantidadBolsas, String molienda) {
        super(codigo, variedad, origen, intensidad, cliente);
        setCantidadBolsas(cantidadBolsas);
        setMolienda(molienda);
    }

    public CafeMolido(String codigo, String variedad, String origen, int intensidad, String estado,
                      Cliente cliente, int cantidadBolsas, String molienda) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setCantidadBolsas(cantidadBolsas);
        setMolienda(molienda);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorBolsa = 0;
        if (CatalogoCafe.MOLIENDA_ESPRESSO.equalsIgnoreCase(molienda)) {
            recargoPorBolsa = RECARGO_ESPRESSO;
        } else if (CatalogoCafe.MOLIENDA_MOKA.equalsIgnoreCase(molienda)) {
            recargoPorBolsa = RECARGO_MOKA;
        }
        return cantidadBolsas * (PRECIO_POR_BOLSA + recargoPorBolsa);
    }

    @Override
    public int calcularMinutosPreparacion() {
        int minutos = 8 + cantidadBolsas * 4;
        if (CatalogoCafe.MOLIENDA_ESPRESSO.equalsIgnoreCase(molienda)) {
            minutos += 6;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %d bolsa(s) de 250 g | Molienda %s",
                cantidadBolsas, molienda.toLowerCase());
    }

    @Override
    public String getTipo() {
        return CatalogoCafe.TIPO_MOLIDO;
    }

    @Override
    public String getDetalle() {
        return cantidadBolsas + " bolsa(s) · molienda " + molienda.toLowerCase();
    }

    public int getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(int cantidadBolsas) {
        this.cantidadBolsas = Validador.validarRango(cantidadBolsas, BOLSAS_MIN, BOLSAS_MAX, "cantidad de bolsas");
    }

    public String getMolienda() {
        return molienda;
    }

    public void setMolienda(String molienda) {
        this.molienda = Validador.validarOpcion(molienda, CatalogoCafe.TIPOS_MOLIENDA, "tipo de molienda");
    }
}
