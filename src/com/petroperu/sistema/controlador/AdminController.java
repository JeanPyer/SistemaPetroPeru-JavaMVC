package com.petroperu.sistema.controlador;

import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.ReporteResumen;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.AdminService;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador MVC para administración de usuarios (RF08) y reportes operativos (RF06).
 */
public class AdminController {

    private final AdminService adminService;

    public AdminController() {
        this.adminService = new AdminService();
    }

    public List<Usuario> listarUsuarios(Usuario actor) throws SQLException {
        return adminService.listarUsuarios(actor);
    }

    public Usuario crearUsuario(Usuario actor, String username, String passwordPlano,
            String nombres, String apellidos, String rol) throws SQLException {
        return adminService.crearUsuario(actor, username, passwordPlano, nombres, apellidos, rol);
    }

    public String alternarEstadoUsuario(Usuario actor, Usuario usuarioObjetivo) throws SQLException {
        return adminService.alternarEstadoUsuario(actor, usuarioObjetivo);
    }

    public ReporteResumen obtenerResumenOperativo(Usuario actor) throws SQLException {
        return adminService.obtenerResumenOperativo(actor);
    }

    public List<GuiaRemision> listarGuiasEmitidas(Usuario actor) throws SQLException {
        return adminService.listarGuiasEmitidas(actor);
    }
}
