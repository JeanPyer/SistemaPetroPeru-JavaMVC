package com.petroperu.sistema.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestión centralizada de la conexión JDBC hacia MySQL (petroperu_db).
 */
public final class ConexionBD {

    private static final Logger LOGGER = Logger.getLogger(ConexionBD.class.getName());

    public static final String URL =
            "jdbc:mysql://localhost:3306/petroperu_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima";
    public static final String USER = "root";

    // Editar esta constante si la contraseña de MySQL local es distinta
    public static final String PASSWORD = "abcDEF123.";

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException ex) {
            LOGGER.log(Level.SEVERE, "No se encontró el driver JDBC de MySQL: " + DRIVER_CLASS, ex);
        }
    }

    private ConexionBD() {
        // Clase utilitaria no instanciable
    }

    /**
     * Obtiene una nueva conexión activa a la base de datos petroperu_db.
     *
     * @return conexión JDBC abierta
     * @throws SQLException si ocurre un error de red, credenciales o driver
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL Connector/J no disponible en el classpath.", ex);
        }
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al conectar con MySQL en " + URL, ex);
            throw ex;
        }
    }

    /**
     * Verifica si es posible establecer conexión con la base de datos.
     *
     * @return true si la conexión se establece correctamente
     */
    public static boolean probarConexion() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Prueba de conexión fallida: " + ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Revierte una transacción de forma segura sin propagar excepciones secundarias.
     *
     * @param conn conexión transaccional
     */
    public static void rollbackSilencioso(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            if (!conn.getAutoCommit()) {
                conn.rollback();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "No se pudo ejecutar rollback en la conexión.", ex);
        }
    }

    /**
     * Restaura autoCommit y cierra recursos JDBC de forma segura.
     *
     * @param conn conexión a restaurar y cerrar
     */
    public static void cerrarConexionTransaccional(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            if (!conn.getAutoCommit()) {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "No se pudo restaurar autoCommit.", ex);
        }
        try {
            conn.close();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Error al cerrar la conexión JDBC.", ex);
        }
    }
}
