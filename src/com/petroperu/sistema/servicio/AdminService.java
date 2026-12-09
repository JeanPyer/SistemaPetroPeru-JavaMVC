package com.petroperu.sistema.servicio;

import com.petroperu.sistema.dao.GuiaRemisionDAO;
import com.petroperu.sistema.dao.ReporteDAO;
import com.petroperu.sistema.dao.UsuarioDAO;
import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.ReporteResumen;
import com.petroperu.sistema.modelo.Usuario;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Servicio administrativo para gestión de usuarios (RF08) y reportes operativos (RF06) protegido por RBAC.
 */
public class AdminService {

    private final UsuarioDAO usuarioDAO;
    private final ReporteDAO reporteDAO;
    private final GuiaRemisionDAO guiaRemisionDAO;

    public AdminService() {
        this.usuarioDAO = new UsuarioDAO();
        this.reporteDAO = new ReporteDAO();
        this.guiaRemisionDAO = new GuiaRemisionDAO();
    }

    public List<Usuario> listarUsuarios(Usuario actor) throws SQLException {
        PermisoService.validarPermiso(
                PermisoService.puedeAdministrarYReportes(actor),
                "consultar usuarios del sistema");
        return usuarioDAO.listarTodos();
    }

    /**
     * Crea un nuevo usuario del sistema con contraseña codificada en SHA-256.
     *
     * @param actor usuario administrador que ejecuta la operación
     * @param username nombre de usuario único
     * @param passwordPlano contraseña sin cifrar
     * @param nombres nombres del usuario
     * @param apellidos apellidos del usuario
     * @param rol uno de los 5 roles RBAC permitidos
     * @return usuario creado
     * @throws SQLException error de acceso a datos
     */
    public Usuario crearUsuario(Usuario actor, String username, String passwordPlano,
            String nombres, String apellidos, String rol) throws SQLException {

        PermisoService.validarPermiso(
                PermisoService.puedeAdministrarYReportes(actor),
                "crear usuarios en el sistema");

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el username del usuario.");
        }
        if (passwordPlano == null || passwordPlano.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar nombres y apellidos.");
        }
        if (rol == null || Arrays.stream(Usuario.ROLES_SISTEMA).noneMatch(r -> r.equalsIgnoreCase(rol.trim()))) {
            throw new IllegalArgumentException("Rol seleccionado no válido.");
        }

        String userClean = username.trim().toLowerCase();
        if (usuarioDAO.buscarPorUsername(userClean) != null) {
            throw new IllegalArgumentException("El username '" + userClean + "' ya se encuentra registrado.");
        }

        Usuario nuevo = new Usuario();
        nuevo.setUsername(userClean);
        nuevo.setPasswordHash(AuthService.generarHashSha256(passwordPlano));
        nuevo.setNombres(nombres.trim());
        nuevo.setApellidos(apellidos.trim());
        nuevo.setRol(rol.trim().toUpperCase());
        nuevo.setEstado("ACTIVO");
        return usuarioDAO.insertar(nuevo);
    }

    /**
     * Alterna el estado de un usuario entre ACTIVO e INACTIVO.
     *
     * @param actor usuario administrador que ejecuta la operación
     * @param usuarioObjetivo usuario a modificar
     * @return nuevo estado aplicado
     * @throws SQLException error de acceso a datos
     */
    public String alternarEstadoUsuario(Usuario actor, Usuario usuarioObjetivo) throws SQLException {
        PermisoService.validarPermiso(
                PermisoService.puedeAdministrarYReportes(actor),
                "activar o desactivar usuarios");

        if (usuarioObjetivo == null) {
            throw new IllegalArgumentException("Debe seleccionar un usuario.");
        }
        String nuevoEstado = usuarioObjetivo.isActivo() ? "INACTIVO" : "ACTIVO";
        usuarioDAO.actualizarEstado(usuarioObjetivo.getIdUsuario(), nuevoEstado);
        usuarioObjetivo.setEstado(nuevoEstado);
        return nuevoEstado;
    }

    public ReporteResumen obtenerResumenOperativo(Usuario actor) throws SQLException {
        PermisoService.validarPermiso(
                PermisoService.puedeAdministrarYReportes(actor),
                "consultar indicadores operativos");
        return reporteDAO.obtenerResumenOperativo();
    }

    public List<GuiaRemision> listarGuiasEmitidas(Usuario actor) throws SQLException {
        PermisoService.validarPermiso(
                PermisoService.puedeAdministrarYReportes(actor),
                "consultar reportes de guías de remisión");
        return guiaRemisionDAO.listarTodas();
    }
}
