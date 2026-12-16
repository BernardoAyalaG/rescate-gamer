package cl.duoc.rescategamer.dao;

import cl.duoc.rescategamer.conexion.ConexionBD;
import cl.duoc.rescategamer.model.Cliente;
import cl.duoc.rescategamer.model.Condicion;
import cl.duoc.rescategamer.model.EdicionEspecial;
import cl.duoc.rescategamer.model.EstadoPedido;
import cl.duoc.rescategamer.model.FormatoEdicion;
import cl.duoc.rescategamer.model.Hardware;
import cl.duoc.rescategamer.model.JuegoFisico;
import cl.duoc.rescategamer.model.Pedido;
import cl.duoc.rescategamer.model.Plataforma;
import cl.duoc.rescategamer.model.TipoDispositivo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Implementación de PedidoDAO sobre Oracle usando sentencias parametrizadas. */
public class PedidoDAOImpl implements PedidoDAO {

    // Valores de la tabla tipo_pedido
    private static final int TIPO_JUEGO_FISICO = 1;
    private static final int TIPO_HARDWARE = 2;
    private static final int TIPO_EDICION_ESPECIAL = 3;

    // Códigos de error de Oracle que se traducen a mensajes para el usuario
    private static final int ORA_REGISTRO_DUPLICADO = 1;
    private static final int ORA_CLAVE_PADRE_NO_ENCONTRADA = 2291;

    private static final String SQL_OBTENER_TODOS =
            "SELECT p.codigo, p.id_tipo, p.nombre_producto, p.plataforma, p.precio_base, p.estado, "
          + "p.condicion, p.anio_lanzamiento, p.tipo_dispositivo, p.meses_garantia, p.formato, p.unidades, "
          + "c.rut, c.nombre_completo, c.telefono "
          + "FROM pedido p JOIN cliente c ON c.rut = p.rut_cliente "
          + "ORDER BY p.codigo";

    private static final String SQL_INSERTAR =
            "INSERT INTO pedido (codigo, id_tipo, rut_cliente, nombre_producto, plataforma, precio_base, estado, "
          + "condicion, anio_lanzamiento, tipo_dispositivo, meses_garantia, formato, unidades) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE pedido SET rut_cliente = ?, nombre_producto = ?, plataforma = ?, precio_base = ?, estado = ?, "
          + "condicion = ?, anio_lanzamiento = ?, tipo_dispositivo = ?, meses_garantia = ?, formato = ?, unidades = ? "
          + "WHERE codigo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM pedido WHERE codigo = ?";

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los pedidos de la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Hay un pedido con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return pedidos;
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, pedido.getCodigo());
            ps.setInt(2, idTipoDe(pedido));
            ps.setString(3, pedido.getCliente().getRut());
            ps.setString(4, pedido.getNombreProducto());
            ps.setString(5, pedido.getPlataforma().name());
            ps.setInt(6, pedido.getPrecioBase());
            ps.setString(7, pedido.getEstado().name());
            asignarDatosPropios(ps, pedido, 8);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException(
                        "No se registró el pedido (filas afectadas: " + filas + ").");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_REGISTRO_DUPLICADO) {
                throw new PersistenciaException(
                        "Ya existe un pedido con el código " + pedido.getCodigo() + ".", e);
            }
            if (e.getErrorCode() == ORA_CLAVE_PADRE_NO_ENCONTRADA) {
                throw new PersistenciaException("El cliente del pedido no está registrado.", e);
            }
            throw new PersistenciaException("No se pudo registrar el pedido en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, pedido.getCliente().getRut());
            ps.setString(2, pedido.getNombreProducto());
            ps.setString(3, pedido.getPlataforma().name());
            ps.setInt(4, pedido.getPrecioBase());
            ps.setString(5, pedido.getEstado().name());
            asignarDatosPropios(ps, pedido, 6);
            ps.setString(12, pedido.getCodigo());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException(
                        "No existe un pedido con el código " + pedido.getCodigo() + ".");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ORA_CLAVE_PADRE_NO_ENCONTRADA) {
                throw new PersistenciaException("El cliente del pedido no está registrado.", e);
            }
            throw new PersistenciaException(
                    "No se pudo actualizar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No existe un pedido con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el pedido " + codigo + ".", e);
        }
    }

    /** Convierte una fila (pedido + cliente) en el objeto del modelo que corresponde a su tipo. */
    private Pedido mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre_producto");
        Plataforma plataforma = Plataforma.valueOf(rs.getString("plataforma"));
        int precioBase = rs.getInt("precio_base");
        int idTipo = rs.getInt("id_tipo");

        Pedido pedido = switch (idTipo) {
            case TIPO_JUEGO_FISICO -> new JuegoFisico(codigo, nombre, plataforma, precioBase, cliente,
                    Condicion.valueOf(rs.getString("condicion")),
                    rs.getInt("anio_lanzamiento"));
            case TIPO_HARDWARE -> new Hardware(codigo, nombre, plataforma, precioBase, cliente,
                    TipoDispositivo.valueOf(rs.getString("tipo_dispositivo")),
                    rs.getInt("meses_garantia"));
            case TIPO_EDICION_ESPECIAL -> new EdicionEspecial(codigo, nombre, plataforma, precioBase, cliente,
                    FormatoEdicion.valueOf(rs.getString("formato")),
                    rs.getInt("unidades"));
            default -> throw new SQLException("Tipo de pedido desconocido: " + idTipo);
        };
        pedido.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        return pedido;
    }

    private int idTipoDe(Pedido pedido) {
        if (pedido instanceof JuegoFisico) {
            return TIPO_JUEGO_FISICO;
        }
        if (pedido instanceof Hardware) {
            return TIPO_HARDWARE;
        }
        if (pedido instanceof EdicionEspecial) {
            return TIPO_EDICION_ESPECIAL;
        }
        throw new IllegalArgumentException("Tipo de pedido no soportado: " + pedido.getClass().getSimpleName());
    }

    /**
     * Asigna las 6 columnas propias de cada tipo, a partir del índice indicado:
     * condicion, anio_lanzamiento, tipo_dispositivo, meses_garantia, formato y unidades.
     * Las que no corresponden al tipo del pedido se guardan como NULL.
     */
    private void asignarDatosPropios(PreparedStatement ps, Pedido pedido, int indice) throws SQLException {
        String condicion = null;
        Integer anioLanzamiento = null;
        String tipoDispositivo = null;
        Integer mesesGarantia = null;
        String formato = null;
        Integer unidades = null;

        if (pedido instanceof JuegoFisico juego) {
            condicion = juego.getCondicion().name();
            anioLanzamiento = juego.getAnioLanzamiento();
        } else if (pedido instanceof Hardware hardware) {
            tipoDispositivo = hardware.getTipoDispositivo().name();
            mesesGarantia = hardware.getMesesGarantia();
        } else if (pedido instanceof EdicionEspecial edicion) {
            formato = edicion.getFormato().name();
            unidades = edicion.getUnidades();
        }

        ps.setString(indice, condicion);
        ps.setObject(indice + 1, anioLanzamiento, Types.INTEGER);
        ps.setString(indice + 2, tipoDispositivo);
        ps.setObject(indice + 3, mesesGarantia, Types.INTEGER);
        ps.setString(indice + 4, formato);
        ps.setObject(indice + 5, unidades, Types.INTEGER);
    }
}
