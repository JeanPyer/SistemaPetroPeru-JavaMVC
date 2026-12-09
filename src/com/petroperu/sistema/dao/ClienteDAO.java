package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.ClienteMayorista;
import com.petroperu.sistema.modelo.LineaCredito;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para CLIENTE_MAYORISTA y LINEA_CREDITO mediante PreparedStatement.
 */
public class ClienteDAO {

    private static final String SQL_LISTAR_CON_LINEA =
            "SELECT c.id_cliente, c.ruc, c.razon_social, c.direccion_fiscal, c.telefono, "
            + "c.email_contacto, c.estado, "
            + "l.id_linea, l.monto_aprobado, l.monto_utilizado, l.saldo_disponible, l.estado_linea "
            + "FROM CLIENTE_MAYORISTA c "
            + "LEFT JOIN LINEA_CREDITO l ON c.id_cliente = l.id_cliente "
            + "ORDER BY c.razon_social";

    private static final String SQL_OBTENER_CON_LINEA =
            "SELECT c.id_cliente, c.ruc, c.razon_social, c.direccion_fiscal, c.telefono, "
            + "c.email_contacto, c.estado, "
            + "l.id_linea, l.monto_aprobado, l.monto_utilizado, l.saldo_disponible, l.estado_linea "
            + "FROM CLIENTE_MAYORISTA c "
            + "LEFT JOIN LINEA_CREDITO l ON c.id_cliente = l.id_cliente "
            + "WHERE c.id_cliente = ?";

    private static final String SQL_EXISTE_RUC =
            "SELECT 1 FROM CLIENTE_MAYORISTA WHERE ruc = ?";

    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO CLIENTE_MAYORISTA "
            + "(ruc, razon_social, direccion_fiscal, telefono, email_contacto, estado) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERTAR_LINEA =
            "INSERT INTO LINEA_CREDITO "
            + "(id_cliente, monto_aprobado, monto_utilizado, saldo_disponible, estado_linea) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_LINEA_FOR_UPDATE =
            "SELECT id_linea, id_cliente, monto_aprobado, monto_utilizado, saldo_disponible, estado_linea "
            + "FROM LINEA_CREDITO WHERE id_cliente = ? FOR UPDATE";

    private static final String SQL_ACTUALIZAR_SALDO_LINEA =
            "UPDATE LINEA_CREDITO SET monto_utilizado = ?, saldo_disponible = ?, estado_linea = ? WHERE id_linea = ?";

    private static final String SQL_AMPLIAR_LINEA =
            "UPDATE LINEA_CREDITO SET monto_aprobado = ?, saldo_disponible = ?, estado_linea = ? WHERE id_linea = ?";

