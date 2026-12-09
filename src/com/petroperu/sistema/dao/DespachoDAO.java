package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.OrdenDespacho;
import com.petroperu.sistema.modelo.Pesaje;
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
 * Acceso a datos para ORDEN_DESPACHO y PESAJE mediante PreparedStatement.
 */
public class DespachoDAO {

    private static final String SQL_INSERTAR_ORDEN =
            "INSERT INTO ORDEN_DESPACHO "
            + "(codigo_orden, id_solicitud, id_tanque, placa_cisterna, conductor_dni, "
            + "conductor_nombre, volumen_autorizado, fecha_programacion, estado_orden) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_CODIGO_ORDEN =
            "UPDATE ORDEN_DESPACHO SET codigo_orden = ? WHERE id_orden = ?";

    private static final String SQL_SELECT_BASE_ORDEN =
            "SELECT o.id_orden, o.codigo_orden, o.id_solicitud, o.id_tanque, "
            + "o.placa_cisterna, o.conductor_dni, o.conductor_nombre, "
            + "o.volumen_autorizado, o.fecha_programacion, o.estado_orden, "
            + "p.codigo_pedido, p.producto, c.ruc, c.razon_social, c.direccion_fiscal, "
            + "t.codigo_tanque "
            + "FROM ORDEN_DESPACHO o "
            + "INNER JOIN SOLICITUD_PEDIDO p ON o.id_solicitud = p.id_solicitud "
            + "INNER JOIN CLIENTE_MAYORISTA c ON p.id_cliente = c.id_cliente "
            + "INNER JOIN TANQUE t ON o.id_tanque = t.id_tanque ";

    private static final String SQL_LISTAR_ORDENES =
            SQL_SELECT_BASE_ORDEN + "ORDER BY o.fecha_programacion DESC, o.id_orden DESC";

    private static final String SQL_LISTAR_POR_ESTADO =
            SQL_SELECT_BASE_ORDEN + "WHERE o.estado_orden = ? ORDER BY o.fecha_programacion ASC, o.id_orden ASC";

    private static final String SQL_OBTENER_ORDEN_POR_ID =
            SQL_SELECT_BASE_ORDEN + "WHERE o.id_orden = ?";

    private static final String SQL_ACTUALIZAR_ESTADO_ORDEN =
            "UPDATE ORDEN_DESPACHO SET estado_orden = ? WHERE id_orden = ?";

    private static final String SQL_INSERTAR_PESAJE =
            "INSERT INTO PESAJE "
            + "(id_orden, id_usuario, peso_inicial_kg, peso_final_kg, peso_neto_kg, "
            + "volumen_calculado_gal, fecha_hora_ingreso, fecha_hora_salida) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_OBTENER_PESAJE_POR_ORDEN =
            "SELECT id_pesaje, id_orden, id_usuario, peso_inicial_kg, peso_final_kg, "
            + "peso_neto_kg, volumen_calculado_gal, fecha_hora_ingreso, fecha_hora_salida "
            + "FROM PESAJE WHERE id_orden = ? ORDER BY id_pesaje DESC LIMIT 1";

