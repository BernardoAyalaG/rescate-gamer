package cl.duoc.rescategamer.dao;

import cl.duoc.rescategamer.model.Pedido;

import java.util.List;

/** Contrato de acceso a datos de los pedidos. */
public interface PedidoDAO {

    /** Devuelve todos los pedidos, cada uno con su cliente y su tipo concreto. */
    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    /** Actualiza los datos del pedido identificado por su código (el código y el tipo no cambian). */
    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
