package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.ReporteResumen;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a datos para indicadores y reportes operativos (RF06) mediante PreparedStatement.
 */
public class ReporteDAO {

    private static final String SQL_RESUMEN_PEDIDOS =
            "SELECT "
            + "SUM(CASE WHEN estado_pedido IN ('APROBADO', 'DESPACHADO', 'FACTURADO') THEN 1 ELSE 0 END) AS aprobados, "
            + "SUM(CASE WHEN estado_pedido = 'RECHAZADO' THEN 1 ELSE 0 END) AS rechazados, "
            + "SUM(CASE WHEN estado_pedido = 'FACTURADO' THEN 1 ELSE 0 END) AS facturados "
            + "FROM SOLICITUD_PEDIDO";

    private static final String SQL_RESUMEN_GUIAS =
            "SELECT COUNT(*) AS total_guias, COALESCE(SUM(volumen_despachado), 0) AS total_volumen "
            + "FROM GUIA_REMISION";

    private static final String SQL_TANQUES_ALERTA =
            "SELECT COUNT(*) AS total_alerta FROM TANQUE WHERE stock_disponible <= stock_minimo";

    /**
     * Consulta los indicadores operativos en tiempo real desde MySQL.
     *
     * @return resumen con totales de pedidos, volumen despachado, guías y alertas
     * @throws SQLException error de acceso a datos
     */
    public ReporteResumen obtenerResumenOperativo() throws SQLException {
        ReporteResumen resumen = new ReporteResumen();
        try (Connection conn = ConexionBD.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_RESUMEN_PEDIDOS);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resumen.setTotalPedidosAprobados(rs.getInt("aprobados"));
                    resumen.setTotalPedidosRechazados(rs.getInt("rechazados"));
                    resumen.setTotalPedidosFacturados(rs.getInt("facturados"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_RESUMEN_GUIAS);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resumen.setTotalGuiasEmitidas(rs.getInt("total_guias"));
                    BigDecimal vol = rs.getBigDecimal("total_volumen");
                    resumen.setVolumenTotalDespachadoGal(vol != null ? vol : BigDecimal.ZERO);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_TANQUES_ALERTA);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resumen.setTanquesEnAlerta(rs.getInt("total_alerta"));
                }
            }
        }
        return resumen;
    }
}
