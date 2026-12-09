package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa la Guía de Remisión Electrónica emitida al despachar (tabla GUIA_REMISION).
 */
public class GuiaRemision {

    private int idGuia;
    private int idOrden;
    private String numeroGuiaE;
    private LocalDateTime fechaEmision;
    private BigDecimal volumenDespachado;
    private String hashSunat;
    private String estadoEmision;

    // Campos descriptivos para presentación en pantalla (obtenidos por JOIN / contexto)
    private String rucDestinatario;
    private String razonSocialDestinatario;
    private String direccionLlegada;
    private String placaCisterna;
    private String conductorDni;
    private String conductorNombre;
    private String producto;
    private BigDecimal pesoNetoKg;

    public GuiaRemision() {
    }

    public int getIdGuia() {
        return idGuia;
    }

    public void setIdGuia(int idGuia) {
        this.idGuia = idGuia;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getNumeroGuiaE() {
        return numeroGuiaE;
    }

    public void setNumeroGuiaE(String numeroGuiaE) {
        this.numeroGuiaE = numeroGuiaE;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public BigDecimal getVolumenDespachado() {
        return volumenDespachado;
    }

    public void setVolumenDespachado(BigDecimal volumenDespachado) {
        this.volumenDespachado = volumenDespachado;
    }

    public String getHashSunat() {
        return hashSunat;
    }

    public void setHashSunat(String hashSunat) {
        this.hashSunat = hashSunat;
    }

    public String getEstadoEmision() {
        return estadoEmision;
    }

    public void setEstadoEmision(String estadoEmision) {
        this.estadoEmision = estadoEmision;
    }

    public String getRucDestinatario() {
        return rucDestinatario;
    }

    public void setRucDestinatario(String rucDestinatario) {
        this.rucDestinatario = rucDestinatario;
    }

    public String getRazonSocialDestinatario() {
        return razonSocialDestinatario;
    }

    public void setRazonSocialDestinatario(String razonSocialDestinatario) {
        this.razonSocialDestinatario = razonSocialDestinatario;
    }

    public String getDireccionLlegada() {
        return direccionLlegada;
    }

    public void setDireccionLlegada(String direccionLlegada) {
        this.direccionLlegada = direccionLlegada;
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

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public BigDecimal getPesoNetoKg() {
        return pesoNetoKg;
    }

    public void setPesoNetoKg(BigDecimal pesoNetoKg) {
        this.pesoNetoKg = pesoNetoKg;
    }
}
