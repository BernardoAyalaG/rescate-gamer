package cl.duoc.rescategamer.dao;

import cl.duoc.rescategamer.model.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
