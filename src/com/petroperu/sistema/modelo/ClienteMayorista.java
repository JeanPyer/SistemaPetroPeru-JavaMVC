package com.petroperu.sistema.modelo;

/**
 * Representa un cliente mayorista B2B (tabla CLIENTE_MAYORISTA).
 */
public class ClienteMayorista {

    private int idCliente;
    private String ruc;
    private String razonSocial;
    private String direccionFiscal;
    private String telefono;
    private String emailContacto;
    private String estado;
    private LineaCredito lineaCredito;

    public ClienteMayorista() {
    }

    public ClienteMayorista(int idCliente, String ruc, String razonSocial,
            String direccionFiscal, String telefono, String emailContacto, String estado) {
        this.idCliente = idCliente;
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.direccionFiscal = direccionFiscal;
        this.telefono = telefono;
        this.emailContacto = emailContacto;
        this.estado = estado;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccionFiscal() {
        return direccionFiscal;
    }

    public void setDireccionFiscal(String direccionFiscal) {
        this.direccionFiscal = direccionFiscal;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmailContacto() {
        return emailContacto;
    }

    public void setEmailContacto(String emailContacto) {
        this.emailContacto = emailContacto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LineaCredito getLineaCredito() {
        return lineaCredito;
    }

    public void setLineaCredito(LineaCredito lineaCredito) {
        this.lineaCredito = lineaCredito;
    }

    @Override
    public String toString() {
        return (ruc != null ? ruc + " - " : "") + (razonSocial != null ? razonSocial : "");
    }
}
