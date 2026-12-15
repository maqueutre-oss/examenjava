package cl.duoc.brumaaustral.model;

import cl.duoc.brumaaustral.util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private final List<Pedido> pedidos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        this(0, rut, nombreCompleto, telefono, correo);
    }

    public Cliente(int id, String rut, String nombreCompleto, String telefono, String correo) {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validador.validarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validador.validarTexto(nombreCompleto, "nombre completo", 3, 100);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.validarTelefono(telefono);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validador.validarCorreo(correo);
    }

    public void agregarPedido(Pedido pedido) {
        pedidos.removeIf(p -> p.getCodigo().equals(pedido.getCodigo()));
        pedidos.add(pedido);
    }

    public void quitarPedido(Pedido pedido) {
        pedidos.removeIf(p -> p.getCodigo().equals(pedido.getCodigo()));
    }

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

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
