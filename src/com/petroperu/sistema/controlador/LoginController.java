package com.petroperu.sistema.controlador;

import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.AuthService;
import java.sql.SQLException;

/**
 * Controlador MVC para la autenticación de usuarios en FrmLogin.
 */
public class LoginController {

    private final AuthService authService;

    public LoginController() {
        this.authService = new AuthService();
    }

    /**
     * Inicia sesión validando usuario y contraseña contra USUARIO.
     *
     * @param username nombre de usuario
     * @param password contraseña en texto plano
     * @return usuario autenticado
     * @throws IllegalArgumentException si las credenciales son inválidas
     * @throws SQLException si ocurre un error de conexión con MySQL
     */
    public Usuario iniciarSesion(String username, String password) throws SQLException {
        return authService.autenticar(username, password);
    }
}
