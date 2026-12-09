package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa la trazabilidad de movimientos de inventario en tanques (tabla MOVIMIENTO_INVENTARIO).
 */
public class MovimientoInventario {

    private int idMovimiento;
    private int idTanque;
    private Integer idOrden;
    private String tipoMovimiento;
    private BigDecimal volumenMovido;
    private BigDecimal stockAnterior;
    private BigDecimal stockNuevo;
    private LocalDateTime fechaHora;

    // Campos descriptivos obtenidos mediante JOIN para el Kárdex
    private String codigoTanque;
    private String producto;

    public MovimientoInventario() {
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public int getIdTanque() {
        return idTanque;
    }

    public void setIdTanque(int idTanque) {
        this.idTanque = idTanque;
    }

    public Integer getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(Integer idOrden) {
        this.idOrden = idOrden;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public BigDecimal getVolumenMovido() {
        return volumenMovido;
    }

    public void setVolumenMovido(BigDecimal volumenMovido) {
        this.volumenMovido = volumenMovido;
    }

    public BigDecimal getStockAnterior() {
        return stockAnterior;
    }

    public void setStockAnterior(BigDecimal stockAnterior) {
        this.stockAnterior = stockAnterior;
    }

    public BigDecimal getStockNuevo() {
        return stockNuevo;
    }

    public void setStockNuevo(BigDecimal stockNuevo) {
        this.stockNuevo = stockNuevo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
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
}
