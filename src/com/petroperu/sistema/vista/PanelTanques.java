package com.petroperu.sistema.vista;

import com.petroperu.sistema.controlador.TanqueController;
import com.petroperu.sistema.modelo.MovimientoInventario;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.PermisoService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de gestión dinámica de tanques, ingreso/ajuste de combustible, nuevo tanque y kárdex.
 */
public class PanelTanques extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Usuario usuarioActual;
    private final boolean puedeGestionarInventario;
    private final TanqueController tanqueController;

    private List<Tanque> tanquesActuales = new ArrayList<>();

    private JPanel pnlBannerSoloLectura;
    private JLabel lblResumenAlertas;
    private JPanel pnlBannerAlerta;
    private JButton btnActualizar;
    private JButton btnNuevoTanque;

    // Formulario de ingreso / ajuste de combustible
    private JPanel cardOperacion;
    private JComboBox<Tanque> cboTanqueOperacion;
    private JComboBox<String> cboTipoOperacion;
    private JTextField txtVolumen;
    private JTextField txtTemperatura;
    private JTextField txtDensidadApi;
    private JButton btnRegistrarMovimiento;

    // Tablas: Tanques y Kárdex de Movimientos
    private JTable tblTanques;
    private DefaultTableModel modeloTanques;
    private JTable tblKardex;
    private DefaultTableModel modeloKardex;

    public PanelTanques(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.puedeGestionarInventario = PermisoService.puedeGestionarInventario(usuarioActual);
        this.tanqueController = new TanqueController();
        inicializarComponentes();
        aplicarSegregacionRBAC();
        cargarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Barra superior
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        JPanel pnlTitulo = new JPanel(new BorderLayout(4, 2));
        JLabel lblTitulo = new JLabel("Gestión de Tanques e Inventario");
        EstilosAccesibilidad.marcarRol(lblTitulo, EstilosAccesibilidad.ROL_TITULO);
        JLabel lblSubtitulo = new JLabel(
                "Monitoreo de stock mínimo, recepción/ajuste con ficha técnica y kárdex en tiempo real.");
        EstilosAccesibilidad.marcarRol(lblSubtitulo, EstilosAccesibilidad.ROL_SUBTITULO);
        pnlTitulo.add(lblTitulo, BorderLayout.NORTH);
        pnlTitulo.add(lblSubtitulo, BorderLayout.SOUTH);

        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnNuevoTanque = new JButton("Nuevo Tanque / Producto");
        EstilosAccesibilidad.marcarRol(btnNuevoTanque, EstilosAccesibilidad.ROL_EXITO);
        btnNuevoTanque.addActionListener(e -> abrirDialogoNuevoTanque());

        btnActualizar = new JButton("Actualizar Inventario");
        EstilosAccesibilidad.marcarRol(btnActualizar, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnActualizar.addActionListener(e -> cargarDatos());

        pnlAcciones.add(btnNuevoTanque);
        pnlAcciones.add(btnActualizar);

        pnlTop.add(pnlTitulo, BorderLayout.CENTER);
        pnlTop.add(pnlAcciones, BorderLayout.EAST);

        // Banner informativo de solo lectura (para EJECUTIVO_VENTAS)
        pnlBannerSoloLectura = new JPanel(new BorderLayout());
        EstilosAccesibilidad.marcarRol(pnlBannerSoloLectura, EstilosAccesibilidad.ROL_CARD);
        JLabel lblSoloLectura = new JLabel(
                "Modo Consulta (Solo lectura): Su rol permite consultar tanques, alertas y kárdex sin modificar inventario.");
        EstilosAccesibilidad.marcarRol(lblSoloLectura, EstilosAccesibilidad.ROL_SUBTITULO);
        pnlBannerSoloLectura.add(lblSoloLectura, BorderLayout.CENTER);

        // Banner de alertas de stock mínimo
        pnlBannerAlerta = new JPanel(new BorderLayout());
        EstilosAccesibilidad.marcarRol(pnlBannerAlerta, EstilosAccesibilidad.ROL_ALERTA_BANNER);
        lblResumenAlertas = new JLabel("Verificando niveles de inventario...");
        EstilosAccesibilidad.marcarRol(lblResumenAlertas, EstilosAccesibilidad.ROL_ALERTA_BANNER);
        pnlBannerAlerta.add(lblResumenAlertas, BorderLayout.CENTER);

        // Tarjeta de operación (Ingreso / Ajuste)
        cardOperacion = crearCardOperacion();

        JPanel pnlBanners = new JPanel(new BorderLayout(0, 6));
        pnlBanners.add(pnlBannerSoloLectura, BorderLayout.NORTH);
        pnlBanners.add(pnlBannerAlerta, BorderLayout.SOUTH);

        JPanel pnlNorte = new JPanel(new BorderLayout(0, 10));
        pnlNorte.add(pnlTop, BorderLayout.NORTH);
        pnlNorte.add(pnlBanners, BorderLayout.CENTER);
        pnlNorte.add(cardOperacion, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        // Sub-pestañas: Estado de Tanques + Kárdex de Movimientos
        JTabbedPane subTabs = new JTabbedPane();

        modeloTanques = new DefaultTableModel(
                new Object[]{
                    "Código", "Producto", "Estado Tanque", "Capacidad Total (GAL)",
                    "Stock Disponible (GAL)", "Stock Reservado (GAL)",
                    "Stock Mínimo (GAL)", "Alerta Stock"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTanques = new JTable(modeloTanques);
        tblTanques.setDefaultRenderer(Object.class, new AlertaTanqueCellRenderer());
        tblTanques.getTableHeader().setReorderingAllowed(false);

        modeloKardex = new DefaultTableModel(
                new Object[]{
                    "ID", "Código Tanque", "Producto", "Tipo Movimiento",
                    "Volumen (GAL)", "Stock Anterior (GAL)", "Stock Nuevo (GAL)", "ID Orden", "Fecha / Hora"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKardex = new JTable(modeloKardex);
        tblKardex.setDefaultRenderer(Object.class, new KardexCellRenderer());
        tblKardex.getTableHeader().setReorderingAllowed(false);

        subTabs.addTab("Estado de Tanques", new JScrollPane(tblTanques));
        subTabs.addTab("Kárdex de Movimientos (MOVIMIENTO_INVENTARIO)", new JScrollPane(tblKardex));

        add(subTabs, BorderLayout.CENTER);
    }

    private void aplicarSegregacionRBAC() {
        cardOperacion.setVisible(puedeGestionarInventario);
        btnNuevoTanque.setVisible(puedeGestionarInventario);
        btnNuevoTanque.setEnabled(puedeGestionarInventario);
        pnlBannerSoloLectura.setVisible(!puedeGestionarInventario);
    }

    private JPanel crearCardOperacion() {
        JPanel card = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(card, EstilosAccesibilidad.ROL_CARD);
        card.setBorder(BorderFactory.createTitledBorder("Ingreso de Combustible (Reabastecimiento) / Ajuste de Inventario"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboTanqueOperacion = new JComboBox<>();
        cboTipoOperacion = new JComboBox<>(new String[]{"INGRESO", "AJUSTE"});
        txtVolumen = new JTextField("5000.00", 10);
        txtTemperatura = new JTextField("78.5", 8);
        txtDensidadApi = new JTextField("36.2", 8);

        btnRegistrarMovimiento = new JButton("Registrar Movimiento");
        EstilosAccesibilidad.marcarRol(btnRegistrarMovimiento, EstilosAccesibilidad.ROL_PRIMARIO);
        btnRegistrarMovimiento.addActionListener(e -> registrarIngresoOAjuste());

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        card.add(new JLabel("Tanque:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        card.add(cboTanqueOperacion, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        card.add(new JLabel("Tipo:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.2;
        card.add(cboTipoOperacion, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.0;
        card.add(new JLabel("Volumen (GAL):"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.2;
        card.add(txtVolumen, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        card.add(new JLabel("Temperatura (°F):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.25;
        card.add(txtTemperatura, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        card.add(new JLabel("Densidad API:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.25;
        card.add(txtDensidadApi, gbc);

        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.5;
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        EstilosAccesibilidad.marcarRol(pnlBtn, EstilosAccesibilidad.ROL_CARD);
        pnlBtn.add(btnRegistrarMovimiento);
        card.add(pnlBtn, gbc);

        return card;
    }

    /**
     * Recarga tanques, alertas y kárdex de movimientos desde MySQL.
     */
    public final void cargarDatos() {
        try {
            tanquesActuales = tanqueController.listarTanques();
            modeloTanques.setRowCount(0);

            Object sel = cboTanqueOperacion != null ? cboTanqueOperacion.getSelectedItem() : null;
            int idSel = (sel instanceof Tanque t) ? t.getIdTanque() : -1;
            if (cboTanqueOperacion != null) {
                cboTanqueOperacion.removeAllItems();
            }

            for (Tanque t : tanquesActuales) {
                if (cboTanqueOperacion != null) {
                    cboTanqueOperacion.addItem(t);
                    if (t.getIdTanque() == idSel) {
                        cboTanqueOperacion.setSelectedItem(t);
                    }
                }
                String estadoAlerta = t.isEnAlertaStockMinimo() ? "ALERTA STOCK MÍNIMO" : "NORMAL";
                modeloTanques.addRow(new Object[]{
                    t.getCodigoTanque(),
                    t.getProducto(),
                    t.getEstadoTanque(),
                    formatearDecimal(t.getCapacidadTotal()),
                    formatearDecimal(t.getStockDisponible()),
                    formatearDecimal(t.getStockReservado()),
                    formatearDecimal(t.getStockMinimo()),
                    estadoAlerta
                });
            }

            List<Tanque> alertas = tanqueController.detectarAlertas(tanquesActuales);
            if (alertas.isEmpty()) {
                pnlBannerAlerta.setVisible(false);
            } else {
                StringBuilder sb = new StringBuilder("ALERTA DE REABASTECIMIENTO: ");
                for (int i = 0; i < alertas.size(); i++) {
                    Tanque t = alertas.get(i);
                    if (i > 0) {
                        sb.append(" | ");
                    }
                    sb.append(t.getCodigoTanque()).append(" (").append(t.getProducto()).append(": ")
                            .append(formatearDecimal(t.getStockDisponible())).append(" GAL)");
                }
                lblResumenAlertas.setText(sb.toString());
                pnlBannerAlerta.setVisible(true);
            }

            cargarKardex();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar el inventario de tanques:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarKardex() throws SQLException {
        List<MovimientoInventario> movimientos = tanqueController.listarMovimientosKardex();
        modeloKardex.setRowCount(0);
        for (MovimientoInventario m : movimientos) {
            modeloKardex.addRow(new Object[]{
                m.getIdMovimiento(),
                m.getCodigoTanque(),
                m.getProducto(),
                m.getTipoMovimiento(),
                formatearDecimal(m.getVolumenMovido()),
                formatearDecimal(m.getStockAnterior()),
                formatearDecimal(m.getStockNuevo()),
                m.getIdOrden() != null ? "ORD #" + m.getIdOrden() : "-",
                m.getFechaHora() != null ? m.getFechaHora().format(FORMATO_FECHA) : "-"
            });
        }
    }

    private void registrarIngresoOAjuste() {
        Tanque tanque = (Tanque) cboTanqueOperacion.getSelectedItem();
        if (tanque == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un tanque.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tipo = (String) cboTipoOperacion.getSelectedItem();
        BigDecimal volumen;
        BigDecimal temp;
        BigDecimal api;
        try {
            volumen = new BigDecimal(txtVolumen.getText().trim().replace(",", ""));
            temp = new BigDecimal(txtTemperatura.getText().trim().replace(",", ""));
            api = new BigDecimal(txtDensidadApi.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese valores numéricos válidos para volumen, temperatura (°F) y densidad API.",
                    "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Tanque actualizado = tanqueController.registrarIngresoOAjuste(
                    usuarioActual, tanque.getIdTanque(), tipo, volumen, temp, api);
            cargarDatos();
            JOptionPane.showMessageDialog(this,
                    tipo + " registrado en " + actualizado.getCodigoTanque() + ".\n"
                    + "Nuevo stock disponible: " + formatearDecimal(actualizado.getStockDisponible()) + " GAL.",
                    "Movimiento Registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Capacidad / Stock", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar movimiento en tanque y ficha de stock:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirDialogoNuevoTanque() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Registrar Nuevo Tanque / Producto", true);
        dlg.setSize(new Dimension(480, 360));
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(pnlForm, EstilosAccesibilidad.ROL_CARD);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtCodigo = new JTextField("TQ-GLP-01", 16);
        JTextField txtProducto = new JTextField(16);
        JTextField txtCapacidad = new JTextField("50000.00", 16);
        JTextField txtStockIni = new JTextField("20000.00", 16);
        JTextField txtStockMin = new JTextField("8000.00", 16);

        int r = 0;
        agregarFila(pnlForm, gbc, r++, "Código Tanque:", txtCodigo);
        agregarFila(pnlForm, gbc, r++, "Producto:", txtProducto);
        agregarFila(pnlForm, gbc, r++, "Capacidad Total (GAL):", txtCapacidad);
        agregarFila(pnlForm, gbc, r++, "Stock Inicial (GAL):", txtStockIni);
        agregarFila(pnlForm, gbc, r, "Stock Mínimo (GAL):", txtStockMin);

        dlg.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dlg.dispose());

        JButton btnGuardar = new JButton("Guardar Tanque");
        EstilosAccesibilidad.marcarRol(btnGuardar, EstilosAccesibilidad.ROL_PRIMARIO);
        btnGuardar.addActionListener(e -> {
            try {
                BigDecimal cap = new BigDecimal(txtCapacidad.getText().trim().replace(",", ""));
                BigDecimal ini = new BigDecimal(txtStockIni.getText().trim().replace(",", ""));
                BigDecimal min = new BigDecimal(txtStockMin.getText().trim().replace(",", ""));
                Tanque creado = tanqueController.registrarNuevoTanque(
                        usuarioActual, txtCodigo.getText(), txtProducto.getText(), cap, ini, min);
                dlg.dispose();
                cargarDatos();
                JOptionPane.showMessageDialog(this,
                        "Tanque " + creado.getCodigoTanque() + " (" + creado.getProducto() + ") creado correctamente.",
                        "Tanque Registrado", JOptionPane.INFORMATION_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Ingrese valores numéricos válidos.",
                        "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Validación", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Error al guardar el tanque:\n" + ex.getMessage(),
                        "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }
        });

        pnlBtns.add(btnCancelar);
        pnlBtns.add(btnGuardar);
        dlg.add(pnlBtns, BorderLayout.SOUTH);

        EstilosAccesibilidad.aplicarTema(dlg.getContentPane());
        dlg.setVisible(true);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String label, Component comp) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private String formatearDecimal(BigDecimal valor) {
        return valor != null ? String.format("%,.2f", valor) : "0.00";
    }

    private class AlertaTanqueCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column >= 3 && column <= 6) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 2 || column == 7) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
            if (row >= 0 && row < tanquesActuales.size()) {
                Tanque tanque = tanquesActuales.get(row);
                if (tanque.isEnAlertaStockMinimo()) {
                    BigDecimal disp = tanque.getStockDisponible() != null ? tanque.getStockDisponible() : BigDecimal.ZERO;
                    BigDecimal min = tanque.getStockMinimo() != null ? tanque.getStockMinimo() : BigDecimal.ONE;
                    boolean critico = disp.compareTo(min.multiply(new BigDecimal("0.5"))) <= 0;

                    if (rsu) {
                        comp.setBackground(critico ? EstilosAccesibilidad.RSU_ALERTA_BG : new Color(150, 75, 0));
                        comp.setForeground(Color.WHITE);
                    } else {
                        comp.setBackground(critico ? EstilosAccesibilidad.STD_ALERTA_BG : EstilosAccesibilidad.STD_NARANJA_BG);
                        comp.setForeground(critico ? EstilosAccesibilidad.STD_ALERTA_FG : EstilosAccesibilidad.STD_NARANJA_FG);
                    }
                    comp.setFont(EstilosAccesibilidad.fuenteBase(Font.BOLD, 13));
                    return comp;
                }
            }

            if (rsu) {
                comp.setBackground(row % 2 == 0 ? EstilosAccesibilidad.RSU_BG_CARD : new Color(36, 36, 36));
                comp.setForeground(EstilosAccesibilidad.RSU_TEXTO_BLANCO);
            } else {
                comp.setBackground(row % 2 == 0 ? Color.WHITE : EstilosAccesibilidad.STD_TABLA_PAR);
                comp.setForeground(EstilosAccesibilidad.STD_TEXTO_PRINCIPAL);
            }
            comp.setFont(EstilosAccesibilidad.fuenteBase(Font.PLAIN, 13));
            return comp;
        }
    }

    private static class KardexCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column >= 4 && column <= 6) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 1 || column == 3 || column == 7) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
            if (column == 3) {
                String tipo = String.valueOf(value);
                comp.setFont(EstilosAccesibilidad.fuenteBase(Font.BOLD, 13));
                switch (tipo) {
                    case "INGRESO" -> {
                        comp.setBackground(rsu ? new Color(0, 110, 40) : new Color(220, 252, 231));
                        comp.setForeground(rsu ? Color.WHITE : new Color(22, 101, 52));
                    }
                    case "AJUSTE" -> {
                        comp.setBackground(rsu ? new Color(150, 75, 0) : EstilosAccesibilidad.STD_NARANJA_BG);
                        comp.setForeground(rsu ? Color.WHITE : EstilosAccesibilidad.STD_NARANJA_FG);
                    }
                    case "RESERVA" -> {
                        comp.setBackground(rsu ? new Color(0, 85, 130) : new Color(219, 234, 254));
                        comp.setForeground(rsu ? Color.WHITE : new Color(30, 64, 175));
                    }
                    default -> {
                        comp.setBackground(rsu ? EstilosAccesibilidad.RSU_ALERTA_BG : EstilosAccesibilidad.STD_ALERTA_BG);
                        comp.setForeground(rsu ? Color.WHITE : EstilosAccesibilidad.STD_ALERTA_FG);
                    }
                }
                return comp;
            }

            comp.setFont(EstilosAccesibilidad.fuenteBase(Font.PLAIN, 13));
            if (rsu) {
                comp.setBackground(row % 2 == 0 ? EstilosAccesibilidad.RSU_BG_CARD : new Color(36, 36, 36));
                comp.setForeground(EstilosAccesibilidad.RSU_TEXTO_BLANCO);
            } else {
                comp.setBackground(row % 2 == 0 ? Color.WHITE : EstilosAccesibilidad.STD_TABLA_PAR);
                comp.setForeground(EstilosAccesibilidad.STD_TEXTO_PRINCIPAL);
            }
            return comp;
        }
    }
}
