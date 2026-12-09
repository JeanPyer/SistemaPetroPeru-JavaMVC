package com.petroperu.sistema.modelo;

import java.math.BigDecimal;

/**
 * DTO resumen de indicadores operativos calculados en vivo desde MySQL (RF06).
 */
public class ReporteResumen {

    private int totalPedidosAprobados;
    private int totalPedidosRechazados;
    private int totalPedidosFacturados;
    private BigDecimal volumenTotalDespachadoGal;
    private int totalGuiasEmitidas;
    private int tanquesEnAlerta;

    public ReporteResumen() {
        this.volumenTotalDespachadoGal = BigDecimal.ZERO;
    }

    public int getTotalPedidosAprobados() {
        return totalPedidosAprobados;
    }

    public void setTotalPedidosAprobados(int totalPedidosAprobados) {
        this.totalPedidosAprobados = totalPedidosAprobados;
    }

    public int getTotalPedidosRechazados() {
        return totalPedidosRechazados;
    }

    public void setTotalPedidosRechazados(int totalPedidosRechazados) {
        this.totalPedidosRechazados = totalPedidosRechazados;
    }

    public int getTotalPedidosFacturados() {
        return totalPedidosFacturados;
    }

    public void setTotalPedidosFacturados(int totalPedidosFacturados) {
        this.totalPedidosFacturados = totalPedidosFacturados;
    }

    public BigDecimal getVolumenTotalDespachadoGal() {
        return volumenTotalDespachadoGal;
    }

    public void setVolumenTotalDespachadoGal(BigDecimal volumenTotalDespachadoGal) {
        this.volumenTotalDespachadoGal = volumenTotalDespachadoGal;
    }

    public int getTotalGuiasEmitidas() {
        return totalGuiasEmitidas;
    }

    public void setTotalGuiasEmitidas(int totalGuiasEmitidas) {
        this.totalGuiasEmitidas = totalGuiasEmitidas;
    }

    public int getTanquesEnAlerta() {
        return tanquesEnAlerta;
    }

    public void setTanquesEnAlerta(int tanquesEnAlerta) {
        this.tanquesEnAlerta = tanquesEnAlerta;
    }
}
