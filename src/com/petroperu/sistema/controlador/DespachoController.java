package com.petroperu.sistema.controlador;

import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.OrdenDespacho;
import com.petroperu.sistema.modelo.Pesaje;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.DespachoService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador MVC para el flujo de despacho en 3 pasos:
 * programación de cisterna, pesaje en balanza y emisión de guía electrónica.
 */
public class DespachoController {

    private final DespachoService despachoService;

    public DespachoController() {
        this.despachoService = new DespachoService();
    }

    public List<SolicitudPedido> listarPedidosAprobados() throws SQLException {
        return despachoService.listarPedidosAprobadosParaDespacho();
    }

    public List<OrdenDespacho> listarOrdenesProgramadas() throws SQLException {
        return despachoService.listarOrdenesProgramadas();
    }

    public List<OrdenDespacho> listarOrdenesLlenadoConcluido() throws SQLException {
        return despachoService.listarOrdenesLlenadoConcluido();
    }

    public List<OrdenDespacho> listarTodasLasOrdenes() throws SQLException {
        return despachoService.listarTodasLasOrdenes();
    }

    public OrdenDespacho programarCisterna(Usuario usuario, int idSolicitud,
            String placaCisterna, String conductorDni, String conductorNombre) throws SQLException {
        return despachoService.programarOrdenDespacho(
                usuario, idSolicitud, placaCisterna, conductorDni, conductorNombre);
    }

    public Pesaje registrarPesajeYConfirmarLlenado(Usuario usuario, int idOrden,
            BigDecimal pesoInicialKg, BigDecimal pesoFinalKg) throws SQLException {
        return despachoService.registrarPesajeYConfirmarLlenado(
                usuario, idOrden, pesoInicialKg, pesoFinalKg);
    }

    public GuiaRemision emitirGuiaRemisionElectronica(Usuario usuario, int idOrden) throws SQLException {
        return despachoService.emitirGuiaRemisionElectronica(usuario, idOrden);
    }

    public GuiaRemision obtenerGuiaPorOrden(int idOrden) throws SQLException {
        return despachoService.obtenerGuiaPorOrden(idOrden);
    }
}
