package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad relacionada (C4). Un cliente puede tener varios pedidos asociados
 * (relación uno a muchos), que se guardan en una lista tipada.
 */
public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private final List<Pedido> pedidos = new ArrayList<>();

    /** Constructor para un cliente nuevo (aún sin id de base de datos). */
    public Cliente(String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        this(0, rut, nombreCompleto, telefono, correo);
    }

    /** Constructor sobrecargado para un cliente leído desde la base de datos. */
    public Cliente(int id, String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    /** Lo asigna el DAO cuando la base de datos genera el id. */
    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionException {
        this.rut = Validador.validarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        this.nombreCompleto = Validador.validarTexto(nombreCompleto, "nombre completo", 3, 100);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.validarTelefono(telefono);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        this.correo = Validador.validarCorreo(correo);
    }

    /** Asocia un pedido al cliente. Si ya había uno con el mismo código, lo reemplaza. */
    public void agregarPedido(Pedido pedido) {
        pedidos.removeIf(p -> p.getCodigo().equals(pedido.getCodigo()));
        pedidos.add(pedido);
    }

    public void quitarPedido(Pedido pedido) {
        pedidos.removeIf(p -> p.getCodigo().equals(pedido.getCodigo()));
    }

    /** Devuelve los pedidos en una lista de solo lectura (encapsulamiento). */
    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public int getCantidadPedidos() {
        return pedidos.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente)) {
            return false;
        }
        Cliente otro = (Cliente) o;
        return Objects.equals(rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    /** Texto que se muestra en el ComboBox de clientes. */
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
