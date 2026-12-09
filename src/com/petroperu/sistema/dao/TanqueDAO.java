package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.MovimientoInventario;
import com.petroperu.sistema.modelo.Tanque;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para TANQUE y MOVIMIENTO_INVENTARIO mediante PreparedStatement.
 */
public class TanqueDAO {

    private static final String SQL_LISTAR_TODOS =
            "SELECT id_tanque, codigo_tanque, producto, capacidad_total, stock_disponible, "
            + "stock_reservado, stock_minimo, estado_tanque "
            + "FROM TANQUE ORDER BY codigo_tanque";

    private static final String SQL_OBTENER_POR_ID =
            "SELECT id_tanque, codigo_tanque, producto, capacidad_total, stock_disponible, "
            + "stock_reservado, stock_minimo, estado_tanque "
            + "FROM TANQUE WHERE id_tanque = ?";

    private static final String SQL_OBTENER_FOR_UPDATE =
            SQL_OBTENER_POR_ID + " FOR UPDATE";

    private static final String SQL_BUSCAR_POR_PRODUCTO =
            "SELECT id_tanque, codigo_tanque, producto, capacidad_total, stock_disponible, "
            + "stock_reservado, stock_minimo, estado_tanque "
            + "FROM TANQUE WHERE producto = ? "
            + "ORDER BY stock_reservado DESC, stock_disponible DESC, id_tanque ASC LIMIT 1";

    private static final String SQL_INSERTAR_TANQUE =
            "INSERT INTO TANQUE "
            + "(codigo_tanque, producto, capacidad_total, stock_disponible, stock_reservado, stock_minimo, estado_tanque) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM TANQUE WHERE codigo_tanque = ?";

    private static final String SQL_ACTUALIZAR_STOCKS =
            "UPDATE TANQUE SET stock_disponible = ?, stock_reservado = ? WHERE id_tanque = ?";

    private static final String SQL_INSERTAR_MOVIMIENTO =
            "INSERT INTO MOVIMIENTO_INVENTARIO "
            + "(id_tanque, id_orden, tipo_movimiento, volumen_movido, stock_anterior, stock_nuevo, fecha_hora) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR_MOVIMIENTOS =
            "SELECT m.id_movimiento, m.id_tanque, t.codigo_tanque, t.producto, m.id_orden, "
            + "m.tipo_movimiento, m.volumen_movido, m.stock_anterior, m.stock_nuevo, m.fecha_hora "
            + "FROM MOVIMIENTO_INVENTARIO m "
            + "INNER JOIN TANQUE t ON m.id_tanque = t.id_tanque "
            + "ORDER BY m.fecha_hora DESC, m.id_movimiento DESC";

