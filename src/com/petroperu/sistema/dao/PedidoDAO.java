package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.SolicitudPedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la tabla SOLICITUD_PEDIDO mediante PreparedStatement.
 */
public class PedidoDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO SOLICITUD_PEDIDO "
            + "(codigo_pedido, id_cliente, id_usuario, fecha_solicitud, producto, "
            + "volumen_solicitado, monto_estimado, estado_pedido) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_CODIGO =
            "UPDATE SOLICITUD_PEDIDO SET codigo_pedido = ? WHERE id_solicitud = ?";

    private static final String SQL_SELECT_BASE =
            "SELECT p.id_solicitud, p.codigo_pedido, p.id_cliente, p.id_usuario, p.fecha_solicitud, "
            + "p.producto, p.volumen_solicitado, p.monto_estimado, p.estado_pedido, "
            + "c.ruc, c.razon_social, c.direccion_fiscal "
            + "FROM SOLICITUD_PEDIDO p "
            + "INNER JOIN CLIENTE_MAYORISTA c ON p.id_cliente = c.id_cliente ";

    private static final String SQL_LISTAR_HISTORIAL =
            SQL_SELECT_BASE + "ORDER BY p.fecha_solicitud DESC, p.id_solicitud DESC";

    private static final String SQL_LISTAR_APROBADOS_PARA_DESPACHO =
            SQL_SELECT_BASE
            + "WHERE p.estado_pedido = 'APROBADO' "
            + "AND NOT EXISTS ("
            + "  SELECT 1 FROM ORDEN_DESPACHO o WHERE o.id_solicitud = p.id_solicitud AND o.estado_orden <> 'ANULADA'"
            + ") "
            + "ORDER BY p.fecha_solicitud ASC, p.id_solicitud ASC";

    private static final String SQL_OBTENER_POR_ID =
            SQL_SELECT_BASE + "WHERE p.id_solicitud = ?";

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE SOLICITUD_PEDIDO SET estado_pedido = ? WHERE id_solicitud = ?";

    /**
     * Inserta una solicitud de pedido dentro de una conexión transaccional existente.
     *
     * @param conn conexión activa
     * @param pedido datos del pedido
     * @return el pedido con idSolicitud y codigoPedido asignados
     * @throws SQLException error de acceso a datos
     */
    public SolicitudPedido insertar(Connection conn, SolicitudPedido pedido) throws SQLException {
        LocalDateTime fecha = pedido.getFechaSolicitud() != null ? pedido.getFechaSolicitud() : LocalDateTime.now();
        pedido.setFechaSolicitud(fecha);
        String codigoTemporal = (pedido.getCodigoPedido() != null && !pedido.getCodigoPedido().isBlank())
                ? pedido.getCodigoPedido()
                : "PED-TEMP";

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, codigoTemporal);
            ps.setInt(2, pedido.getIdCliente());
            ps.setInt(3, pedido.getIdUsuario());
            ps.setTimestamp(4, Timestamp.valueOf(fecha));
            ps.setString(5, pedido.getProducto());
            ps.setBigDecimal(6, pedido.getVolumenSolicitado());
            ps.setBigDecimal(7, pedido.getMontoEstimado());
            ps.setString(8, pedido.getEstadoPedido());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    pedido.setIdSolicitud(idGenerado);
                    if ("PED-TEMP".equals(codigoTemporal)) {
                        String codigoFinal = String.format("PED-%05d", idGenerado);
                        pedido.setCodigoPedido(codigoFinal);
                        try (PreparedStatement psUpd = conn.prepareStatement(SQL_ACTUALIZAR_CODIGO)) {
                            psUpd.setString(1, codigoFinal);
                            psUpd.setInt(2, idGenerado);
                            psUpd.executeUpdate();
                        }
                    }
                }
            }
        }
        return pedido;
    }

    /**
     * Inserta una solicitud de pedido usando su propia conexión.
     *
     * @param pedido datos del pedido
     * @return pedido insertado
     * @throws SQLException error de acceso a datos
     */
    public SolicitudPedido insertar(SolicitudPedido pedido) throws SQLException {
        try (Connection conn = ConexionBD.getConnection()) {
            return insertar(conn, pedido);
        }
    }

    /**
     * Lista el historial completo de pedidos B2B con datos del cliente.
     *
     * @return lista de pedidos
     * @throws SQLException error de acceso a datos
     */
    public List<SolicitudPedido> listarHistorial() throws SQLException {
        return ejecutarConsultaLista(SQL_LISTAR_HISTORIAL);
    }

    /**
     * Lista los pedidos aprobados que aún no tienen una orden de despacho activa.
     *
     * @return lista de pedidos pendientes de programación
     * @throws SQLException error de acceso a datos
     */
    public List<SolicitudPedido> listarAprobadosSinOrden() throws SQLException {
        return ejecutarConsultaLista(SQL_LISTAR_APROBADOS_PARA_DESPACHO);
    }

    /**
     * Obtiene un pedido por su identificador dentro de una transacción.
     *
     * @param conn conexión activa
     * @param idSolicitud identificador de la solicitud
     * @return pedido encontrado o null
     * @throws SQLException error de acceso a datos
     */
    public SolicitudPedido obtenerPorId(Connection conn, int idSolicitud) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_POR_ID)) {
            ps.setInt(1, idSolicitud);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPedido(rs);
                }
            }
        }
        return null;
    }

    /**
     * Actualiza el estado de un pedido dentro de una transacción.
     *
     * @param conn conexión activa
     * @param idSolicitud identificador de la solicitud
     * @param nuevoEstado nuevo estado del pedido
     * @throws SQLException error de acceso a datos
     */
    public void actualizarEstado(Connection conn, int idSolicitud, String nuevoEstado) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idSolicitud);
            ps.executeUpdate();
        }
    }

    private List<SolicitudPedido> ejecutarConsultaLista(String sql) throws SQLException {
        List<SolicitudPedido> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPedido(rs));
            }
        }
        return lista;
    }

    private SolicitudPedido mapearPedido(ResultSet rs) throws SQLException {
        SolicitudPedido p = new SolicitudPedido();
        p.setIdSolicitud(rs.getInt("id_solicitud"));
        p.setCodigoPedido(rs.getString("codigo_pedido"));
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        Timestamp ts = rs.getTimestamp("fecha_solicitud");
        if (ts != null) {
            p.setFechaSolicitud(ts.toLocalDateTime());
        }
        p.setProducto(rs.getString("producto"));
        p.setVolumenSolicitado(rs.getBigDecimal("volumen_solicitado"));
        p.setMontoEstimado(rs.getBigDecimal("monto_estimado"));
        p.setEstadoPedido(rs.getString("estado_pedido"));
        p.setRucCliente(rs.getString("ruc"));
        p.setRazonSocialCliente(rs.getString("razon_social"));
        p.setDireccionCliente(rs.getString("direccion_fiscal"));
        return p;
    }
}
