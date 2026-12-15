package cl.duoc.brumaaustral.model;

/**
 * Estados posibles de un pedido (lista cerrada, C6).
 * El orden de declaración es el orden del flujo: Recibido -> En preparación -> Listo -> Entregado.
 * El id coincide con la tabla estado_pedido de la base de datos.
 */
public enum EstadoPedido {
    RECIBIDO(1, "Recibido"),
    EN_PREPARACION(2, "En preparación"),
    LISTO(3, "Listo"),
    ENTREGADO(4, "Entregado");

    private final int id;
    private final String nombre;

    EstadoPedido(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    /** Busca el estado correspondiente al id guardado en la base de datos. */
    public static EstadoPedido desdeId(int id) {
        for (EstadoPedido estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("No existe un estado con id " + id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
