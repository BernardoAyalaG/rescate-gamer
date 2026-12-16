package cl.duoc.rescategamer.repository;

import cl.duoc.rescategamer.dao.ClienteDAO;
import cl.duoc.rescategamer.dao.PedidoDAO;
import cl.duoc.rescategamer.dao.PersistenciaException;
import cl.duoc.rescategamer.model.Cliente;
import cl.duoc.rescategamer.model.Pedido;

import java.util.List;
import java.util.Optional;

/**
 * Centraliza las operaciones de datos de la aplicación. El controlador solo habla con esta clase,
 * y esta clase solo conoce las interfaces DAO (nunca la implementación concreta).
 */
public class RescateGamerRepository {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    public RescateGamerRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Pedido> listarPedidos() throws PersistenciaException {
        return pedidoDAO.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public Optional<Cliente> buscarCliente(String rut) throws PersistenciaException {
        return clienteDAO.buscarPorRut(rut);
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }

    /** Registra el pedido; si su cliente aún no existe, lo registra en ese momento (RF1). */
    public void registrarPedido(Pedido pedido) throws PersistenciaException {
        asegurarCliente(pedido.getCliente());
        pedidoDAO.insertar(pedido);
    }

    public void actualizarPedido(Pedido pedido) throws PersistenciaException {
        asegurarCliente(pedido.getCliente());
        pedidoDAO.actualizar(pedido);
    }

    public void eliminarPedido(String codigo) throws PersistenciaException {
        pedidoDAO.eliminar(codigo);
    }

    private void asegurarCliente(Cliente cliente) throws PersistenciaException {
        if (clienteDAO.buscarPorRut(cliente.getRut()).isEmpty()) {
            clienteDAO.insertar(cliente);
        }
    }
}
