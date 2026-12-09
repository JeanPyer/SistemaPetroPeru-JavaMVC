package com.petroperu.sistema.modelo;

/**
 * Representa un usuario del sistema (tabla USUARIO) y los roles RBAC oficiales.
 */
public class Usuario {

    public static final String ROL_OPERADOR_PLANTA = "OPERADOR_PLANTA";
    public static final String ROL_EJECUTIVO_VENTAS = "EJECUTIVO_VENTAS";
    public static final String ROL_DESPACHADOR = "DESPACHADOR";
    public static final String ROL_FACTURADOR = "FACTURADOR";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    public static final String[] ROLES_SISTEMA = {
        ROL_OPERADOR_PLANTA,
        ROL_EJECUTIVO_VENTAS,
        ROL_DESPACHADOR,
        ROL_FACTURADOR,
        ROL_ADMINISTRADOR
    };

    private int idUsuario;
    private String username;
    private String passwordHash;
    private String nombres;
    private String apellidos;
    private String rol;
    private String estado;

    public Usuario() {
    }

    public Usuario(int idUsuario, String username, String passwordHash,
            String nombres, String apellidos, String rol, String estado) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.rol = rol;
        this.estado = estado;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getNombreCompleto() {
        String nom = nombres != null ? nombres.trim() : "";
        String ape = apellidos != null ? apellidos.trim() : "";
        String completo = (nom + " " + ape).trim();
        return !completo.isEmpty() ? completo : username;
    }

    public String getRol() {
        return rol;
    }

    public String getRolNormalizado() {
        return rol != null ? rol.trim().toUpperCase() : "";
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isActivo() {
        if (estado == null) {
            return false;
        }
        String norm = estado.trim();
        return "ACTIVO".equalsIgnoreCase(norm) || "1".equals(norm) || "true".equalsIgnoreCase(norm);
    }

    public boolean tieneRol(String rolEsperado) {
        return rolEsperado != null && rolEsperado.equalsIgnoreCase(getRolNormalizado());
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
