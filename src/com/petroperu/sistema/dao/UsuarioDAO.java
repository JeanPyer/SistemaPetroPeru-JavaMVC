package com.petroperu.sistema.dao;

import com.petroperu.sistema.config.ConexionBD;
import com.petroperu.sistema.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la tabla USUARIO mediante PreparedStatement.
 */
public class UsuarioDAO {

    private static final String SQL_BUSCAR_POR_USERNAME =
            "SELECT id_usuario, username, password_hash, nombres, apellidos, rol, estado "
            + "FROM USUARIO WHERE username = ?";

    private static final String SQL_LISTAR_TODOS =
            "SELECT id_usuario, username, password_hash, nombres, apellidos, rol, estado "
            + "FROM USUARIO ORDER BY id_usuario ASC";

    private static final String SQL_LISTAR_ACTIVOS =
            "SELECT id_usuario, username, password_hash, nombres, apellidos, rol, estado "
            + "FROM USUARIO WHERE estado = 'ACTIVO' ORDER BY nombres, apellidos";

    private static final String SQL_INSERTAR =
            "INSERT INTO USUARIO (username, password_hash, nombres, apellidos, rol, estado) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE USUARIO SET estado = ? WHERE id_usuario = ?";

    /**
     * Busca un usuario por su nombre de usuario exacto.
     *
     * @param username nombre de usuario
     * @return Usuario encontrado o null si no existe
     * @throws SQLException error de acceso a datos
     */
    public Usuario buscarPorUsername(String username) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lista todos los usuarios registrados (activos e inactivos) para administración (RF08).
     *
     * @return lista completa de usuarios
     * @throws SQLException error de acceso a datos
     */
    public List<Usuario> listarTodos() throws SQLException {
        return ejecutarLista(SQL_LISTAR_TODOS);
    }

    /**
     * Lista todos los usuarios activos registrados en la base de datos.
     *
     * @return lista de usuarios activos
     * @throws SQLException error de acceso a datos
     */
    public List<Usuario> listarActivos() throws SQLException {
        return ejecutarLista(SQL_LISTAR_ACTIVOS);
    }

    /**
     * Registra un nuevo usuario en la tabla USUARIO.
     *
     * @param usuario datos del usuario
     * @return usuario creado con ID generado
     * @throws SQLException error de acceso a datos
     */
    public Usuario insertar(Usuario usuario) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getNombres());
            ps.setString(4, usuario.getApellidos());
            ps.setString(5, usuario.getRol());
            ps.setString(6, usuario.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    usuario.setIdUsuario(keys.getInt(1));
                }
            }
        }
        return usuario;
    }

    /**
     * Actualiza el estado (ACTIVO / INACTIVO) de un usuario.
     *
     * @param idUsuario identificador del usuario
     * @param nuevoEstado nuevo estado
     * @throws SQLException error de acceso a datos
     */
    public void actualizarEstado(int idUsuario, String nuevoEstado) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private List<Usuario> ejecutarLista(String sql) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        return usuarios;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setRol(rs.getString("rol"));
        u.setEstado(rs.getString("estado"));
        return u;
    }
}
