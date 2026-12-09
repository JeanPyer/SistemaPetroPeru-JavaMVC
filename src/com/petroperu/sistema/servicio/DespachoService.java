package com.petroperu.sistema.servicio;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.dao.DespachoDAO;
import com.petroperu.sistema.dao.GuiaRemisionDAO;
import com.petroperu.sistema.dao.PedidoDAO;
import com.petroperu.sistema.dao.TanqueDAO;
import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.MovimientoInventario;
import com.petroperu.sistema.modelo.OrdenDespacho;
import com.petroperu.sistema.modelo.Pesaje;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio del flujo de despacho en 3 pasos con validación RBAC:
 * Paso 1 (DESPACHADOR/ADMIN): Programación de cisterna (PROGRAMADA)
 * Paso 2 (DESPACHADOR/ADMIN): Registro de pesaje y validación +/-5% CU03 (LLENADO_CONCLUIDO)
 * Paso 3 (FACTURADOR/ADMIN): Emisión de Guía de Remisión Electrónica y descarga de stock (DESPACHADA / FACTURADO)
 */
public class DespachoService {

    public static final BigDecimal FACTOR_DENSIDAD_GALON = new BigDecimal("3.2");
    public static final BigDecimal TOLERANCIA_PORCENTAJE = new BigDecimal("0.05");

    public static final String ESTADO_ORDEN_PROGRAMADA = "PROGRAMADA";
    public static final String ESTADO_ORDEN_LLENADO_CONCLUIDO = "LLENADO_CONCLUIDO";
    public static final String ESTADO_ORDEN_DESPACHADA = "DESPACHADA";
    public static final String ESTADO_PEDIDO_FACTURADO = "FACTURADO";
    public static final String MOVIMIENTO_DESPACHO = "DESPACHO";
    public static final String ESTADO_GUIA_EMITIDA = "EMITIDA";

    private final PedidoDAO pedidoDAO;
    private final DespachoDAO despachoDAO;
    private final TanqueDAO tanqueDAO;
    private final GuiaRemisionDAO guiaRemisionDAO;

    public DespachoService() {
        this.pedidoDAO = new PedidoDAO();
        this.despachoDAO = new DespachoDAO();
        this.tanqueDAO = new TanqueDAO();
        this.guiaRemisionDAO = new GuiaRemisionDAO();
    }

    public List<SolicitudPedido> listarPedidosAprobadosParaDespacho() throws SQLException {
        return pedidoDAO.listarAprobadosSinOrden();
    }

    public List<OrdenDespacho> listarOrdenesProgramadas() throws SQLException {
        return despachoDAO.listarOrdenesPorEstado(ESTADO_ORDEN_PROGRAMADA);
    }

    public List<OrdenDespacho> listarOrdenesLlenadoConcluido() throws SQLException {
        return despachoDAO.listarOrdenesPorEstado(ESTADO_ORDEN_LLENADO_CONCLUIDO);
    }

    public List<OrdenDespacho> listarTodasLasOrdenes() throws SQLException {
        return despachoDAO.listarTodasLasOrdenes();
    }

    public GuiaRemision obtenerGuiaPorOrden(int idOrden) throws SQLException {
        return guiaRemisionDAO.obtenerPorOrden(idOrden);
    }

