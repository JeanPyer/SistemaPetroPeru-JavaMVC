package com.petroperu.sistema.servicio;

import com.petroperu.sistema.modelo.Usuario;

/**
 * Servicio centralizado de autorización basada en roles (RBAC) para PETROPERÚ S.A.
 */
public final class PermisoService {

    private PermisoService() {
    }

    private static String obtenerRolNormalizado(Usuario u) {
        if (u == null || u.getRol() == null) {
            return "";
        }
        return u.getRol().trim().toUpperCase();
    }

    public static boolean puedeGestionarInventario(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_OPERADOR_PLANTA.equals(rol)
                || Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    public static boolean puedeConsultarTanques(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_OPERADOR_PLANTA.equals(rol)
                || Usuario.ROL_EJECUTIVO_VENTAS.equals(rol)
                || Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    public static boolean puedeGestionarVentasYClientes(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_EJECUTIVO_VENTAS.equals(rol)
                || Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    public static boolean puedeProgramarYPesarDespacho(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_DESPACHADOR.equals(rol)
                || Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    public static boolean puedeEmitirGuiaRemision(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_FACTURADOR.equals(rol)
                || Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    public static boolean puedeAdministrarYReportes(Usuario u) {
        String rol = obtenerRolNormalizado(u);
        return Usuario.ROL_ADMINISTRADOR.equals(rol);
    }

    /**
     * Valida si el usuario posee el permiso requerido; de lo contrario lanza SecurityException.
     *
     * @param permitido resultado de la evaluación de permiso
     * @param accion descripción de la acción protegida
     */
    public static void validarPermiso(boolean permitido, String accion) {
        if (!permitido) {
            throw new SecurityException("Acceso denegado: su rol no tiene permiso para " + accion);
        }
    }
}
