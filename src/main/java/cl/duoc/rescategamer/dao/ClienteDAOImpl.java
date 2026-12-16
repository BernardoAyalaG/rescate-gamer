package cl.duoc.rescategamer.dao;

import cl.duoc.rescategamer.conexion.ConexionBD;
import cl.duoc.rescategamer.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación de ClienteDAO sobre Oracle usando sentencias parametrizadas. */
public class ClienteDAOImpl implements ClienteDAO {

    private static final int ORA_REGISTRO_DUPLICADO = 1;

    private static final String SQL_OBTENER_TODOS =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los clientes de la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Hay un cliente con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente con RUT " + rut + ".", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(
                    "El cliente " + rut + " tiene datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException(
                        "No se registró el cliente (filas afectadas: " + filas + ").");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_DUPLICADO) {
                throw new PersistenciaException(
                        "Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No se pudo registrar el cliente en la base de datos.", e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"));
    }
}
