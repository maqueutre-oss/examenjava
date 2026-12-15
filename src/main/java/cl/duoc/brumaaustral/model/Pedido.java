package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.util.Validador;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Elemento principal del negocio (C1): pedido de café.
 * Es abstracta porque no existe un "pedido genérico": siempre es de grano,
 * molido o cápsulas. Contiene los datos comunes a los tres tipos.
 */
public abstract class Pedido implements Etiquetable {

    /** Formato del código (C5): CAF- seguido de 4 dígitos. */
    public static final Pattern FORMATO_CODIGO = Pattern.compile("^CAF-\\d{4}$");
    public static final int VARIEDAD_MIN = 3;
    public static final int VARIEDAD_MAX = 60;
    public static final int INTENSIDAD_MIN = 1;
    public static final int INTENSIDAD_MAX = 10;

    /** El código es final: no puede modificarse una vez registrado. */
    private final String codigo;
    private String variedad;
    private Origen origen;
    private int intensidad;
    private EstadoPedido estado;
    private Cliente cliente;

    /** Constructor para un pedido nuevo: siempre parte en estado Recibido (C6). */
    protected Pedido(String codigo, String variedad, Origen origen, int intensidad, Cliente cliente)
            throws ValidacionException {
        this(codigo, variedad, origen, intensidad, EstadoPedido.RECIBIDO, cliente);
    }

    /** Constructor sobrecargado con estado, para pedidos leídos de la BD o editados. */
    protected Pedido(String codigo, String variedad, Origen origen, int intensidad, EstadoPedido estado, Cliente cliente)
            throws ValidacionException {
        String codigoNormalizado = Validador.validarTexto(codigo, "código").toUpperCase();
        this.codigo = Validador.validarFormato(codigoNormalizado, FORMATO_CODIGO, "código",
                "CAF- seguido de 4 dígitos, por ejemplo CAF-1001");
        setVariedad(variedad);
        setOrigen(origen);
        setIntensidad(intensidad);
        setEstado(estado);
        setCliente(cliente);
    }

    /** Valor calculado (C2): cada tipo de pedido lo calcula con su propia regla. */
    public abstract int calcularPrecioTotal();

    public abstract TipoPedido getTipo();

    /** Resumen de los datos propios del tipo, para mostrar en la tabla. */
    public abstract String getDetalle();

    /** Parte común de la etiqueta; cada subclase agrega sus datos propios. */
    protected String encabezadoEtiqueta() {
        return String.format("%s | %s | %s (%s) | Intensidad %d/10",
                codigo, getTipo().getNombre().toUpperCase(), variedad, origen, intensidad);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getVariedad() {
        return variedad;
    }

    public void setVariedad(String variedad) throws ValidacionException {
        this.variedad = Validador.validarTexto(variedad, "nombre de variedad", VARIEDAD_MIN, VARIEDAD_MAX);
    }

    public Origen getOrigen() {
        return origen;
    }

    public void setOrigen(Origen origen) throws ValidacionException {
        this.origen = Validador.validarSeleccion(origen, "origen");
    }

    public int getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(int intensidad) throws ValidacionException {
        this.intensidad = Validador.validarRango(intensidad, INTENSIDAD_MIN, INTENSIDAD_MAX, "intensidad");
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) throws ValidacionException {
        this.estado = Validador.validarSeleccion(estado, "estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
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
