package com.petroperu.sistema.servicio;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.dao.FichaStockDAO;
import com.petroperu.sistema.dao.TanqueDAO;
import com.petroperu.sistema.modelo.FichaStock;
import com.petroperu.sistema.modelo.MovimientoInventario;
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
 * Servicio de inventario dinámico, reabastecimiento, ficha de stock y alertas automáticas.
 */
public class InventarioService {

    public static final String TIPO_INGRESO = "INGRESO";
    public static final String TIPO_AJUSTE = "AJUSTE";

    private final TanqueDAO tanqueDAO;
    private final FichaStockDAO fichaStockDAO;

    public InventarioService() {
        this.tanqueDAO = new TanqueDAO();
        this.fichaStockDAO = new FichaStockDAO();
    }

    /**
     * Obtiene la lista actualizada de todos los tanques registrados.
     *
     * @return lista de tanques
     * @throws SQLException error de acceso a datos
     */
    public List<Tanque> listarTanques() throws SQLException {
        return tanqueDAO.listarTodos();
    }

    /**
     * Lista el Kárdex completo de movimientos de inventario.
     *
     * @return lista de movimientos
     * @throws SQLException error de acceso a datos
     */
    public List<MovimientoInventario> listarMovimientosKardex() throws SQLException {
        return tanqueDAO.listarMovimientos();
    }

    /**
     * Filtra los tanques que presentan alerta de stock mínimo (stock_disponible <= stock_minimo).
     *
     * @param tanques lista de tanques evaluados
     * @return lista de tanques en alerta
     */
    public List<Tanque> detectarAlertasStockMinimo(List<Tanque> tanques) {
        List<Tanque> alertas = new ArrayList<>();
        if (tanques == null) {
            return alertas;
        }
        for (Tanque t : tanques) {
            if (t.isEnAlertaStockMinimo()) {
                alertas.add(t);
            }
        }
        return alertas;
    }

    /**
     * Consulta los tanques y devuelve aquellos con stock disponible igual o menor al mínimo.
     *
     * @return tanques en alerta
     * @throws SQLException error de acceso a datos
     */
    public List<Tanque> obtenerAlertasStockMinimo() throws SQLException {
        return detectarAlertasStockMinimo(listarTanques());
    }

