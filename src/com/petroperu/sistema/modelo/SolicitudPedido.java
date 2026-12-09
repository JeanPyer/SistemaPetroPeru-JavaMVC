package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa una solicitud de pedido B2B (tabla SOLICITUD_PEDIDO).
 */
public class SolicitudPedido {

    private int idSolicitud;
    private String codigoPedido;
    private int idCliente;
    private int idUsuario;
    private LocalDateTime fechaSolicitud;
    private String producto;
    private BigDecimal volumenSolicitado;
    private BigDecimal montoEstimado;
    private String estadoPedido;

    // Campos descriptivos para visualización y trazabilidad en UI
    private String rucCliente;
    private String razonSocialCliente;
    private String direccionCliente;
    private String motivoRechazo;

    public SolicitudPedido() {
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(int idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public String getCodigoPedido() {
        return codigoPedido;
    }

    public void setCodigoPedido(String codigoPedido) {
        this.codigoPedido = codigoPedido;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public BigDecimal getVolumenSolicitado() {
        return volumenSolicitado;
    }

    public void setVolumenSolicitado(BigDecimal volumenSolicitado) {
        this.volumenSolicitado = volumenSolicitado;
    }

    public BigDecimal getMontoEstimado() {
        return montoEstimado;
    }

    public void setMontoEstimado(BigDecimal montoEstimado) {
        this.montoEstimado = montoEstimado;
    }

    public String getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(String estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public String getRucCliente() {
        return rucCliente;
    }

    public void setRucCliente(String rucCliente) {
        this.rucCliente = rucCliente;
    }

    public String getRazonSocialCliente() {
        return razonSocialCliente;
    }

    public void setRazonSocialCliente(String razonSocialCliente) {
        this.razonSocialCliente = razonSocialCliente;
    }

    public String getDireccionCliente() {
        return direccionCliente;
    }

    public void setDireccionCliente(String direccionCliente) {
        this.direccionCliente = direccionCliente;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    @Override
    public String toString() {
        return codigoPedido + " | " + (razonSocialCliente != null ? razonSocialCliente : "Cliente #" + idCliente)
                + " | " + producto + " (" + volumenSolicitado + " GAL)";
    }
}