    /**
     * Registra una nueva orden de despacho para un pedido aprobado.
     *
     * @param conn conexión transaccional activa
     * @param orden datos de la orden de despacho
     * @return orden registrada con su ID y código generado
     * @throws SQLException error de acceso a datos
     */
    public OrdenDespacho insertarOrden(Connection conn, OrdenDespacho orden) throws SQLException {
        LocalDateTime fechaProg = orden.getFechaProgramacion() != null
                ? orden.getFechaProgramacion()
                : LocalDateTime.now();
        orden.setFechaProgramacion(fechaProg);
        String codigoTemporal = (orden.getCodigoOrden() != null && !orden.getCodigoOrden().isBlank())
                ? orden.getCodigoOrden()
                : "ORD-TEMP";

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_ORDEN, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, codigoTemporal);
            ps.setInt(2, orden.getIdSolicitud());
            ps.setInt(3, orden.getIdTanque());
            ps.setString(4, orden.getPlacaCisterna());
            ps.setString(5, orden.getConductorDni());
            ps.setString(6, orden.getConductorNombre());
            ps.setBigDecimal(7, orden.getVolumenAutorizado());
            ps.setTimestamp(8, Timestamp.valueOf(fechaProg));
            ps.setString(9, orden.getEstadoOrden());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    orden.setIdOrden(idGenerado);
                    if ("ORD-TEMP".equals(codigoTemporal)) {
                        String codigoFinal = String.format("ORD-%05d", idGenerado);
                        orden.setCodigoOrden(codigoFinal);
                        try (PreparedStatement psUpd = conn.prepareStatement(SQL_ACTUALIZAR_CODIGO_ORDEN)) {
                            psUpd.setString(1, codigoFinal);
                            psUpd.setInt(2, idGenerado);
                            psUpd.executeUpdate();
                        }
                    }
                }
            }
        }
        return orden;
    }

    /**
     * Lista todas las órdenes de despacho registradas.
     *
     * @return lista de órdenes de despacho
     * @throws SQLException error de acceso a datos
     */
    public List<OrdenDespacho> listarTodasLasOrdenes() throws SQLException {
        List<OrdenDespacho> ordenes = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_ORDENES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
        }
        return ordenes;
    }

    /**
     * Lista las órdenes de despacho filtradas por estado (PROGRAMADA, LLENADO_CONCLUIDO, DESPACHADA).
     *
     * @param estadoOrden estado exacto a filtrar
     * @return lista de órdenes en ese estado
     * @throws SQLException error de acceso a datos
     */
    public List<OrdenDespacho> listarOrdenesPorEstado(String estadoOrden) throws SQLException {
        List<OrdenDespacho> ordenes = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_POR_ESTADO)) {
            ps.setString(1, estadoOrden);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(mapearOrden(rs));
                }
            }
        }
        return ordenes;
    }

    /**
     * Obtiene una orden de despacho por ID dentro de una transacción.
     *
     * @param conn conexión activa
     * @param idOrden identificador de la orden
     * @return orden encontrada o null
     * @throws SQLException error de acceso a datos
     */
    public OrdenDespacho obtenerOrdenPorId(Connection conn, int idOrden) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_ORDEN_POR_ID)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs);
                }
            }
        }
        return null;
    }

    /**
     * Actualiza el estado de una orden de despacho.
     *
     * @param conn conexión transaccional activa
     * @param idOrden identificador de la orden
     * @param nuevoEstado nuevo estado (LLENADO_CONCLUIDO, DESPACHADA, etc.)
     * @throws SQLException error de acceso a datos
     */
    public void actualizarEstadoOrden(Connection conn, int idOrden, String nuevoEstado) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO_ORDEN)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idOrden);
            ps.executeUpdate();
        }
    }

    /**
     * Registra un pesaje de balanza asociado a una orden de despacho.
     *
     * @param conn conexión transaccional activa
     * @param pesaje datos del pesaje
     * @return pesaje con su ID generado
     * @throws SQLException error de acceso a datos
     */
    public Pesaje insertarPesaje(Connection conn, Pesaje pesaje) throws SQLException {
        LocalDateTime ingreso = pesaje.getFechaHoraIngreso() != null
                ? pesaje.getFechaHoraIngreso()
                : LocalDateTime.now();
        LocalDateTime salida = pesaje.getFechaHoraSalida() != null
                ? pesaje.getFechaHoraSalida()
                : LocalDateTime.now();
        pesaje.setFechaHoraIngreso(ingreso);
        pesaje.setFechaHoraSalida(salida);

        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_PESAJE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pesaje.getIdOrden());
            ps.setInt(2, pesaje.getIdUsuario());
            ps.setBigDecimal(3, pesaje.getPesoInicialKg());
            ps.setBigDecimal(4, pesaje.getPesoFinalKg());
            ps.setBigDecimal(5, pesaje.getPesoNetoKg());
            ps.setBigDecimal(6, pesaje.getVolumenCalculadoGal());
            ps.setTimestamp(7, Timestamp.valueOf(ingreso));
            ps.setTimestamp(8, Timestamp.valueOf(salida));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pesaje.setIdPesaje(keys.getInt(1));
                }
            }
        }
        return pesaje;
    }

    /**
     * Obtiene el registro de pesaje asociado a una orden dentro de una transacción.
     *
     * @param conn conexión activa
     * @param idOrden identificador de la orden
     * @return pesaje registrado o null
     * @throws SQLException error de acceso a datos
     */
    public Pesaje obtenerPesajePorOrden(Connection conn, int idOrden) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_PESAJE_POR_ORDEN)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pesaje p = new Pesaje();
                    p.setIdPesaje(rs.getInt("id_pesaje"));
                    p.setIdOrden(rs.getInt("id_orden"));
                    p.setIdUsuario(rs.getInt("id_usuario"));
                    p.setPesoInicialKg(rs.getBigDecimal("peso_inicial_kg"));
                    p.setPesoFinalKg(rs.getBigDecimal("peso_final_kg"));
                    p.setPesoNetoKg(rs.getBigDecimal("peso_neto_kg"));
                    p.setVolumenCalculadoGal(rs.getBigDecimal("volumen_calculado_gal"));
                    Timestamp ing = rs.getTimestamp("fecha_hora_ingreso");
                    if (ing != null) {
                        p.setFechaHoraIngreso(ing.toLocalDateTime());
                    }
                    Timestamp sal = rs.getTimestamp("fecha_hora_salida");
                    if (sal != null) {
                        p.setFechaHoraSalida(sal.toLocalDateTime());
                    }
                    return p;
                }
            }
        }
        return null;
    }

    private OrdenDespacho mapearOrden(ResultSet rs) throws SQLException {
        OrdenDespacho o = new OrdenDespacho();
        o.setIdOrden(rs.getInt("id_orden"));
        o.setCodigoOrden(rs.getString("codigo_orden"));
        o.setIdSolicitud(rs.getInt("id_solicitud"));
        o.setIdTanque(rs.getInt("id_tanque"));
        o.setPlacaCisterna(rs.getString("placa_cisterna"));
        o.setConductorDni(rs.getString("conductor_dni"));
        o.setConductorNombre(rs.getString("conductor_nombre"));
        o.setVolumenAutorizado(rs.getBigDecimal("volumen_autorizado"));

        Timestamp prog = rs.getTimestamp("fecha_programacion");
        if (prog != null) {
            o.setFechaProgramacion(prog.toLocalDateTime());
        }

        o.setEstadoOrden(rs.getString("estado_orden"));
        o.setCodigoPedido(rs.getString("codigo_pedido"));
        o.setProducto(rs.getString("producto"));
        o.setRucCliente(rs.getString("ruc"));
        o.setRazonSocialCliente(rs.getString("razon_social"));
        o.setDireccionCliente(rs.getString("direccion_fiscal"));
        o.setCodigoTanque(rs.getString("codigo_tanque"));
        return o;
    }
}
