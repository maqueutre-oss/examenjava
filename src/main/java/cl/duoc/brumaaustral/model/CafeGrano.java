package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.util.Validador;

public class CafeGrano extends Pedido {

    public static final int PESO_MIN = 250;
    public static final int PESO_MAX = 5000;
    public static final int PRECIO_POR_GRAMO = 32;
    public static final int RECARGO_TUESTE_OSCURO = 1500;
    public static final int RECARGO_TUESTE_CLARO = 1000;

    private int pesoGramos;
    private String tueste;

    public CafeGrano(String codigo, String variedad, String origen, int intensidad, Cliente cliente,
                     int pesoGramos, String tueste) {
        super(codigo, variedad, origen, intensidad, cliente);
        setPesoGramos(pesoGramos);
        setTueste(tueste);
    }

    public CafeGrano(String codigo, String variedad, String origen, int intensidad, String estado,
                     Cliente cliente, int pesoGramos, String tueste) {
        super(codigo, variedad, origen, intensidad, estado, cliente);
        setPesoGramos(pesoGramos);
        setTueste(tueste);
    }

    @Override
    public int calcularPrecioTotal() {
        int recargo = 0;
        if (CatalogoCafe.TUESTE_OSCURO.equalsIgnoreCase(tueste)) {
            recargo = RECARGO_TUESTE_OSCURO;
        } else if (CatalogoCafe.TUESTE_CLARO.equalsIgnoreCase(tueste)) {
            recargo = RECARGO_TUESTE_CLARO;
        }
        return pesoGramos * PRECIO_POR_GRAMO + recargo;
    }

    @Override
    public int calcularMinutosPreparacion() {
        int bloques = (int) Math.ceil(pesoGramos / 250.0);
        int minutos = 10 + bloques * 2;
        if (CatalogoCafe.TUESTE_OSCURO.equalsIgnoreCase(tueste)) {
            minutos += 5;
        }
        return minutos;
    }

    @Override
    public String generarEtiqueta() {
        return encabezadoEtiqueta() + String.format(" | %,d g en bolsa valvulada | Tueste %s",
                pesoGramos, tueste.toLowerCase());
    }

    @Override
    public String getTipo() {
        return CatalogoCafe.TIPO_GRANO;
    }

    @Override
    public String getDetalle() {
        return pesoGramos + " g · tueste " + tueste.toLowerCase();
    }

    public int getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(int pesoGramos) {
        this.pesoGramos = Validador.validarRango(pesoGramos, PESO_MIN, PESO_MAX, "peso en gramos");
    }

    public String getTueste() {
        return tueste;
    }

    public void setTueste(String tueste) {
        this.tueste = Validador.validarOpcion(tueste, CatalogoCafe.NIVELES_TUESTE, "nivel de tueste");
    }
}
