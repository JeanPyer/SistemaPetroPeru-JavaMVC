package com.petroperu.sistema.servicio;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.dao.ClienteDAO;
import com.petroperu.sistema.dao.PedidoDAO;
import com.petroperu.sistema.dao.TanqueDAO;
import com.petroperu.sistema.modelo.ClienteMayorista;
import com.petroperu.sistema.modelo.LineaCredito;
import com.petroperu.sistema.modelo.MovimientoInventario;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio comercial encargado de clientes mayoristas, líneas de crédito y solicitudes de pedidos B2B.
 */
public class VentaService {

    public static final String ESTADO_APROBADO = "APROBADO";
    public static final String ESTADO_RECHAZADO = "RECHAZADO";
    public static final String ESTADO_LINEA_VIGENTE = "VIGENTE";
    public static final String ESTADO_LINEA_AGOTADA = "AGOTADA";
    public static final String MOVIMIENTO_RESERVA = "RESERVA";

    private final ClienteDAO clienteDAO;
    private final TanqueDAO tanqueDAO;
    private final PedidoDAO pedidoDAO;

    public VentaService() {
        this.clienteDAO = new ClienteDAO();
        this.tanqueDAO = new TanqueDAO();
        this.pedidoDAO = new PedidoDAO();
    }

    public List<ClienteMayorista> listarClientesConCredito() throws SQLException {
        return clienteDAO.listarClientesConLineaCredito();
    }

    public List<SolicitudPedido> listarHistorialPedidos() throws SQLException {
        return pedidoDAO.listarHistorial();
    }

