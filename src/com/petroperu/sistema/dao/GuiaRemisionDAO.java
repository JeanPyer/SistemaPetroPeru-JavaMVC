package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.GuiaRemision;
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
 * Acceso a datos para la tabla GUIA_REMISION mediante PreparedStatement.
 */
public class GuiaRemisionDAO {

    private static final String SQL_MAX_CORRELATIVO =
            "SELECT COALESCE(MAX(id_guia), 0) AS max_id FROM GUIA_REMISION";

    private static final String SQL_INSERTAR =
            "INSERT INTO GUIA_REMISION "
            + "(id_orden, numero_guia_e, fecha_emision, volumen_despachado, hash_sunat, estado_emision) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_DETALLE =
            "SELECT g.id_guia, g.id_orden, g.numero_guia_e, g.fecha_emision, "
            + "g.volumen_despachado, g.hash_sunat, g.estado_emision, "
            + "o.placa_cisterna, o.conductor_dni, o.conductor_nombre, "
            + "p.producto, c.ruc, c.razon_social, c.direccion_fiscal, ps.peso_neto_kg "
            + "FROM GUIA_REMISION g "
            + "INNER JOIN ORDEN_DESPACHO o ON g.id_orden = o.id_orden "
            + "INNER JOIN SOLICITUD_PEDIDO p ON o.id_solicitud = p.id_solicitud "
            + "INNER JOIN CLIENTE_MAYORISTA c ON p.id_cliente = c.id_cliente "
            + "LEFT JOIN PESAJE ps ON o.id_orden = ps.id_orden ";

    private static final String SQL_OBTENER_POR_ORDEN =
            SQL_SELECT_DETALLE + "WHERE g.id_orden = ?";

    private static final String SQL_LISTAR_TODAS =
            SQL_SELECT_DETALLE + "ORDER BY g.id_guia DESC";

    /**
     * Calcula el siguiente número correlativo de guía en formato T001-0000X.
     *
     * @param conn conexión transaccional activa
     * @return correlativo formateado (ejemplo: T001-00001)
     * @throws SQLException error de acceso a datos
     */
    public String generarSiguienteCorrelativo(Connection conn) throws SQLException {
        int siguiente = 1;
        try (PreparedStatement ps = conn.prepareStatement(SQL_MAX_CORRELATIVO);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                siguiente = rs.getInt("max_id") + 1;
            }
        }
        return String.format("T001-%05d", siguiente);
    }

    /**
     * Inserta una Guía de Remisión Electrónica dentro de una transacción.
     *
     * @param conn conexión transaccional activa
     * @param guia datos de la guía de remisión
     * @return guía insertada con ID asignado
     * @throws SQLException error de acceso a datos
     */
    public GuiaRemision insertar(Connection conn, GuiaRemision guia) throws SQLException {
        LocalDateTime fecha = guia.getFechaEmision() != null ? guia.getFechaEmision() : LocalDateTime.now();
        guia.setFechaEmision(fecha);
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, guia.getIdOrden());
            ps.setString(2, guia.getNumeroGuiaE());
            ps.setTimestamp(3, Timestamp.valueOf(fecha));
            ps.setBigDecimal(4, guia.getVolumenDespachado());
            ps.setString(5, guia.getHashSunat());
            ps.setString(6, guia.getEstadoEmision());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    guia.setIdGuia(keys.getInt(1));
                }
            }
        }
        return guia;
    }

    /**
     * Obtiene la guía de remisión asociada a una orden de despacho.
     *
     * @param idOrden identificador de la orden
     * @return guía encontrada o null
     * @throws SQLException error de acceso a datos
     */
    public GuiaRemision obtenerPorOrden(int idOrden) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_POR_ORDEN)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearGuia(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lista todas las guías de remisión emitidas.
     *
     * @return lista de guías de remisión
     * @throws SQLException error de acceso a datos
     */
    public List<GuiaRemision> listarTodas() throws SQLException {
        List<GuiaRemision> guias = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                guias.add(mapearGuia(rs));
            }
        }
        return guias;
    }

    private GuiaRemision mapearGuia(ResultSet rs) throws SQLException {
        GuiaRemision g = new GuiaRemision();
        g.setIdGuia(rs.getInt("id_guia"));
        g.setIdOrden(rs.getInt("id_orden"));
        g.setNumeroGuiaE(rs.getString("numero_guia_e"));
        Timestamp ts = rs.getTimestamp("fecha_emision");
        if (ts != null) {
            g.setFechaEmision(ts.toLocalDateTime());
        }
        g.setVolumenDespachado(rs.getBigDecimal("volumen_despachado"));
        g.setHashSunat(rs.getString("hash_sunat"));
        g.setEstadoEmision(rs.getString("estado_emision"));
        g.setPlacaCisterna(rs.getString("placa_cisterna"));
        g.setConductorDni(rs.getString("conductor_dni"));
        g.setConductorNombre(rs.getString("conductor_nombre"));
        g.setProducto(rs.getString("producto"));
        g.setRucDestinatario(rs.getString("ruc"));
        g.setRazonSocialDestinatario(rs.getString("razon_social"));
        g.setDireccionLlegada(rs.getString("direccion_fiscal"));
        g.setPesoNetoKg(rs.getBigDecimal("peso_neto_kg"));
        return g;
    }
}