    /**
     * Registra un nuevo tanque de almacenamiento en la tabla TANQUE.
     *
     * @param usuario usuario que ejecuta la operación
     * @param codigoTanque código único del tanque
     * @param producto nombre del combustible
     * @param capacidadTotal capacidad máxima en galones
     * @param stockInicial stock disponible inicial en galones
     * @param stockMinimo umbral de alerta en galones
     * @return tanque creado
     * @throws SQLException error de acceso a datos
     */
    public Tanque registrarNuevoTanque(Usuario usuario, String codigoTanque, String producto,
            BigDecimal capacidadTotal, BigDecimal stockInicial, BigDecimal stockMinimo) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeGestionarInventario(usuario),
                "registrar nuevos tanques de combustible");

        if (codigoTanque == null || codigoTanque.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el código del tanque.");
        }
        if (producto == null || producto.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre del producto.");
        }
        if (capacidadTotal == null || capacidadTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La capacidad total debe ser mayor a cero.");
        }
        if (stockInicial == null || stockInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        if (stockMinimo == null || stockMinimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        }
        if (stockInicial.compareTo(capacidadTotal) > 0) {
            throw new IllegalArgumentException("El stock inicial no puede superar la capacidad total del tanque.");
        }

        String codigoLimpio = codigoTanque.trim().toUpperCase();
        if (tanqueDAO.existeCodigoTanque(codigoLimpio)) {
            throw new IllegalArgumentException("Ya existe un tanque registrado con el código " + codigoLimpio + ".");
        }

        Tanque tanque = new Tanque();
        tanque.setCodigoTanque(codigoLimpio);
        tanque.setProducto(producto.trim());
        tanque.setCapacidadTotal(capacidadTotal.setScale(2, RoundingMode.HALF_UP));
        tanque.setStockDisponible(stockInicial.setScale(2, RoundingMode.HALF_UP));
        tanque.setStockReservado(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        tanque.setStockMinimo(stockMinimo.setScale(2, RoundingMode.HALF_UP));
        tanque.setEstadoTanque("OPERATIVO");
        return tanqueDAO.insertar(tanque);
    }

    /**
     * Registra un ingreso de combustible (reabastecimiento) o ajuste de inventario,
     * validando permisos RBAC, capacidad total del tanque, FICHA_STOCK y MOVIMIENTO_INVENTARIO.
     *
     * @param usuario operador que registra la operación
     * @param idTanque tanque destino
     * @param tipoOperacion INGRESO o AJUSTE
     * @param volumenGal volumen en galones (para AJUSTE admite positivo o negativo distinto de 0)
     * @param temperaturaF temperatura en grados Fahrenheit
     * @param densidadApi densidad API medida
     * @return tanque actualizado
     * @throws SQLException error de acceso a datos
     */
    public Tanque registrarIngresoOAjuste(Usuario usuario, int idTanque, String tipoOperacion,
            BigDecimal volumenGal, BigDecimal temperaturaF, BigDecimal densidadApi) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeGestionarInventario(usuario),
                "registrar ingresos o ajustes de inventario");

        if (tipoOperacion == null
                || (!TIPO_INGRESO.equalsIgnoreCase(tipoOperacion) && !TIPO_AJUSTE.equalsIgnoreCase(tipoOperacion))) {
            throw new IllegalArgumentException("Tipo de operación inválido. Use INGRESO o AJUSTE.");
        }
        String tipoNorm = tipoOperacion.trim().toUpperCase();

        if (volumenGal == null || volumenGal.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("El volumen debe ser distinto de cero.");
        }
        if (TIPO_INGRESO.equals(tipoNorm) && volumenGal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Para un INGRESO de combustible, el volumen debe ser mayor a cero.");
        }
        if (temperaturaF == null) {
            throw new IllegalArgumentException("Debe ingresar la temperatura en °F.");
        }
        if (densidadApi == null || densidadApi.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La densidad API debe ser mayor a cero.");
        }

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            Tanque tanque = tanqueDAO.obtenerPorIdParaActualizar(conn, idTanque);
            if (tanque == null) {
                throw new IllegalArgumentException("El tanque seleccionado no existe.");
            }

            BigDecimal stockDispAnterior = valorSeguro(tanque.getStockDisponible());
            BigDecimal stockReservado = valorSeguro(tanque.getStockReservado());
            BigDecimal capacidadTotal = valorSeguro(tanque.getCapacidadTotal());
            BigDecimal volumenEscalado = volumenGal.setScale(2, RoundingMode.HALF_UP);
            BigDecimal stockDispNuevo = stockDispAnterior.add(volumenEscalado);

            if (stockDispNuevo.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El ajuste negativo excede el stock disponible actual (" + stockDispAnterior + " GAL).");
            }

            BigDecimal ocupacionProyectada = stockDispNuevo.add(stockReservado);
            if (ocupacionProyectada.compareTo(capacidadTotal) > 0) {
                BigDecimal espacioLibre = capacidadTotal.subtract(stockDispAnterior.add(stockReservado));
                throw new IllegalArgumentException(
                        "Capacidad excedida en tanque " + tanque.getCodigoTanque()
                        + ". Espacio disponible para recibir: " + espacioLibre + " GAL "
                        + "(Capacidad total: " + capacidadTotal + " GAL).");
            }

            // 1. Actualizar TANQUE.stock_disponible
            tanqueDAO.actualizarStocks(conn, idTanque, stockDispNuevo, stockReservado);
            tanque.setStockDisponible(stockDispNuevo);

            LocalDateTime ahora = LocalDateTime.now();

            // 2. Insertar registro técnico en FICHA_STOCK
            FichaStock ficha = new FichaStock();
            ficha.setIdTanque(idTanque);
            ficha.setIdUsuario(usuario.getIdUsuario());
            ficha.setTipoOperacion(tipoNorm);
            ficha.setVolumenGal(volumenEscalado.abs());
            ficha.setTemperaturaF(temperaturaF.setScale(2, RoundingMode.HALF_UP));
            ficha.setDensidadApi(densidadApi.setScale(2, RoundingMode.HALF_UP));
            ficha.setFechaRegistro(ahora);
            fichaStockDAO.insertar(conn, ficha);

            // 3. Registrar movimiento en MOVIMIENTO_INVENTARIO
            MovimientoInventario mov = new MovimientoInventario();
            mov.setIdTanque(idTanque);
            mov.setIdOrden(null);
            mov.setTipoMovimiento(tipoNorm);
            mov.setVolumenMovido(volumenEscalado.abs());
            mov.setStockAnterior(stockDispAnterior);
            mov.setStockNuevo(stockDispNuevo);
            mov.setFechaHora(ahora);
            tanqueDAO.registrarMovimiento(conn, mov);

            conn.commit();
            return tanque;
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
