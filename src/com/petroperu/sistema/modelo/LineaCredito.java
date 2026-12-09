package com.petroperu.sistema.modelo;

import java.math.BigDecimal;

/**
 * Representa la línea de crédito de un cliente mayorista (tabla LINEA_CREDITO).
 */
public class LineaCredito {

    private int idLinea;
    private int idCliente;
    private BigDecimal montoAprobado;
    private BigDecimal montoUtilizado;
    private BigDecimal saldoDisponible;
    private String estadoLinea;

    public LineaCredito() {
    }

    public LineaCredito(int idLinea, int idCliente, BigDecimal montoAprobado,
            BigDecimal montoUtilizado, BigDecimal saldoDisponible, String estadoLinea) {
        this.idLinea = idLinea;
        this.idCliente = idCliente;
        this.montoAprobado = montoAprobado;
        this.montoUtilizado = montoUtilizado;
        this.saldoDisponible = saldoDisponible;
        this.estadoLinea = estadoLinea;
    }

    public int getIdLinea() {
        return idLinea;
    }

    public void setIdLinea(int idLinea) {
        this.idLinea = idLinea;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public BigDecimal getMontoAprobado() {
        return montoAprobado;
    }

    public void setMontoAprobado(BigDecimal montoAprobado) {
        this.montoAprobado = montoAprobado;
    }

    public BigDecimal getMontoUtilizado() {
        return montoUtilizado;
    }

    public void setMontoUtilizado(BigDecimal montoUtilizado) {
        this.montoUtilizado = montoUtilizado;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public void setSaldoDisponible(BigDecimal saldoDisponible) {
        this.saldoDisponible = saldoDisponible;
    }

    public String getEstadoLinea() {
        return estadoLinea;
    }

    public void setEstadoLinea(String estadoLinea) {
        this.estadoLinea = estadoLinea;
    }
}