    /**
     * Lista todos los tanques ordenados por código.
     *
     * @return lista de tanques
     * @throws SQLException error de acceso a datos
     */
    public List<Tanque> listarTodos() throws SQLException {
        List<Tanque> tanques = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tanques.add(mapearTanque(rs));
            }
        }
        return tanques;
    }

    /**
     * Obtiene un tanque por su identificador.
     *
     * @param idTanque identificador del tanque
     * @return tanque encontrado o null
     * @throws SQLException error de acceso a datos
     */
    public Tanque obtenerPorId(int idTanque) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_POR_ID)) {
            ps.setInt(1, idTanque);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTanque(rs);
                }
            }
        }
        return null;
    }

    /**
     * Obtiene un tanque bloqueado para actualización dentro de una transacción.
     *
     * @param conn conexión transaccional activa
     * @param idTanque identificador del tanque
     * @return tanque encontrado o null
     * @throws SQLException error de acceso a datos
     */
    public Tanque obtenerPorIdParaActualizar(Connection conn, int idTanque) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_FOR_UPDATE)) {
            ps.setInt(1, idTanque);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTanque(rs);
                }
            }
        }
        return null;
    }

    /**
     * Busca el tanque principal asociado a un producto para asignar el despacho.
     *
     * @param conn conexión transaccional activa
     * @param producto nombre exacto del producto
     * @return tanque encontrado o null
     * @throws SQLException error de acceso a datos
     */
    public Tanque buscarPorProducto(Connection conn, String producto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_PRODUCTO)) {
            ps.setString(1, producto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTanque(rs);
                }
            }
        }
        return null;
    }

    /**
     * Verifica si ya existe un tanque con el código indicado.
     *
     * @param codigoTanque código del tanque
     * @return true si ya existe
     * @throws SQLException error de acceso a datos
     */
    public boolean existeCodigoTanque(String codigoTanque) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_CODIGO)) {
            ps.setString(1, codigoTanque);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registra un nuevo tanque en la tabla TANQUE.
     *
     * @param tanque datos del nuevo tanque
     * @return tanque insertado con su ID generado
     * @throws SQLException error de acceso a datos
     */
    public Tanque insertar(Tanque tanque) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_TANQUE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tanque.getCodigoTanque());
            ps.setString(2, tanque.getProducto());
            ps.setBigDecimal(3, tanque.getCapacidadTotal());
            ps.setBigDecimal(4, tanque.getStockDisponible());
            ps.setBigDecimal(5, tanque.getStockReservado() != null ? tanque.getStockReservado() : BigDecimal.ZERO);
            ps.setBigDecimal(6, tanque.getStockMinimo());
            ps.setString(7, tanque.getEstadoTanque());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tanque.setIdTanque(keys.getInt(1));
                }
            }
        }
        return tanque;
    }

    /**
     * Actualiza los valores de stock disponible y stock reservado en el tanque.
     *
     * @param conn conexión transaccional activa
     * @param idTanque identificador del tanque
     * @param stockDisponible nuevo stock disponible
     * @param stockReservado nuevo stock reservado
     * @throws SQLException error de acceso a datos
     */
    public void actualizarStocks(Connection conn, int idTanque,
            BigDecimal stockDisponible, BigDecimal stockReservado) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_STOCKS)) {
            ps.setBigDecimal(1, stockDisponible);
            ps.setBigDecimal(2, stockReservado);
            ps.setInt(3, idTanque);
            ps.executeUpdate();
        }
    }

    /**
     * Registra un movimiento de inventario (INGRESO, AJUSTE, RESERVA, DESPACHO) en una transacción.
     *
     * @param conn conexión transaccional activa
     * @param mov datos del movimiento de inventario
     * @throws SQLException error de acceso a datos
     */
    public void registrarMovimiento(Connection conn, MovimientoInventario mov) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_MOVIMIENTO)) {
            ps.setInt(1, mov.getIdTanque());
            if (mov.getIdOrden() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, mov.getIdOrden());
            }
            ps.setString(3, mov.getTipoMovimiento());
            ps.setBigDecimal(4, mov.getVolumenMovido());
            ps.setBigDecimal(5, mov.getStockAnterior());
            ps.setBigDecimal(6, mov.getStockNuevo());
            LocalDateTime fecha = mov.getFechaHora() != null ? mov.getFechaHora() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(fecha));
            ps.executeUpdate();
        }
    }

    /**
     * Lista el Kárdex completo de movimientos de inventario ordenado del más reciente al más antiguo.
     *
     * @return lista de movimientos de inventario
     * @throws SQLException error de acceso a datos
     */
    public List<MovimientoInventario> listarMovimientos() throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_MOVIMIENTOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MovimientoInventario m = new MovimientoInventario();
                m.setIdMovimiento(rs.getInt("id_movimiento"));
                m.setIdTanque(rs.getInt("id_tanque"));
                m.setCodigoTanque(rs.getString("codigo_tanque"));
                m.setProducto(rs.getString("producto"));
                int idOrden = rs.getInt("id_orden");
                m.setIdOrden(rs.wasNull() ? null : idOrden);
                m.setTipoMovimiento(rs.getString("tipo_movimiento"));
                m.setVolumenMovido(rs.getBigDecimal("volumen_movido"));
                m.setStockAnterior(rs.getBigDecimal("stock_anterior"));
                m.setStockNuevo(rs.getBigDecimal("stock_nuevo"));
                Timestamp ts = rs.getTimestamp("fecha_hora");
                if (ts != null) {
                    m.setFechaHora(ts.toLocalDateTime());
                }
                lista.add(m);
            }
        }
        return lista;
    }

    private Tanque mapearTanque(ResultSet rs) throws SQLException {
        Tanque t = new Tanque();
        t.setIdTanque(rs.getInt("id_tanque"));
        t.setCodigoTanque(rs.getString("codigo_tanque"));
        t.setProducto(rs.getString("producto"));
        t.setCapacidadTotal(rs.getBigDecimal("capacidad_total"));
        t.setStockDisponible(rs.getBigDecimal("stock_disponible"));
        t.setStockReservado(rs.getBigDecimal("stock_reservado"));
        t.setStockMinimo(rs.getBigDecimal("stock_minimo"));
        t.setEstadoTanque(rs.getString("estado_tanque"));
        return t;
    }
}