    /**
     * Registra un nuevo cliente mayorista junto a su línea de crédito inicial.
     *
     * @param usuario usuario que ejecuta la operación
     * @param ruc RUC de 11 dígitos
     * @param razonSocial razón social del cliente
     * @param direccionFiscal dirección fiscal
     * @param telefono teléfono de contacto
     * @param emailContacto correo electrónico de contacto
     * @param creditoInicial monto aprobado inicial en soles
     * @return cliente creado con su línea de crédito
     * @throws SQLException error de acceso a datos
     */
    public ClienteMayorista registrarNuevoCliente(Usuario usuario, String ruc, String razonSocial,
            String direccionFiscal, String telefono, String emailContacto,
            BigDecimal creditoInicial) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeGestionarVentasYClientes(usuario),
                "registrar clientes mayoristas");

        if (ruc == null || !ruc.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe contener exactamente 11 dígitos numéricos.");
        }
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la razón social del cliente.");
        }
        if (direccionFiscal == null || direccionFiscal.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la dirección fiscal del cliente.");
        }
        if (creditoInicial == null || creditoInicial.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La línea de crédito inicial debe ser mayor a cero.");
        }

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            String rucLimpio = ruc.trim();
            if (clienteDAO.existeRuc(conn, rucLimpio)) {
                throw new IllegalArgumentException("Ya existe un cliente mayorista registrado con el RUC " + rucLimpio + ".");
            }

            ClienteMayorista cliente = new ClienteMayorista();
            cliente.setRuc(rucLimpio);
            cliente.setRazonSocial(razonSocial.trim());
            cliente.setDireccionFiscal(direccionFiscal.trim());
            cliente.setTelefono(telefono != null ? telefono.trim() : "");
            cliente.setEmailContacto(emailContacto != null ? emailContacto.trim() : "");
            cliente.setEstado("ACTIVO");

            BigDecimal monto = creditoInicial.setScale(2, RoundingMode.HALF_UP);
            LineaCredito linea = new LineaCredito();
            linea.setMontoAprobado(monto);
            linea.setMontoUtilizado(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            linea.setSaldoDisponible(monto);
            linea.setEstadoLinea(ESTADO_LINEA_VIGENTE);

            clienteDAO.insertarClienteConLinea(conn, cliente, linea);
            conn.commit();
            return cliente;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    /**
     * Recarga o amplía la línea de crédito de un cliente mayorista y la reactiva a VIGENTE si estaba AGOTADA.
     *
     * @param usuario usuario que ejecuta la operación
     * @param idCliente identificador del cliente
     * @param montoAdicional monto adicional en soles a sumar al crédito
     * @return línea de crédito actualizada
     * @throws SQLException error de acceso a datos
     */
    public LineaCredito recargarAmpliarCredito(Usuario usuario, int idCliente,
            BigDecimal montoAdicional) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeGestionarVentasYClientes(usuario),
                "recargar o ampliar líneas de crédito");

        if (montoAdicional == null || montoAdicional.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto de ampliación/recarga debe ser mayor a cero.");
        }

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            LineaCredito linea = clienteDAO.obtenerLineaCreditoParaActualizar(conn, idCliente);
            if (linea == null) {
                throw new IllegalStateException("El cliente seleccionado no tiene una línea de crédito registrada.");
            }

            BigDecimal adicional = montoAdicional.setScale(2, RoundingMode.HALF_UP);
            BigDecimal nuevoAprobado = valorSeguro(linea.getMontoAprobado()).add(adicional);
            BigDecimal nuevoDisponible = valorSeguro(linea.getSaldoDisponible()).add(adicional);
            String estadoActual = linea.getEstadoLinea();
            String nuevoEstado = (ESTADO_LINEA_AGOTADA.equalsIgnoreCase(estadoActual)
                    || ESTADO_LINEA_VIGENTE.equalsIgnoreCase(estadoActual))
                    ? ESTADO_LINEA_VIGENTE
                    : estadoActual;

            clienteDAO.ampliarLineaCredito(conn, linea.getIdLinea(), nuevoAprobado, nuevoDisponible, nuevoEstado);
            conn.commit();

            linea.setMontoAprobado(nuevoAprobado);
            linea.setSaldoDisponible(nuevoDisponible);
            linea.setEstadoLinea(nuevoEstado);
            return linea;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    /**
     * Evalúa crédito y stock disponible para registrar un pedido B2B como APROBADO o RECHAZADO.
     *
     * @param usuario usuario operador que registra el pedido
     * @param idCliente cliente mayorista solicitante
     * @param idTanque tanque/producto seleccionado
     * @param volumenSolicitado volumen en galones
     * @param precioUnitario precio unitario por galón
     * @return solicitud de pedido persistida con su estado final y motivo en memoria si fue rechazada
     * @throws SQLException error en la base de datos
     */
    public SolicitudPedido registrarSolicitudPedido(Usuario usuario, int idCliente, int idTanque,
            BigDecimal volumenSolicitado, BigDecimal precioUnitario) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeGestionarVentasYClientes(usuario),
                "registrar solicitudes de pedidos B2B");

        if (volumenSolicitado == null || volumenSolicitado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El volumen solicitado debe ser mayor a cero.");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor a cero.");
        }

        BigDecimal montoEstimado = volumenSolicitado.multiply(precioUnitario)
                .setScale(2, RoundingMode.HALF_UP);

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            LineaCredito linea = clienteDAO.obtenerLineaCreditoParaActualizar(conn, idCliente);
            Tanque tanque = tanqueDAO.obtenerPorIdParaActualizar(conn, idTanque);

            if (tanque == null) {
                throw new IllegalArgumentException("El tanque seleccionado no existe.");
            }

            List<String> motivos = new ArrayList<>();
            validarLineaCredito(linea, montoEstimado, motivos);
            validarStockTanque(tanque, volumenSolicitado, motivos);

            SolicitudPedido pedido = new SolicitudPedido();
            pedido.setIdCliente(idCliente);
            pedido.setIdUsuario(usuario.getIdUsuario());
            pedido.setFechaSolicitud(LocalDateTime.now());
            pedido.setProducto(tanque.getProducto());
            pedido.setVolumenSolicitado(volumenSolicitado.setScale(2, RoundingMode.HALF_UP));
            pedido.setMontoEstimado(montoEstimado);

            if (motivos.isEmpty()) {
                pedido.setEstadoPedido(ESTADO_APROBADO);
                pedidoDAO.insertar(conn, pedido);

                BigDecimal utilizadoActual = valorSeguro(linea.getMontoUtilizado());
                BigDecimal disponibleActual = valorSeguro(linea.getSaldoDisponible());
                BigDecimal nuevoDisponible = disponibleActual.subtract(montoEstimado);
                String nuevoEstadoLinea = nuevoDisponible.compareTo(BigDecimal.ZERO) <= 0
                        ? ESTADO_LINEA_AGOTADA
                        : ESTADO_LINEA_VIGENTE;

                clienteDAO.actualizarSaldoLineaCredito(
                        conn,
                        linea.getIdLinea(),
                        utilizadoActual.add(montoEstimado),
                        nuevoDisponible,
                        nuevoEstadoLinea
                );

                BigDecimal stockDispAnterior = valorSeguro(tanque.getStockDisponible());
                BigDecimal stockResAnterior = valorSeguro(tanque.getStockReservado());
                BigDecimal stockDispNuevo = stockDispAnterior.subtract(volumenSolicitado);
                BigDecimal stockResNuevo = stockResAnterior.add(volumenSolicitado);
                tanqueDAO.actualizarStocks(conn, tanque.getIdTanque(), stockDispNuevo, stockResNuevo);

                MovimientoInventario mov = new MovimientoInventario();
                mov.setIdTanque(tanque.getIdTanque());
                mov.setIdOrden(null);
                mov.setTipoMovimiento(MOVIMIENTO_RESERVA);
                mov.setVolumenMovido(volumenSolicitado);
                mov.setStockAnterior(stockDispAnterior);
                mov.setStockNuevo(stockDispNuevo);
                mov.setFechaHora(LocalDateTime.now());
                tanqueDAO.registrarMovimiento(conn, mov);
            } else {
                pedido.setEstadoPedido(ESTADO_RECHAZADO);
                pedido.setMotivoRechazo(String.join("; ", motivos));
                pedidoDAO.insertar(conn, pedido);
            }

            conn.commit();
            return pedido;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    private void validarLineaCredito(LineaCredito linea, BigDecimal montoEstimado, List<String> motivos) {
        if (linea == null) {
            motivos.add("El cliente no cuenta con línea de crédito registrada");
            return;
        }
        if (!ESTADO_LINEA_VIGENTE.equalsIgnoreCase(linea.getEstadoLinea())) {
            motivos.add("Línea de crédito no vigente (estado: " + linea.getEstadoLinea() + ")");
        }
        BigDecimal disponible = valorSeguro(linea.getSaldoDisponible());
        if (disponible.compareTo(montoEstimado) < 0) {
            motivos.add("Saldo de crédito insuficiente (disponible: S/ " + disponible
                    + ", requerido: S/ " + montoEstimado + ")");
        }
    }

    private void validarStockTanque(Tanque tanque, BigDecimal volumenSolicitado, List<String> motivos) {
        BigDecimal stockDisponible = valorSeguro(tanque.getStockDisponible());
        if (stockDisponible.compareTo(volumenSolicitado) < 0) {
            motivos.add("Stock insuficiente en tanque " + tanque.getCodigoTanque()
                    + " (disponible: " + stockDisponible + " GAL, solicitado: " + volumenSolicitado + " GAL)");
        }
    }

    private BigDecimal valorSeguro(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
