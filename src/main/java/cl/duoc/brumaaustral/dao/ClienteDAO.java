package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos de clientes. No dice nada de MySQL:
 * la implementación concreta decide cómo se guardan los datos.
 */
public interface ClienteDAO {

    List<Cliente> listarTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    /** Inserta el cliente y le asigna el id generado por la base de datos. */
    void insertar(Cliente cliente) throws PersistenciaException;
}
