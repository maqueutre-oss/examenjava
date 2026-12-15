package cl.duoc.brumaaustral.repository;

import cl.duoc.brumaaustral.dao.ClienteDAO;
import cl.duoc.brumaaustral.dao.PedidoDAO;
import cl.duoc.brumaaustral.model.CatalogoCafe;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PedidoRepository {

    public static final int LIMITE_PEDIDOS_POR_CLIENTE = 5;

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public PedidoRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    public void cargarDatos() {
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
            pedido.setCliente(cliente);
            cliente.agregarPedido(pedido);
            pedidos.put(pedido.getCodigo(), pedido);
        }
    }

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidos.values());
    }

    public Optional<Pedido> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(pedidos.get(codigo.trim().toUpperCase()));
    }

    public boolean existeCodigo(String codigo) {
        String normalizado = codigo.trim().toUpperCase();
        return pedidos.containsKey(normalizado) || pedidoDAO.existeCodigo(normalizado);
    }

    public void registrarPedido(Pedido pedido) {
        if (existeCodigo(pedido.getCodigo())) {
            throw new IllegalArgumentException("El codigo " + pedido.getCodigo()
                    + " ya esta registrado. Ingrese un codigo distinto.");
        }
        if (!CatalogoCafe.ESTADO_RECIBIDO.equalsIgnoreCase(pedido.getEstado())) {
            throw new IllegalArgumentException("Todo pedido nuevo debe registrarse en estado " + CatalogoCafe.ESTADO_RECIBIDO + ".");
        }
        validarLimitePorCliente(pedido.getCliente());

        pedidoDAO.insertar(pedido);
        pedidos.put(pedido.getCodigo(), pedido);
        pedido.getCliente().agregarPedido(pedido);
    }

    public void actualizarPedido(Pedido actualizado) {
        Pedido anterior = pedidos.get(actualizado.getCodigo());
        if (anterior == null) {
            throw new IllegalArgumentException("El pedido " + actualizado.getCodigo() + " no existe.");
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

    public void eliminarPedido(Pedido pedido) {
        pedidoDAO.eliminar(pedido.getCodigo());
        pedidos.remove(pedido.getCodigo());
        pedido.getCliente().quitarPedido(pedido);
    }

    private void validarLimitePorCliente(Cliente cliente) {
        if (cliente.getCantidadPedidos() >= LIMITE_PEDIDOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + cliente.getNombreCompleto()
                    + " ya tiene " + LIMITE_PEDIDOS_POR_CLIENTE
                    + " pedidos registrados, que es el maximo permitido por cliente. "
                    + "No se puede asociar otro pedido a este cliente.");
        }
    }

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

    public int calcularTotalPedidos() {
        int total = 0;
        for (Pedido pedido : pedidos.values()) {
            total += pedido.calcularPrecioTotal();
        }
        return total;
    }

    public List<Cliente> listarClientes() {
        List<Cliente> copia = new ArrayList<>(clientes);
        copia.sort(Comparator.comparing(Cliente::getNombreCompleto, String.CASE_INSENSITIVE_ORDER));
        return copia;
    }

    public Cliente registrarCliente(Cliente cliente) {
        boolean existeEnMemoria = clientes.stream().anyMatch(c -> c.getRut().equals(cliente.getRut()));
        if (existeEnMemoria || clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
        return cliente;
    }
}
