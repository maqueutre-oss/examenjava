package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    List<Cliente> listarTodos();

    Optional<Cliente> buscarPorRut(String rut);

    void insertar(Cliente cliente);
}
