package cl.duoc.brumaaustral.exception;

/**
 * Regla de negocio R2: un cliente puede tener como máximo una cantidad
 * determinada de pedidos. Se lanza cuando un registro supera ese límite.
 */
public class LimitePedidosException extends ValidacionException {

    private final int limite;

    public LimitePedidosException(String nombreCliente, int limite) {
        super("El cliente " + nombreCliente + " ya tiene " + limite
                + " pedidos registrados, que es el máximo permitido por cliente. "
                + "No se puede asociar otro pedido a este cliente.");
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}
