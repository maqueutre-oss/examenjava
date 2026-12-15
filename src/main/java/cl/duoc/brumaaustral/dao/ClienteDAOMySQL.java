package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_LISTAR =
            "SELECT id_cliente, rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";
    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT id_cliente, rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(mapearCliente(resultado));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron listar los clientes: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Hay un cliente con datos invalidos en la base de datos: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {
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
            throw new IllegalStateException("No se pudo buscar el cliente " + rut + ": " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("El cliente " + rut + " tiene datos invalidos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getCorreo());

            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new IllegalStateException("No se registro el cliente (filas afectadas: " + filas + ").");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el cliente " + cliente.getRut() + ": " + e.getMessage(), e);
        }
    }

    private Cliente mapearCliente(ResultSet resultado) throws SQLException {
        return new Cliente(
                resultado.getInt("id_cliente"),
                resultado.getString("rut"),
                resultado.getString("nombre_completo"),
                resultado.getString("telefono"),
                resultado.getString("correo"));
    }
}
