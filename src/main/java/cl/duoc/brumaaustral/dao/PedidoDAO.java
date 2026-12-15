package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.model.Pedido;

import java.util.List;

/**
 * Contrato de acceso a datos de pedidos (CRUD completo).
 */
public interface PedidoDAO {

    List<Pedido> listarTodos() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
