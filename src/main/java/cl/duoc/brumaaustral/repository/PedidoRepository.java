package cl.duoc.brumaaustral.repository;

import cl.duoc.brumaaustral.dao.ClienteDAO;
import cl.duoc.brumaaustral.dao.PedidoDAO;
import cl.duoc.brumaaustral.exception.LimitePedidosException;
import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.EstadoPedido;
import cl.duoc.brumaaustral.model.Pedido;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository: centraliza las operaciones sobre pedidos y clientes.
 * Trabaja solo con las interfaces DAO (no conoce MySQL) y mantiene las
 * colecciones en memoria sincronizadas con la base de datos.
 * Los controladores solo interactúan con esta clase.
 */
public class PedidoRepository {

    /** Regla R2: máximo de pedidos que puede tener un mismo cliente. */
    public static final int LIMITE_PEDIDOS_POR_CLIENTE = 5;

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    /** LinkedHashMap: búsqueda rápida por código (único) manteniendo el orden de carga. */
    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public PedidoRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    /** Carga clientes y pedidos desde la base de datos y los vincula entre sí. */
    public void cargarDatos() throws PersistenciaException {
        List<Cliente> clientesBD = clienteDAO.listarTodos();
        List<Pedido> pedidosBD = pedidoDAO.listarTodos();

        clientes.clear();
        clientes.addAll(clientesBD);
        Map<Integer, Cliente> clientesPorId = new HashMap<>();
        for (Cliente cliente : clientes) {
            clientesPorId.put(cliente.getId(), cliente);
        }

        pedidos.clear();
        for (Pedido pedido : pedidosBD) {
            Cliente cliente = clientesPorId.get(pedido.getCliente().getId());
            if (cliente == null) {
                cliente = pedido.getCliente();
                clientes.add(cliente);
                clientesPorId.put(cliente.getId(), cliente);
            }
            try {
                pedido.setCliente(cliente);
            } catch (ValidacionException e) {
                throw new PersistenciaException("No se pudo asociar el pedido " + pedido.getCodigo() + " a su cliente.", e);
            }
            cliente.agregarPedido(pedido);
            pedidos.put(pedido.getCodigo(), pedido);
        }
    }

    // ------------------------------------------------------------------
    // Pedidos
    // ------------------------------------------------------------------

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidos.values());
    }

    public Optional<Pedido> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(pedidos.get(codigo.trim().toUpperCase()));
    }

    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String normalizado = codigo.trim().toUpperCase();
        return pedidos.containsKey(normalizado) || pedidoDAO.existeCodigo(normalizado);
    }

    public void registrarPedido(Pedido pedido) throws ValidacionException, PersistenciaException {
        if (existeCodigo(pedido.getCodigo())) {
            throw new ValidacionException("El código " + pedido.getCodigo()
                    + " ya está registrado. Ingrese un código distinto.");
        }
        if (pedido.getEstado() != EstadoPedido.RECIBIDO) {
            throw new ValidacionException("Todo pedido nuevo debe registrarse en estado " + EstadoPedido.RECIBIDO + ".");
        }
        validarLimitePorCliente(pedido.getCliente());

        pedidoDAO.insertar(pedido);
        pedidos.put(pedido.getCodigo(), pedido);
        pedido.getCliente().agregarPedido(pedido);
    }

    /**
     * Reemplaza un pedido existente por su versión editada (mismo código).
     * Si se cambió el cliente, se valida el límite R2 para el nuevo cliente.
     */
    public void actualizarPedido(Pedido actualizado) throws ValidacionException, PersistenciaException {
        Pedido anterior = pedidos.get(actualizado.getCodigo());
        if (anterior == null) {
            throw new ValidacionException("El pedido " + actualizado.getCodigo() + " no existe.");
        }
        boolean cambioDeCliente = !anterior.getCliente().equals(actualizado.getCliente());
        if (cambioDeCliente) {
            validarLimitePorCliente(actualizado.getCliente());
        }

        pedidoDAO.actualizar(actualizado);
        anterior.getCliente().quitarPedido(anterior);
        actualizado.getCliente().agregarPedido(actualizado);
        pedidos.put(actualizado.getCodigo(), actualizado);
    }

    public void eliminarPedido(Pedido pedido) throws PersistenciaException {
        pedidoDAO.eliminar(pedido.getCodigo());
        pedidos.remove(pedido.getCodigo());
        pedido.getCliente().quitarPedido(pedido);
    }

    /** Regla R2: rechaza el registro si el cliente ya alcanzó el máximo de pedidos. */
    private void validarLimitePorCliente(Cliente cliente) throws LimitePedidosException {
        if (cliente.getCantidadPedidos() >= LIMITE_PEDIDOS_POR_CLIENTE) {
            throw new LimitePedidosException(cliente.getNombreCompleto(), LIMITE_PEDIDOS_POR_CLIENTE);
        }
    }

    /** Propone el siguiente código libre (CAF-1001, CAF-1002, ...). */
    public String sugerirCodigo() {
        int mayor = 1000;
        for (String codigo : pedidos.keySet()) {
            int numero = Integer.parseInt(codigo.substring(4));
            if (numero > mayor) {
                mayor = numero;
            }
        }
        return mayor >= 9999 ? "" : String.format("CAF-%04d", mayor + 1);
    }

    public int getCantidadPedidos() {
        return pedidos.size();
    }

    /** Suma polimórfica: cada pedido calcula su precio con la regla de su tipo. */
    public int calcularTotalPedidos() {
        int total = 0;
        for (Pedido pedido : pedidos.values()) {
            total += pedido.calcularPrecioTotal();
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Clientes
    // ------------------------------------------------------------------

    public List<Cliente> listarClientes() {
        List<Cliente> copia = new ArrayList<>(clientes);
        copia.sort(Comparator.comparing(Cliente::getNombreCompleto, String.CASE_INSENSITIVE_ORDER));
        return copia;
    }

    public Cliente registrarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        boolean existeEnMemoria = clientes.stream().anyMatch(c -> c.getRut().equals(cliente.getRut()));
        if (existeEnMemoria || clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
        return cliente;
    }
}
