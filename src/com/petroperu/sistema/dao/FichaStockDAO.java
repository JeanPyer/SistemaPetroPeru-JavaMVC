package com.petroperu.sistema.dao;

import com.petroperu.sistema.modelo.FichaStock;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Acceso a datos para la tabla FICHA_STOCK mediante PreparedStatement.
 */
public class FichaStockDAO {

    private static final String SQL_INSERT_CANONICO =
            "INSERT INTO FICHA_STOCK "
            + "(id_tanque, id_usuario, tipo_operacion, volumen_gal, temperatura_f, densidad_api, fecha_registro) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    /**
     * Registra una ficha técnica de stock dentro de una transacción activa.
     *
     * @param conn conexión transaccional activa
     * @param ficha datos de medición (volumen, temperatura °F, densidad API)
     * @return ficha persistida con ID generado si la tabla lo soporta
     * @throws SQLException error de acceso a datos
     */
    public FichaStock insertar(Connection conn, FichaStock ficha) throws SQLException {
        LocalDateTime fecha = ficha.getFechaRegistro() != null ? ficha.getFechaRegistro() : LocalDateTime.now();
        ficha.setFechaRegistro(fecha);

        Map<String, String> columnasExistentes = obtenerColumnasTabla(conn);
        if (columnasExistentes.isEmpty()) {
            ejecutarInsert(conn, SQL_INSERT_CANONICO, List.of(
                    ficha.getIdTanque(),
                    ficha.getIdUsuario(),
                    ficha.getTipoOperacion(),
                    ficha.getVolumenGal(),
                    ficha.getTemperaturaF(),
                    ficha.getDensidadApi(),
                    Timestamp.valueOf(fecha)
            ), ficha);
            return ficha;
        }

        List<String> colsInsert = new ArrayList<>();
        List<Object> valores = new ArrayList<>();

        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getIdTanque(), "id_tanque");
        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getIdUsuario(), "id_usuario");
        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getTipoOperacion(),
                "tipo_operacion", "tipo_movimiento", "tipo_registro");
        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getVolumenGal(),
                "volumen_gal", "volumen_ingresado", "volumen_medido", "volumen_registrado", "volumen");
        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getTemperaturaF(),
                "temperatura_f", "temperatura", "temp_fahrenheit");
        agregarSiExiste(columnasExistentes, colsInsert, valores, ficha.getDensidadApi(),
                "densidad_api", "gravedad_api", "api");
        agregarSiExiste(columnasExistentes, colsInsert, valores, Timestamp.valueOf(fecha),
                "fecha_registro", "fecha_hora", "fecha_medicion", "fecha_ficha");

        if (colsInsert.isEmpty()) {
            ejecutarInsert(conn, SQL_INSERT_CANONICO, List.of(
                    ficha.getIdTanque(),
                    ficha.getIdUsuario(),
                    ficha.getTipoOperacion(),
                    ficha.getVolumenGal(),
                    ficha.getTemperaturaF(),
                    ficha.getDensidadApi(),
                    Timestamp.valueOf(fecha)
            ), ficha);
            return ficha;
        }

        String placeholders = String.join(", ", colsInsert.stream().map(c -> "?").toList());
        String sql = "INSERT INTO FICHA_STOCK (" + String.join(", ", colsInsert) + ") VALUES (" + placeholders + ")";
        ejecutarInsert(conn, sql, valores, ficha);
        return ficha;
    }

    private void ejecutarInsert(Connection conn, String sql, List<Object> valores, FichaStock ficha)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < valores.size(); i++) {
                ps.setObject(i + 1, valores.get(i));
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ficha.setIdFicha(keys.getInt(1));
                }
            }
        }
    }

    private void agregarSiExiste(Map<String, String> mapa, List<String> cols, List<Object> vals,
            Object valor, String... candidatos) {
        if (valor == null) {
            return;
        }
        for (String c : candidatos) {
            String real = mapa.get(c.toLowerCase(Locale.ROOT));
            if (real != null && !cols.contains(real)) {
                cols.add(real);
                vals.add(valor);
                return;
            }
        }
    }

    private Map<String, String> obtenerColumnasTabla(Connection conn) throws SQLException {
        Map<String, String> mapa = new LinkedHashMap<>();
        DatabaseMetaData meta = conn.getMetaData();
        String catalogo = conn.getCatalog();
        cargarColumnas(meta, catalogo, "FICHA_STOCK", mapa);
        if (mapa.isEmpty()) {
            cargarColumnas(meta, catalogo, "ficha_stock", mapa);
        }
        return mapa;
    }

    private void cargarColumnas(DatabaseMetaData meta, String catalogo, String tabla,
            Map<String, String> mapa) throws SQLException {
        try (ResultSet rs = meta.getColumns(catalogo, null, tabla, null)) {
            while (rs.next()) {
                String nombreCol = rs.getString("COLUMN_NAME");
                if (nombreCol != null) {
                    mapa.put(nombreCol.toLowerCase(Locale.ROOT), nombreCol);
                }
            }
        }
    }
}