    /**
     * Lista todos los clientes mayoristas con su línea de crédito asociada.
     *
     * @return lista de clientes mayoristas
     * @throws SQLException error de acceso a datos
     */
    public List<ClienteMayorista> listarClientesConLineaCredito() throws SQLException {
        List<ClienteMayorista> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_CON_LINEA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearClienteConLinea(rs));
            }
        }
        return lista;
    }

    /**
     * Obtiene un cliente mayorista y su línea de crédito por ID.
     *
     * @param idCliente identificador del cliente
     * @return cliente encontrado o null
     * @throws SQLException error de acceso a datos
     */
    public ClienteMayorista obtenerPorId(int idCliente) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_CON_LINEA)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearClienteConLinea(rs);
                }
            }
        }
        return null;
    }

    /**
     * Verifica si ya existe un cliente registrado con el RUC indicado.
     *
     * @param conn conexión activa
     * @param ruc RUC de 11 dígitos
     * @return true si existe
     * @throws SQLException error de acceso a datos
     */
    public boolean existeRuc(Connection conn, String ruc) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_RUC)) {
            ps.setString(1, ruc);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserta un nuevo cliente mayorista junto a su línea de crédito inicial dentro de una transacción.
     *
     * @param conn conexión transaccional activa
     * @param cliente datos del cliente mayorista
     * @param linea datos de la línea de crédito inicial
     * @return cliente con ID asignado y línea de crédito vinculada
     * @throws SQLException error de acceso a datos
     */
    public ClienteMayorista insertarClienteConLinea(Connection conn, ClienteMayorista cliente,
            LineaCredito linea) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_CLIENTE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRuc());
            ps.setString(2, cliente.getRazonSocial());
            ps.setString(3, cliente.getDireccionFiscal());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getEmailContacto());
            ps.setString(6, cliente.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setIdCliente(keys.getInt(1));
                }
            }
        }

        linea.setIdCliente(cliente.getIdCliente());
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_LINEA, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, linea.getIdCliente());
            ps.setBigDecimal(2, linea.getMontoAprobado());
            ps.setBigDecimal(3, linea.getMontoUtilizado());
            ps.setBigDecimal(4, linea.getSaldoDisponible());
            ps.setString(5, linea.getEstadoLinea());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    linea.setIdLinea(keys.getInt(1));
                }
            }
        }
        cliente.setLineaCredito(linea);
        return cliente;
    }

    /**
     * Obtiene la línea de crédito bloqueada para actualización dentro de una transacción.
     *
     * @param conn conexión transaccional activa
     * @param idCliente identificador del cliente
     * @return línea de crédito o null si no tiene registrada
     * @throws SQLException error de acceso a datos
     */
    public LineaCredito obtenerLineaCreditoParaActualizar(Connection conn, int idCliente) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_LINEA_FOR_UPDATE)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LineaCredito lc = new LineaCredito();
                    lc.setIdLinea(rs.getInt("id_linea"));
                    lc.setIdCliente(rs.getInt("id_cliente"));
                    lc.setMontoAprobado(rs.getBigDecimal("monto_aprobado"));
                    lc.setMontoUtilizado(rs.getBigDecimal("monto_utilizado"));
                    lc.setSaldoDisponible(rs.getBigDecimal("saldo_disponible"));
                    lc.setEstadoLinea(rs.getString("estado_linea"));
                    return lc;
                }
            }
        }
        return null;
    }

    /**
     * Actualiza los saldos y estado de una línea de crédito dentro de una transacción.
     *
     * @param conn conexión transaccional activa
     * @param idLinea identificador de la línea de crédito
     * @param nuevoUtilizado nuevo monto utilizado
     * @param nuevoDisponible nuevo saldo disponible
     * @param nuevoEstado nuevo estado de la línea
     * @throws SQLException error de acceso a datos
     */
    public void actualizarSaldoLineaCredito(Connection conn, int idLinea,
            BigDecimal nuevoUtilizado, BigDecimal nuevoDisponible, String nuevoEstado) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_SALDO_LINEA)) {
            ps.setBigDecimal(1, nuevoUtilizado);
            ps.setBigDecimal(2, nuevoDisponible);
            ps.setString(3, nuevoEstado);
            ps.setInt(4, idLinea);
            ps.executeUpdate();
        }
    }

    /**
     * Recarga o amplía el monto aprobado y saldo disponible de una línea de crédito.
     *
     * @param conn conexión transaccional activa
     * @param idLinea identificador de la línea
     * @param nuevoAprobado nuevo monto aprobado
     * @param nuevoDisponible nuevo saldo disponible
     * @param nuevoEstado nuevo estado de la línea
     * @throws SQLException error de acceso a datos
     */
    public void ampliarLineaCredito(Connection conn, int idLinea,
            BigDecimal nuevoAprobado, BigDecimal nuevoDisponible, String nuevoEstado) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_AMPLIAR_LINEA)) {
            ps.setBigDecimal(1, nuevoAprobado);
            ps.setBigDecimal(2, nuevoDisponible);
            ps.setString(3, nuevoEstado);
            ps.setInt(4, idLinea);
            ps.executeUpdate();
        }
    }

    private ClienteMayorista mapearClienteConLinea(ResultSet rs) throws SQLException {
        ClienteMayorista c = new ClienteMayorista();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setRuc(rs.getString("ruc"));
        c.setRazonSocial(rs.getString("razon_social"));
        c.setDireccionFiscal(rs.getString("direccion_fiscal"));
        c.setTelefono(rs.getString("telefono"));
        c.setEmailContacto(rs.getString("email_contacto"));
        c.setEstado(rs.getString("estado"));

        int idLinea = rs.getInt("id_linea");
        if (!rs.wasNull() && idLinea > 0) {
            LineaCredito lc = new LineaCredito();
            lc.setIdLinea(idLinea);
            lc.setIdCliente(c.getIdCliente());
            lc.setMontoAprobado(rs.getBigDecimal("monto_aprobado"));
            lc.setMontoUtilizado(rs.getBigDecimal("monto_utilizado"));
            lc.setSaldoDisponible(rs.getBigDecimal("saldo_disponible"));
            lc.setEstadoLinea(rs.getString("estado_linea"));
            c.setLineaCredito(lc);
        }
        return c;
    }
}
