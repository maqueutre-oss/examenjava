package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación concreta del DAO de clientes con MySQL.
 * Todas las sentencias son parametrizadas (PreparedStatement).
 */
public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_LISTAR =
            "SELECT id_cliente, rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";
    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT id_cliente, rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(mapearCliente(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron listar los clientes: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un cliente con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_RUT)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearCliente(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente " + rut + ": " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("El cliente " + rut + " tiene datos inválidos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getCorreo());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se registró el cliente (filas afectadas: " + filas + ").");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente " + cliente.getRut() + ": " + e.getMessage(), e);
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Cliente. */
    private Cliente mapearCliente(ResultSet resultado) throws SQLException, ValidacionException {
        return new Cliente(
                resultado.getInt("id_cliente"),
                resultado.getString("rut"),
                resultado.getString("nombre_completo"),
                resultado.getString("telefono"),
                resultado.getString("correo"));
    }
}
