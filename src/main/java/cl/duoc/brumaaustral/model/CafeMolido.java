package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.util.Validador;

/**
 * Pedido de café molido. Datos propios: cantidad de bolsas de 250 g y tipo de molienda.
 * Precio: $8.500 por bolsa + $1.200 por bolsa si es espresso o $600 por bolsa si es moka.
 */
public class CafeMolido extends Pedido {

    public static final int BOLSAS_MIN = 1;
    public static final int BOLSAS_MAX = 20;
    public static final int PRECIO_POR_BOLSA = 8500;
    public static final int RECARGO_ESPRESSO = 1200;
    public static final int RECARGO_MOKA = 600;

    private int cantidadBolsas;
    private TipoMolienda molienda;

    public CafeMolido(String codigo, String variedad, Origen origen, int intensidad, Cliente cliente,
                      int cantidadBolsas, TipoMolienda molienda) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, cliente);
        setCantidadBolsas(cantidadBolsas);
        setMolienda(molienda);
    }

    public CafeMolido(String codigo, String variedad, Origen origen, int intensidad, EstadoPedido estado,
                      Cliente cliente, int cantidadBolsas, TipoMolienda molienda) throws ValidacionException {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setCantidadBolsas(cantidadBolsas);
        setMolienda(molienda);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorBolsa = switch (molienda) {
            case ESPRESSO -> RECARGO_ESPRESSO;
            case MOKA -> RECARGO_MOKA;
            case FILTRADO, PRENSA_FRANCESA -> 0;
        };
        return cantidadBolsas * (PRECIO_POR_BOLSA + recargoPorBolsa);
    }

    /** 8 minutos base + 4 por bolsa; la molienda espresso (más fina) suma 6 minutos. */
    @Override
    public int calcularMinutosPreparacion() {
        int minutos = 8 + cantidadBolsas * 4;
        if (molienda == TipoMolienda.ESPRESSO) {
            minutos += 6;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %d bolsa(s) de 250 g | Molienda %s",
                cantidadBolsas, molienda.toString().toLowerCase());
    }

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.MOLIDO;
    }

    @Override
    public String getDetalle() {
        return cantidadBolsas + " bolsa(s) · molienda " + molienda.toString().toLowerCase();
    }

    public int getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(int cantidadBolsas) throws ValidacionException {
        this.cantidadBolsas = Validador.validarRango(cantidadBolsas, BOLSAS_MIN, BOLSAS_MAX, "cantidad de bolsas");
    }

    public TipoMolienda getMolienda() {
        return molienda;
    }

    public void setMolienda(TipoMolienda molienda) throws ValidacionException {
        this.molienda = Validador.validarSeleccion(molienda, "tipo de molienda");
    }
}
