package com.petroperu.sistema.servicio;

import com.petroperu.sistema.dao.UsuarioDAO;
import com.petroperu.sistema.modelo.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

/**
 * Servicio de autenticación de usuarios contra la tabla USUARIO.
 */
public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Valida las credenciales de un usuario mediante username y password_hash.
     *
     * @param username nombre de usuario
     * @param password contraseña ingresada en texto plano
     * @return el Usuario autenticado
     * @throws IllegalArgumentException si los datos de entrada son inválidos o las credenciales no coinciden
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public Usuario autenticar(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar usuario y contraseña.");
        }

        Usuario usuario = usuarioDAO.buscarPorUsername(username.trim());
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new IllegalArgumentException("El usuario se encuentra inactivo. Contacte al administrador.");
        }

        String hashAlmacenado = usuario.getPasswordHash();
        if (!verificarPassword(password, hashAlmacenado)) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos.");
        }
        return usuario;
    }

    private boolean verificarPassword(String passwordPlano, String hashAlmacenado) {
        if (hashAlmacenado == null || hashAlmacenado.isEmpty()) {
            return false;
        }
        String sha256Ingresado = generarHashSha256(passwordPlano);
        if (hashAlmacenado.length() == 64 && hashAlmacenado.matches("^[0-9a-fA-F]{64}$")) {
            return MessageDigest.isEqual(
                    sha256Ingresado.toLowerCase().getBytes(StandardCharsets.UTF_8),
                    hashAlmacenado.toLowerCase().getBytes(StandardCharsets.UTF_8));
        }
        // Compatibilidad con registros de prueba almacenados sin codificación SHA-256
        return MessageDigest.isEqual(
                passwordPlano.getBytes(StandardCharsets.UTF_8),
                hashAlmacenado.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Genera el hash SHA-256 en formato hexadecimal para una contraseña.
     *
     * @param texto contraseña en texto plano
     * @return cadena hexadecimal de 64 caracteres
     */
    public static String generarHashSha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible en la JVM.", ex);
        }
    }
}
