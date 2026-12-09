package com.petroperu.sistema.controlador;

import com.petroperu.sistema.modelo.ClienteMayorista;
import com.petroperu.sistema.modelo.LineaCredito;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.InventarioService;
import com.petroperu.sistema.servicio.VentaService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador MVC para gestión de clientes mayoristas, líneas de crédito y solicitudes de pedidos B2B.
 */
public class PedidoController {

    private final VentaService ventaService;
    private final InventarioService inventarioService;

    public PedidoController() {
        this.ventaService = new VentaService();
        this.inventarioService = new InventarioService();
    }

    public List<ClienteMayorista> listarClientesConCredito() throws SQLException {
        return ventaService.listarClientesConCredito();
    }

    public List<Tanque> listarTanquesDisponibles() throws SQLException {
        return inventarioService.listarTanques();
    }

    public List<SolicitudPedido> listarHistorialPedidos() throws SQLException {
        return ventaService.listarHistorialPedidos();
    }

    public ClienteMayorista registrarNuevoCliente(Usuario usuario, String ruc, String razonSocial,
            String direccionFiscal, String telefono, String emailContacto,
            BigDecimal creditoInicial) throws SQLException {
        return ventaService.registrarNuevoCliente(
                usuario, ruc, razonSocial, direccionFiscal, telefono, emailContacto, creditoInicial);
    }

    public LineaCredito recargarAmpliarCredito(Usuario usuario, int idCliente,
            BigDecimal montoAdicional) throws SQLException {
        return ventaService.recargarAmpliarCredito(usuario, idCliente, montoAdicional);
    }

    public SolicitudPedido registrarPedido(Usuario usuario, int idCliente, int idTanque,
            BigDecimal volumenSolicitado, BigDecimal precioUnitario) throws SQLException {
        return ventaService.registrarSolicitudPedido(
                usuario, idCliente, idTanque, volumenSolicitado, precioUnitario);
    }
}
