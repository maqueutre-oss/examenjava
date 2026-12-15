package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.util.Validador;

import java.util.Objects;
import java.util.regex.Pattern;

public abstract class Pedido implements Etiquetable {

    public static final Pattern FORMATO_CODIGO = Pattern.compile("^CAF-\\d{4}$");
    public static final int VARIEDAD_MIN = 3;
    public static final int VARIEDAD_MAX = 60;
    public static final int INTENSIDAD_MIN = 1;
    public static final int INTENSIDAD_MAX = 10;

    private final String codigo;
    private String variedad;
    private String origen;
    private int intensidad;
    private String estado;
    private Cliente cliente;

    protected Pedido(String codigo, String variedad, String origen, int intensidad, Cliente cliente) {
        this(codigo, variedad, origen, intensidad, CatalogoCafe.ESTADO_RECIBIDO, cliente);
    }

    protected Pedido(String codigo, String variedad, String origen, int intensidad, String estado, Cliente cliente) {
        String codigoNormalizado = Validador.validarTexto(codigo, "codigo").toUpperCase();
        this.codigo = Validador.validarFormato(codigoNormalizado, FORMATO_CODIGO, "codigo",
                "CAF- seguido de 4 digitos, por ejemplo CAF-1001");
        setVariedad(variedad);
        setOrigen(origen);
        setIntensidad(intensidad);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularPrecioTotal();

    public abstract String getTipo();

    public abstract String getDetalle();

    protected String encabezadoEtiqueta() {
        return String.format("%s | %s | %s (%s) | Intensidad %d/10",
                codigo, getTipo().toUpperCase(), variedad, origen, intensidad);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getVariedad() {
        return variedad;
    }

    public void setVariedad(String variedad) {
        this.variedad = Validador.validarTexto(variedad, "nombre de variedad", VARIEDAD_MIN, VARIEDAD_MAX);
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = Validador.validarOpcion(origen, CatalogoCafe.ORIGENES, "origen");
    }

    public int getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(int intensidad) {
        this.intensidad = Validador.validarRango(intensidad, INTENSIDAD_MIN, INTENSIDAD_MAX, "intensidad");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = Validador.validarOpcion(estado, CatalogoCafe.ESTADOS, "estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = Validador.validarSeleccion(cliente, "cliente");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pedido)) {
            return false;
        }
        Pedido otro = (Pedido) o;
        return codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + variedad;
    }
}