    /**
     * Paso 1: Programa una orden de despacho para un pedido aprobado (estado PROGRAMADA).
     *
     * @param usuario usuario que ejecuta la programación
     * @param idSolicitud identificador del pedido aprobado
     * @param placaCisterna placa del camión cisterna
     * @param conductorDni DNI del conductor (8 dígitos)
     * @param conductorNombre nombres y apellidos del conductor
     * @return orden de despacho registrada
     * @throws SQLException error de acceso a datos
     */
    public OrdenDespacho programarOrdenDespacho(Usuario usuario, int idSolicitud,
            String placaCisterna, String conductorDni, String conductorNombre) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeProgramarYPesarDespacho(usuario),
                "programar cisternas de despacho");

        if (placaCisterna == null || placaCisterna.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la placa de la cisterna.");
        }
        if (conductorDni == null || !conductorDni.trim().matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI del conductor debe contener exactamente 8 dígitos.");
        }
        if (conductorNombre == null || conductorNombre.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre del conductor.");
        }

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            SolicitudPedido pedido = pedidoDAO.obtenerPorId(conn, idSolicitud);
            if (pedido == null) {
                throw new IllegalArgumentException("El pedido seleccionado no existe.");
            }
            if (!VentaService.ESTADO_APROBADO.equalsIgnoreCase(pedido.getEstadoPedido())) {
                throw new IllegalStateException("Solo se pueden programar pedidos en estado APROBADO.");
            }

            Tanque tanque = tanqueDAO.buscarPorProducto(conn, pedido.getProducto());
            if (tanque == null) {
                throw new IllegalStateException("No existe un tanque registrado para el producto: " + pedido.getProducto());
            }

            OrdenDespacho orden = new OrdenDespacho();
            orden.setIdSolicitud(idSolicitud);
            orden.setIdTanque(tanque.getIdTanque());
            orden.setPlacaCisterna(placaCisterna.trim().toUpperCase());
            orden.setConductorDni(conductorDni.trim());
            orden.setConductorNombre(conductorNombre.trim());
            orden.setVolumenAutorizado(pedido.getVolumenSolicitado());
            orden.setFechaProgramacion(LocalDateTime.now());
            orden.setEstadoOrden(ESTADO_ORDEN_PROGRAMADA);

            despachoDAO.insertarOrden(conn, orden);
            conn.commit();
            return orden;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    /**
     * Paso 2: Registra el pesaje inicial/final en balanza sobre una orden PROGRAMADA,
     * valida la tolerancia de +/- 5% (CU03) respecto al volumen autorizado y cambia el estado a LLENADO_CONCLUIDO.
     *
     * @param usuario usuario despachador que registra el pesaje
     * @param idOrden identificador de la orden programada
     * @param pesoInicialKg peso tara inicial en kg
     * @param pesoFinalKg peso bruto final en kg
     * @return pesaje registrado
     * @throws SQLException error de acceso a datos
     */
    public Pesaje registrarPesajeYConfirmarLlenado(Usuario usuario, int idOrden,
            BigDecimal pesoInicialKg, BigDecimal pesoFinalKg) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeProgramarYPesarDespacho(usuario),
                "registrar pesaje y confirmar llenado");

        if (pesoInicialKg == null || pesoInicialKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El peso inicial (tara) debe ser mayor a cero.");
        }
        if (pesoFinalKg == null || pesoFinalKg.compareTo(pesoInicialKg) <= 0) {
            throw new IllegalArgumentException("El peso final debe ser mayor al peso inicial.");
        }

        BigDecimal pesoNetoKg = pesoFinalKg.subtract(pesoInicialKg).setScale(2, RoundingMode.HALF_UP);
        BigDecimal volumenCalculadoGal = pesoNetoKg.divide(FACTOR_DENSIDAD_GALON, 2, RoundingMode.HALF_UP);

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            OrdenDespacho orden = despachoDAO.obtenerOrdenPorId(conn, idOrden);
            if (orden == null) {
                throw new IllegalArgumentException("La orden de despacho no existe.");
            }
            if (!ESTADO_ORDEN_PROGRAMADA.equalsIgnoreCase(orden.getEstadoOrden())) {
                throw new IllegalStateException("La orden " + orden.getCodigoOrden()
                        + " debe estar en estado PROGRAMADA (actual: " + orden.getEstadoOrden() + ").");
            }

            BigDecimal volumenAutorizado = orden.getVolumenAutorizado();
            if (volumenAutorizado != null && volumenAutorizado.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal diferencia = volumenCalculadoGal.subtract(volumenAutorizado).abs();
                BigDecimal ratioDesviacion = diferencia.divide(volumenAutorizado, 6, RoundingMode.HALF_UP);
                if (ratioDesviacion.compareTo(TOLERANCIA_PORCENTAJE) > 0) {
                    BigDecimal pct = ratioDesviacion.multiply(new BigDecimal("100"))
                            .setScale(2, RoundingMode.HALF_UP);
                    throw new IllegalStateException(
                            "ALERTA DE AUDITORÍA (CU03): Desviación del " + pct + "% fuera de la tolerancia de +/- 5%.\n"
                            + "Volumen autorizado: " + volumenAutorizado + " GAL | Volumen calculado: "
                            + volumenCalculadoGal + " GAL.\nEl guardado fue bloqueado.");
                }
            }

            LocalDateTime ahora = LocalDateTime.now();
            Pesaje pesaje = new Pesaje();
            pesaje.setIdOrden(idOrden);
            pesaje.setIdUsuario(usuario.getIdUsuario());
            pesaje.setPesoInicialKg(pesoInicialKg.setScale(2, RoundingMode.HALF_UP));
            pesaje.setPesoFinalKg(pesoFinalKg.setScale(2, RoundingMode.HALF_UP));
            pesaje.setPesoNetoKg(pesoNetoKg);
            pesaje.setVolumenCalculadoGal(volumenCalculadoGal);
            pesaje.setFechaHoraIngreso(orden.getFechaProgramacion() != null ? orden.getFechaProgramacion() : ahora);
            pesaje.setFechaHoraSalida(ahora);
            despachoDAO.insertarPesaje(conn, pesaje);

            despachoDAO.actualizarEstadoOrden(conn, idOrden, ESTADO_ORDEN_LLENADO_CONCLUIDO);

            conn.commit();
            return pesaje;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    /**
     * Paso 3: Emite la Guía de Remisión Electrónica para una orden en estado LLENADO_CONCLUIDO,
     * descuenta stock_reservado del tanque, registra movimiento DESPACHO y actualiza orden a DESPACHADA y pedido a FACTURADO.
     *
     * @param usuario usuario facturador o administrador
     * @param idOrden identificador de la orden con llenado concluido
     * @return Guía de Remisión Electrónica emitida
     * @throws SQLException error de acceso a datos
     */
    public GuiaRemision emitirGuiaRemisionElectronica(Usuario usuario, int idOrden) throws SQLException {
        PermisoService.validarPermiso(
                PermisoService.puedeEmitirGuiaRemision(usuario),
                "emitir guías de remisión electrónicas");

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            OrdenDespacho orden = despachoDAO.obtenerOrdenPorId(conn, idOrden);
            if (orden == null) {
                throw new IllegalArgumentException("La orden de despacho no existe.");
            }
            if (!ESTADO_ORDEN_LLENADO_CONCLUIDO.equalsIgnoreCase(orden.getEstadoOrden())) {
                throw new IllegalStateException("La orden " + orden.getCodigoOrden()
                        + " debe encontrarse en estado LLENADO_CONCLUIDO (actual: " + orden.getEstadoOrden() + ").");
            }

            Pesaje pesaje = despachoDAO.obtenerPesajePorOrden(conn, idOrden);
            if (pesaje == null || pesaje.getVolumenCalculadoGal() == null) {
                throw new IllegalStateException("No existe un pesaje válido registrado para la orden " + orden.getCodigoOrden());
            }

            BigDecimal volumenDespachado = pesaje.getVolumenCalculadoGal();
            BigDecimal pesoNetoKg = pesaje.getPesoNetoKg();

            Tanque tanque = tanqueDAO.obtenerPorIdParaActualizar(conn, orden.getIdTanque());
            if (tanque == null) {
                throw new IllegalStateException("No se encontró el tanque asociado a la orden.");
            }

            BigDecimal stockDispAnterior = valorSeguro(tanque.getStockDisponible());
            BigDecimal stockResAnterior = valorSeguro(tanque.getStockReservado());
            BigDecimal stockDispNuevo = stockDispAnterior;
            BigDecimal stockResNuevo;

            if (stockResAnterior.compareTo(volumenDespachado) >= 0) {
                stockResNuevo = stockResAnterior.subtract(volumenDespachado);
            } else {
                BigDecimal excedente = volumenDespachado.subtract(stockResAnterior);
                if (stockDispAnterior.compareTo(excedente) < 0) {
                    throw new IllegalStateException("Stock físico insuficiente en tanque " + tanque.getCodigoTanque()
                            + " para cubrir el volumen calculado (" + volumenDespachado + " GAL).");
                }
                stockResNuevo = BigDecimal.ZERO;
                stockDispNuevo = stockDispAnterior.subtract(excedente);
            }
            tanqueDAO.actualizarStocks(conn, tanque.getIdTanque(), stockDispNuevo, stockResNuevo);

            LocalDateTime ahora = LocalDateTime.now();

            MovimientoInventario mov = new MovimientoInventario();
            mov.setIdTanque(tanque.getIdTanque());
            mov.setIdOrden(idOrden);
            mov.setTipoMovimiento(MOVIMIENTO_DESPACHO);
            mov.setVolumenMovido(volumenDespachado);
            mov.setStockAnterior(stockResAnterior);
            mov.setStockNuevo(stockResNuevo);
            mov.setFechaHora(ahora);
            tanqueDAO.registrarMovimiento(conn, mov);

            String correlativo = guiaRemisionDAO.generarSiguienteCorrelativo(conn);
            GuiaRemision guia = new GuiaRemision();
            guia.setIdOrden(idOrden);
            guia.setNumeroGuiaE(correlativo);
            guia.setFechaEmision(ahora);
            guia.setVolumenDespachado(volumenDespachado);
            guia.setHashSunat(UUID.randomUUID().toString());
            guia.setEstadoEmision(ESTADO_GUIA_EMITIDA);

            guia.setRucDestinatario(orden.getRucCliente());
            guia.setRazonSocialDestinatario(orden.getRazonSocialCliente());
            guia.setDireccionLlegada(orden.getDireccionCliente());
            guia.setPlacaCisterna(orden.getPlacaCisterna());
            guia.setConductorDni(orden.getConductorDni());
            guia.setConductorNombre(orden.getConductorNombre());
            guia.setProducto(orden.getProducto());
            guia.setPesoNetoKg(pesoNetoKg);

            guiaRemisionDAO.insertar(conn, guia);

            despachoDAO.actualizarEstadoOrden(conn, idOrden, ESTADO_ORDEN_DESPACHADA);
            pedidoDAO.actualizarEstado(conn, orden.getIdSolicitud(), ESTADO_PEDIDO_FACTURADO);

            conn.commit();
            return guia;
        } catch (SQLException | RuntimeException ex) {
            ConexionBD.rollbackSilencioso(conn);
            throw ex;
        } finally {
            ConexionBD.cerrarConexionTransaccional(conn);
        }
    }

    private BigDecimal valorSeguro(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
