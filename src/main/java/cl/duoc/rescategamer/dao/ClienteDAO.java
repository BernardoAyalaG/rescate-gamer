package cl.duoc.rescategamer.dao;

import cl.duoc.rescategamer.model.Cliente;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos de los clientes. */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}
