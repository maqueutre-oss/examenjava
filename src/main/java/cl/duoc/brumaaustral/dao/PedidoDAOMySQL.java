package cl.duoc.brumaaustral.dao;

import cl.duoc.brumaaustral.model.CafeGrano;
import cl.duoc.brumaaustral.model.CafeMolido;
import cl.duoc.brumaaustral.model.Capsulas;
import cl.duoc.brumaaustral.model.CatalogoCafe;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoDAOMySQL implements PedidoDAO {

    private static final String SQL_LISTAR =
            "SELECT p.codigo, p.tipo, p.variedad, p.id_origen, p.intensidad, p.id_estado, "
            + "c.id_cliente, c.rut, c.nombre_completo, c.telefono, c.correo, "
            + "g.peso_gramos, g.nivel_tueste, m.cantidad_bolsas, m.tipo_molienda, k.cantidad_cajas, k.compatibilidad "
            + "FROM pedido p "
            + "INNER JOIN cliente c ON c.id_cliente = p.id_cliente "
            + "LEFT JOIN pedido_grano g ON g.codigo = p.codigo "
            + "LEFT JOIN pedido_molido m ON m.codigo = p.codigo "
            + "LEFT JOIN pedido_capsulas k ON k.codigo = p.codigo "
            + "ORDER BY p.codigo";

    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM pedido WHERE codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO pedido (codigo, tipo, variedad, id_origen, intensidad, id_estado, id_cliente) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_GRANO =
            "INSERT INTO pedido_grano (codigo, peso_gramos, nivel_tueste) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_MOLIDO =
            "INSERT INTO pedido_molido (codigo, cantidad_bolsas, tipo_molienda) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_CAPSULAS =
            "INSERT INTO pedido_capsulas (codigo, cantidad_cajas, compatibilidad) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE pedido SET tipo = ?, variedad = ?, id_origen = ?, intensidad = ?, id_estado = ?, id_cliente = ? "
            + "WHERE codigo = ?";

    private static final String[] SQL_BORRAR_DETALLES = {
            "DELETE FROM pedido_grano WHERE codigo = ?",
            "DELETE FROM pedido_molido WHERE codigo = ?",
            "DELETE FROM pedido_capsulas WHERE codigo = ?"
    };

    private static final String SQL_ELIMINAR = "DELETE FROM pedido WHERE codigo = ?";

    @Override
    public List<Pedido> listarTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        Map<Integer, Cliente> clientesLeidos = new HashMap<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                pedidos.add(mapearPedido(resultado, clientesLeidos));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron listar los pedidos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Hay un pedido con datos invalidos en la base de datos: " + e.getMessage(), e);
        }
        return pedidos;
    }

    @Override
    public boolean existeCodigo(String codigo) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_EXISTE)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo verificar el codigo " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Pedido pedido) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
                sentencia.setString(1, pedido.getCodigo());
                sentencia.setString(2, CatalogoCafe.codigoBDDesdeTipo(pedido.getTipo()));
                sentencia.setString(3, pedido.getVariedad());
                sentencia.setInt(4, CatalogoCafe.idDesdeOrigen(pedido.getOrigen()));
                sentencia.setInt(5, pedido.getIntensidad());
                sentencia.setInt(6, CatalogoCafe.idDesdeEstado(pedido.getEstado()));
                sentencia.setInt(7, pedido.getCliente().getId());
                verificarFilasAfectadas(sentencia.executeUpdate(), "registrar el pedido");
            }
            insertarDetalle(conexion, pedido);

            conexion.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(conexion);
            throw new IllegalStateException("No se pudo registrar el pedido " + pedido.getCodigo() + ": " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public void actualizar(Pedido pedido) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                sentencia.setString(1, CatalogoCafe.codigoBDDesdeTipo(pedido.getTipo()));
                sentencia.setString(2, pedido.getVariedad());
                sentencia.setInt(3, CatalogoCafe.idDesdeOrigen(pedido.getOrigen()));
                sentencia.setInt(4, pedido.getIntensidad());
                sentencia.setInt(5, CatalogoCafe.idDesdeEstado(pedido.getEstado()));
                sentencia.setInt(6, pedido.getCliente().getId());
                sentencia.setString(7, pedido.getCodigo());
                verificarFilasAfectadas(sentencia.executeUpdate(), "actualizar el pedido");
            }
            for (String sqlBorrar : SQL_BORRAR_DETALLES) {
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlBorrar)) {
                    sentencia.setString(1, pedido.getCodigo());
                    sentencia.executeUpdate();
                }
            }
            insertarDetalle(conexion, pedido);

            conexion.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(conexion);
            throw new IllegalStateException("No se pudo actualizar el pedido " + pedido.getCodigo() + ": " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setString(1, codigo);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No existe un pedido con codigo " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el pedido " + codigo + ": " + e.getMessage(), e);
        }
    }

    private void insertarDetalle(Connection conexion, Pedido pedido) throws SQLException {
        if (pedido instanceof CafeGrano grano) {
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_GRANO)) {
                sentencia.setString(1, grano.getCodigo());
                sentencia.setInt(2, grano.getPesoGramos());
                sentencia.setString(3, CatalogoCafe.codigoBDDesdeTueste(grano.getTueste()));
                verificarFilasAfectadas(sentencia.executeUpdate(), "guardar el detalle de cafe en grano");
            }
        } else if (pedido instanceof CafeMolido molido) {
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_MOLIDO)) {
                sentencia.setString(1, molido.getCodigo());
                sentencia.setInt(2, molido.getCantidadBolsas());
                sentencia.setString(3, CatalogoCafe.codigoBDDesdeMolienda(molido.getMolienda()));
                verificarFilasAfectadas(sentencia.executeUpdate(), "guardar el detalle de cafe molido");
            }
        } else if (pedido instanceof Capsulas capsulas) {
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_CAPSULAS)) {
                sentencia.setString(1, capsulas.getCodigo());
                sentencia.setInt(2, capsulas.getCantidadCajas());
                sentencia.setString(3, CatalogoCafe.codigoBDDesdeCompatibilidad(capsulas.getCompatibilidad()));
                verificarFilasAfectadas(sentencia.executeUpdate(), "guardar el detalle de capsulas");
            }
        } else {
            throw new SQLException("Tipo de pedido no soportado: " + pedido.getClass().getSimpleName());
        }
    }

    private Pedido mapearPedido(ResultSet resultado, Map<Integer, Cliente> clientesLeidos) throws SQLException {
        int idCliente = resultado.getInt("id_cliente");
        Cliente cliente = clientesLeidos.get(idCliente);
        if (cliente == null) {
            cliente = new Cliente(idCliente,
                    resultado.getString("rut"),
                    resultado.getString("nombre_completo"),
                    resultado.getString("telefono"),
                    resultado.getString("correo"));
            clientesLeidos.put(idCliente, cliente);
        }

        String codigo = resultado.getString("codigo");
        String variedad = resultado.getString("variedad");
        String origen = CatalogoCafe.origenDesdeId(resultado.getInt("id_origen"));
        int intensidad = resultado.getInt("intensidad");
        String estado = CatalogoCafe.estadoDesdeId(resultado.getInt("id_estado"));
        String tipoCodigo = resultado.getString("tipo");
        if (tipoCodigo == null) {
            throw new IllegalArgumentException("Al pedido " + codigo + " le falta el dato tipo.");
        }

        return switch (tipoCodigo.trim().toUpperCase()) {
            case CatalogoCafe.CODIGO_TIPO_GRANO -> new CafeGrano(codigo, variedad, origen, intensidad, estado, cliente,
                    resultado.getInt("peso_gramos"),
                    CatalogoCafe.tuesteDesdeCodigoBD(resultado.getString("nivel_tueste")));
            case CatalogoCafe.CODIGO_TIPO_MOLIDO -> new CafeMolido(codigo, variedad, origen, intensidad, estado, cliente,
                    resultado.getInt("cantidad_bolsas"),
                    CatalogoCafe.moliendaDesdeCodigoBD(resultado.getString("tipo_molienda")));
            case CatalogoCafe.CODIGO_TIPO_CAPSULAS -> new Capsulas(codigo, variedad, origen, intensidad, estado, cliente,
                    resultado.getInt("cantidad_cajas"),
                    CatalogoCafe.compatibilidadDesdeCodigoBD(resultado.getString("compatibilidad")));
            default -> throw new IllegalArgumentException("Tipo de pedido no valido: " + tipoCodigo);
        };
    }

    private void verificarFilasAfectadas(int filas, String operacion) throws SQLException {
        if (filas != 1) {
            throw new SQLException("No se pudo " + operacion + " (filas afectadas: " + filas + ").");
        }
    }
}
