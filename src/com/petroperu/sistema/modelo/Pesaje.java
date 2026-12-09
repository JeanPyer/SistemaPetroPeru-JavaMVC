package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa el registro de pesaje en balanza de despacho (tabla PESAJE).
 */
public class Pesaje {

    private int idPesaje;
    private int idOrden;
    private int idUsuario;
    private BigDecimal pesoInicialKg;
    private BigDecimal pesoFinalKg;
    private BigDecimal pesoNetoKg;
    private BigDecimal volumenCalculadoGal;
    private LocalDateTime fechaHoraIngreso;
    private LocalDateTime fechaHoraSalida;

    public Pesaje() {
    }

    public int getIdPesaje() {
        return idPesaje;
    }

    public void setIdPesaje(int idPesaje) {
        this.idPesaje = idPesaje;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public BigDecimal getPesoInicialKg() {
        return pesoInicialKg;
    }

    public void setPesoInicialKg(BigDecimal pesoInicialKg) {
        this.pesoInicialKg = pesoInicialKg;
    }

    public BigDecimal getPesoFinalKg() {
        return pesoFinalKg;
    }

    public void setPesoFinalKg(BigDecimal pesoFinalKg) {
        this.pesoFinalKg = pesoFinalKg;
    }

    public BigDecimal getPesoNetoKg() {
        return pesoNetoKg;
    }

    public void setPesoNetoKg(BigDecimal pesoNetoKg) {
        this.pesoNetoKg = pesoNetoKg;
    }

    public BigDecimal getVolumenCalculadoGal() {
        return volumenCalculadoGal;
    }

    public void setVolumenCalculadoGal(BigDecimal volumenCalculadoGal) {
        this.volumenCalculadoGal = volumenCalculadoGal;
    }

    public LocalDateTime getFechaHoraIngreso() {
        return fechaHoraIngreso;
    }

    public void setFechaHoraIngreso(LocalDateTime fechaHoraIngreso) {
        this.fechaHoraIngreso = fechaHoraIngreso;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
    }
}
