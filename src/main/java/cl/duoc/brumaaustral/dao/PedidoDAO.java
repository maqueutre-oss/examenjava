package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.model.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> listarTodos();

    boolean existeCodigo(String codigo);

    void insertar(Pedido pedido);

    void actualizar(Pedido pedido);

    void eliminar(String codigo);
}
