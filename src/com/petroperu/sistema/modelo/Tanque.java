package com.petroperu.sistema.modelo;

import java.math.BigDecimal;

/**
 * Representa un tanque de almacenamiento de combustible (tabla TANQUE).
 */
public class Tanque {

    private int idTanque;
    private String codigoTanque;
    private String producto;
    private BigDecimal capacidadTotal;
    private BigDecimal stockDisponible;
    private BigDecimal stockReservado;
    private BigDecimal stockMinimo;
    private String estadoTanque;

    public Tanque() {
    }

    public Tanque(int idTanque, String codigoTanque, String producto,
            BigDecimal capacidadTotal, BigDecimal stockDisponible,
            BigDecimal stockReservado, BigDecimal stockMinimo, String estadoTanque) {
        this.idTanque = idTanque;
        this.codigoTanque = codigoTanque;
        this.producto = producto;
        this.capacidadTotal = capacidadTotal;
        this.stockDisponible = stockDisponible;
        this.stockReservado = stockReservado;
        this.stockMinimo = stockMinimo;
        this.estadoTanque = estadoTanque;
    }

    public int getIdTanque() {
        return idTanque;
    }

    public void setIdTanque(int idTanque) {
        this.idTanque = idTanque;
    }

    public String getCodigoTanque() {
        return codigoTanque;
    }

    public void setCodigoTanque(String codigoTanque) {
        this.codigoTanque = codigoTanque;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public BigDecimal getCapacidadTotal() {
        return capacidadTotal;
    }

    public void setCapacidadTotal(BigDecimal capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    public BigDecimal getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(BigDecimal stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    public BigDecimal getStockReservado() {
        return stockReservado;
    }

    public void setStockReservado(BigDecimal stockReservado) {
        this.stockReservado = stockReservado;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getEstadoTanque() {
        return estadoTanque;
    }

    public void setEstadoTanque(String estadoTanque) {
        this.estadoTanque = estadoTanque;
    }

    public boolean isEnAlertaStockMinimo() {
        if (stockDisponible == null || stockMinimo == null) {
            return false;
        }
        return stockDisponible.compareTo(stockMinimo) <= 0;
    }

    @Override
    public String toString() {
        String disp = stockDisponible != null ? stockDisponible.toPlainString() : "0";
        return codigoTanque + " - " + producto + " (Disp: " + disp + " GAL)";
    }
}
