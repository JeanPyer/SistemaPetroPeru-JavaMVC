package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa una orden de despacho de cisterna (tabla ORDEN_DESPACHO).
 */
public class OrdenDespacho {

    private int idOrden;
    private String codigoOrden;
    private int idSolicitud;
    private int idTanque;
    private String placaCisterna;
    private String conductorDni;
    private String conductorNombre;
    private BigDecimal volumenAutorizado;
    private LocalDateTime fechaProgramacion;
    private String estadoOrden;

    // Campos descriptivos obtenidos mediante JOIN
    private String codigoPedido;
    private String razonSocialCliente;
    private String rucCliente;
    private String direccionCliente;
    private String producto;
    private String codigoTanque;

    public OrdenDespacho() {
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public void setCodigoOrden(String codigoOrden) {
        this.codigoOrden = codigoOrden;
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(int idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public int getIdTanque() {
        return idTanque;
    }

    public void setIdTanque(int idTanque) {
        this.idTanque = idTanque;
    }

    public String getPlacaCisterna() {
        return placaCisterna;
    }

    public void setPlacaCisterna(String placaCisterna) {
        this.placaCisterna = placaCisterna;
    }

    public String getConductorDni() {
        return conductorDni;
    }

    public void setConductorDni(String conductorDni) {
        this.conductorDni = conductorDni;
    }

    public String getConductorNombre() {
        return conductorNombre;
    }

    public void setConductorNombre(String conductorNombre) {
        this.conductorNombre = conductorNombre;
    }

    public BigDecimal getVolumenAutorizado() {
        return volumenAutorizado;
    }

    public void setVolumenAutorizado(BigDecimal volumenAutorizado) {
        this.volumenAutorizado = volumenAutorizado;
    }

    public LocalDateTime getFechaProgramacion() {
        return fechaProgramacion;
    }

    public void setFechaProgramacion(LocalDateTime fechaProgramacion) {
        this.fechaProgramacion = fechaProgramacion;
    }

    public String getEstadoOrden() {
        return estadoOrden;
    }

    public void setEstadoOrden(String estadoOrden) {
        this.estadoOrden = estadoOrden;
    }

    public String getCodigoPedido() {
        return codigoPedido;
    }

    public void setCodigoPedido(String codigoPedido) {
        this.codigoPedido = codigoPedido;
    }

    public String getRazonSocialCliente() {
        return razonSocialCliente;
    }

    public void setRazonSocialCliente(String razonSocialCliente) {
        this.razonSocialCliente = razonSocialCliente;
    }

    public String getRucCliente() {
        return rucCliente;
    }

    public void setRucCliente(String rucCliente) {
        this.rucCliente = rucCliente;
    }

    public String getDireccionCliente() {
        return direccionCliente;
    }

    public void setDireccionCliente(String direccionCliente) {
        this.direccionCliente = direccionCliente;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public String getCodigoTanque() {
        return codigoTanque;
    }

    public void setCodigoTanque(String codigoTanque) {
        this.codigoTanque = codigoTanque;
    }

    @Override
    public String toString() {
        return codigoOrden + " | Placa: " + placaCisterna + " | " + (producto != null ? producto : "");
    }
}
