package cl.duoc.brumaaustral.model;

/**
 * Tipos de pedido que maneja la tienda. Se usa en el formulario para elegir
 * el tipo y en la base de datos (columna pedido.tipo).
 */
public enum TipoPedido {
    GRANO("Café en grano"),
    MOLIDO("Café molido"),
    CAPSULAS("Cápsulas");

    private final String nombre;

    TipoPedido(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
