package com.petroperu.sistema.controlador;

import com.petroperu.sistema.modelo.MovimientoInventario;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.InventarioService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador MVC para el monitoreo de inventario, ingreso de combustible, nuevos tanques y kárdex.
 */
public class TanqueController {

    private final InventarioService inventarioService;

    public TanqueController() {
        this.inventarioService = new InventarioService();
    }

    public List<Tanque> listarTanques() throws SQLException {
        return inventarioService.listarTanques();
    }

    public List<Tanque> detectarAlertas(List<Tanque> tanques) {
        return inventarioService.detectarAlertasStockMinimo(tanques);
    }

    public List<MovimientoInventario> listarMovimientosKardex() throws SQLException {
        return inventarioService.listarMovimientosKardex();
    }

    public Tanque registrarIngresoOAjuste(Usuario usuario, int idTanque, String tipoOperacion,
            BigDecimal volumenGal, BigDecimal temperaturaF, BigDecimal densidadApi) throws SQLException {
        return inventarioService.registrarIngresoOAjuste(
                usuario, idTanque, tipoOperacion, volumenGal, temperaturaF, densidadApi);
    }

    public Tanque registrarNuevoTanque(Usuario usuario, String codigoTanque, String producto,
            BigDecimal capacidadTotal, BigDecimal stockInicial, BigDecimal stockMinimo) throws SQLException {
        return inventarioService.registrarNuevoTanque(
                usuario, codigoTanque, producto, capacidadTotal, stockInicial, stockMinimo);
    }
}
