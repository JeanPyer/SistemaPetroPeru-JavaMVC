package com.petroperu.sistema.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa el registro técnico de medición de combustible en tanque (tabla FICHA_STOCK).
 */
public class FichaStock {

    private int idFicha;
    private int idTanque;
    private int idUsuario;
    private String tipoOperacion;
    private BigDecimal volumenGal;
    private BigDecimal temperaturaF;
    private BigDecimal densidadApi;
    private LocalDateTime fechaRegistro;

    public FichaStock() {
    }

    public int getIdFicha() {
        return idFicha;
    }

    public void setIdFicha(int idFicha) {
        this.idFicha = idFicha;
    }

    public int getIdTanque() {
        return idTanque;
    }

    public void setIdTanque(int idTanque) {
        this.idTanque = idTanque;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    public BigDecimal getVolumenGal() {
        return volumenGal;
    }

    public void setVolumenGal(BigDecimal volumenGal) {
        this.volumenGal = volumenGal;
    }

    public BigDecimal getTemperaturaF() {
        return temperaturaF;
    }

    public void setTemperaturaF(BigDecimal temperaturaF) {
        this.temperaturaF = temperaturaF;
    }

    public BigDecimal getDensidadApi() {
        return densidadApi;
    }

    public void setDensidadApi(BigDecimal densidadApi) {
        this.densidadApi = densidadApi;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
