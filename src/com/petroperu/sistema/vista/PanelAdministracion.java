package com.petroperu.sistema.vista;

import com.petroperu.sistema.controlador.AdminController;
import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.ReporteResumen;
import com.petroperu.sistema.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Panel exclusivo para ADMINISTRADOR: Gestión de Usuarios (RF08) y Reportes Operativos (RF06).
 */
public class PanelAdministracion extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Usuario usuarioActual;
    private final AdminController adminController;
    private List<Usuario> usuariosActuales = new ArrayList<>();
    private List<GuiaRemision> guiasActuales = new ArrayList<>();
    private ReporteResumen resumenActual = new ReporteResumen();

    // Gestión de Usuarios (RF08)
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JComboBox<String> cboRol;
    private JButton btnCrearUsuario;
    private JButton btnCambiarEstado;
    private JButton btnRefrescarUsuarios;
    private JTable tblUsuarios;
    private DefaultTableModel modeloUsuarios;

    // Reportes Operativos (RF06)
    private JLabel lblKpiAprobados;
    private JLabel lblKpiRechazados;
    private JLabel lblKpiVolumen;
    private JLabel lblKpiGuias;
    private JLabel lblKpiAlertas;
    private JTable tblGuias;
    private DefaultTableModel modeloGuias;
    private JButton btnRefrescarReportes;
    private JButton btnExportarReporte;

    public PanelAdministracion(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.adminController = new AdminController();
        inicializarComponentes();
        cargarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel lblTitulo = new JLabel("Administración del Sistema y Reportes Operativos");
        EstilosAccesibilidad.marcarRol(lblTitulo, EstilosAccesibilidad.ROL_TITULO);
        add(lblTitulo, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.addTab("Gestión de Usuarios (RF08)", crearTabUsuarios());
        subTabs.addTab("Reportes Operativos (RF06)", crearTabReportes());
        add(subTabs, BorderLayout.CENTER);
    }

    private JPanel crearTabUsuarios() {
        JPanel pnl = new JPanel(new BorderLayout(12, 12));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel cardForm = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(cardForm, EstilosAccesibilidad.ROL_CARD);
        cardForm.setBorder(BorderFactory.createTitledBorder("Crear Nuevo Usuario (RBAC)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsername = new JTextField(14);
        txtPassword = new JPasswordField(14);
        txtNombres = new JTextField(16);
        txtApellidos = new JTextField(16);
        cboRol = new JComboBox<>(Usuario.ROLES_SISTEMA);

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.35;
        cardForm.add(txtUsername, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.35;
        cardForm.add(txtPassword, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.3;
        cardForm.add(cboRol, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Nombres:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.35;
        cardForm.add(txtNombres, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Apellidos:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.35;
        cardForm.add(txtApellidos, gbc);

        btnCrearUsuario = new JButton("Crear Usuario");
        EstilosAccesibilidad.marcarRol(btnCrearUsuario, EstilosAccesibilidad.ROL_PRIMARIO);
        btnCrearUsuario.addActionListener(e -> crearUsuario());

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        EstilosAccesibilidad.marcarRol(pnlBtn, EstilosAccesibilidad.ROL_CARD);
        pnlBtn.add(btnCrearUsuario);
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.3;
        cardForm.add(pnlBtn, gbc);

        pnl.add(cardForm, BorderLayout.NORTH);

        JPanel cardTabla = new JPanel(new BorderLayout(8, 8));
        EstilosAccesibilidad.marcarRol(cardTabla, EstilosAccesibilidad.ROL_CARD);
        cardTabla.setBorder(BorderFactory.createTitledBorder("Usuarios Registrados"));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstilosAccesibilidad.marcarRol(pnlToolbar, EstilosAccesibilidad.ROL_CARD);

        btnRefrescarUsuarios = new JButton("Actualizar Lista");
        EstilosAccesibilidad.marcarRol(btnRefrescarUsuarios, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnRefrescarUsuarios.addActionListener(e -> cargarUsuarios());

        btnCambiarEstado = new JButton("Activar / Desactivar Usuario");
        EstilosAccesibilidad.marcarRol(btnCambiarEstado, EstilosAccesibilidad.ROL_EXITO);
        btnCambiarEstado.addActionListener(e -> alternarEstadoUsuarioSeleccionado());

        pnlToolbar.add(btnRefrescarUsuarios);
        pnlToolbar.add(btnCambiarEstado);
        cardTabla.add(pnlToolbar, BorderLayout.NORTH);

        modeloUsuarios = new DefaultTableModel(
                new Object[]{"ID", "Username", "Nombres", "Apellidos", "Rol", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblUsuarios = new JTable(modeloUsuarios);
        tblUsuarios.setDefaultRenderer(Object.class, new UsuarioCellRenderer());
        tblUsuarios.getTableHeader().setReorderingAllowed(false);

        cardTabla.add(new JScrollPane(tblUsuarios), BorderLayout.CENTER);
        pnl.add(cardTabla, BorderLayout.CENTER);
        return pnl;
    }

    private JPanel crearTabReportes() {
        JPanel pnl = new JPanel(new BorderLayout(12, 12));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));

        JPanel pnlKpis = new JPanel(new GridLayout(1, 5, 10, 0));
        lblKpiAprobados = crearCardKpi(pnlKpis, "Pedidos Aprobados");
        lblKpiRechazados = crearCardKpi(pnlKpis, "Pedidos Rechazados");
        lblKpiVolumen = crearCardKpi(pnlKpis, "Volumen Despachado");
        lblKpiGuias = crearCardKpi(pnlKpis, "Guías Emitidas");
        lblKpiAlertas = crearCardKpi(pnlKpis, "Tanques en Alerta");
        pnl.add(pnlKpis, BorderLayout.NORTH);

        JPanel cardTabla = new JPanel(new BorderLayout(8, 8));
        EstilosAccesibilidad.marcarRol(cardTabla, EstilosAccesibilidad.ROL_CARD);
        cardTabla.setBorder(BorderFactory.createTitledBorder("Resumen de Guías de Remisión Electrónicas Emitidas"));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstilosAccesibilidad.marcarRol(pnlToolbar, EstilosAccesibilidad.ROL_CARD);

        btnRefrescarReportes = new JButton("Actualizar Reportes");
        EstilosAccesibilidad.marcarRol(btnRefrescarReportes, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnRefrescarReportes.addActionListener(e -> cargarReportes());

        btnExportarReporte = new JButton("Exportar Reporte (.csv/.txt)");
        EstilosAccesibilidad.marcarRol(btnExportarReporte, EstilosAccesibilidad.ROL_PRIMARIO);
        btnExportarReporte.addActionListener(e -> exportarReporte());

        pnlToolbar.add(btnRefrescarReportes);
        pnlToolbar.add(btnExportarReporte);
        cardTabla.add(pnlToolbar, BorderLayout.NORTH);

        modeloGuias = new DefaultTableModel(
                new Object[]{
                    "N° Guía", "Fecha Emisión", "Cliente", "Producto",
                    "Placa", "Peso Neto (kg)", "Volumen (GAL)", "Hash SUNAT", "Estado"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblGuias = new JTable(modeloGuias);
        tblGuias.setDefaultRenderer(Object.class, new ReporteGuiaCellRenderer());
        tblGuias.getTableHeader().setReorderingAllowed(false);

        cardTabla.add(new JScrollPane(tblGuias), BorderLayout.CENTER);
        pnl.add(cardTabla, BorderLayout.CENTER);
        return pnl;
    }

    private JLabel crearCardKpi(JPanel contenedor, String titulo) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        EstilosAccesibilidad.marcarRol(card, EstilosAccesibilidad.ROL_CARD);

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        EstilosAccesibilidad.marcarRol(lblTitulo, EstilosAccesibilidad.ROL_SUBTITULO);

        JLabel lblValor = new JLabel("0", SwingConstants.CENTER);
        EstilosAccesibilidad.marcarRol(lblValor, EstilosAccesibilidad.ROL_TITULO);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        contenedor.add(card);
        return lblValor;
    }

    /**
     * Recarga usuarios e indicadores/reportes operativos.
     */
    public final void cargarDatos() {
        cargarUsuarios();
        cargarReportes();
    }

    private void cargarUsuarios() {
        try {
            usuariosActuales = adminController.listarUsuarios(usuarioActual);
            modeloUsuarios.setRowCount(0);
            for (Usuario u : usuariosActuales) {
                modeloUsuarios.addRow(new Object[]{
                    u.getIdUsuario(),
                    u.getUsername(),
                    u.getNombres(),
                    u.getApellidos(),
                    u.getRol(),
                    u.getEstado()
                });
            }
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar usuarios:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarReportes() {
        try {
            resumenActual = adminController.obtenerResumenOperativo(usuarioActual);
            lblKpiAprobados.setText(String.valueOf(resumenActual.getTotalPedidosAprobados()));
            lblKpiRechazados.setText(String.valueOf(resumenActual.getTotalPedidosRechazados()));
            lblKpiVolumen.setText(String.format("%,.2f GAL", resumenActual.getVolumenTotalDespachadoGal()));
            lblKpiGuias.setText(String.valueOf(resumenActual.getTotalGuiasEmitidas()));
            lblKpiAlertas.setText(String.valueOf(resumenActual.getTanquesEnAlerta()));

            guiasActuales = adminController.listarGuiasEmitidas(usuarioActual);
            modeloGuias.setRowCount(0);
            for (GuiaRemision g : guiasActuales) {
                String cliente = (g.getRucDestinatario() != null ? g.getRucDestinatario() + " - " : "")
                        + (g.getRazonSocialDestinatario() != null ? g.getRazonSocialDestinatario() : "");
                modeloGuias.addRow(new Object[]{
                    g.getNumeroGuiaE(),
                    g.getFechaEmision() != null ? g.getFechaEmision().format(FORMATO_FECHA) : "-",
                    cliente,
                    g.getProducto(),
                    g.getPlacaCisterna(),
                    g.getPesoNetoKg() != null ? String.format("%,.2f", g.getPesoNetoKg()) : "-",
                    g.getVolumenDespachado() != null ? String.format("%,.2f", g.getVolumenDespachado()) : "0.00",
                    g.getHashSunat(),
                    g.getEstadoEmision()
                });
            }
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar reportes operativos:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void crearUsuario() {
        String password = new String(txtPassword.getPassword());
        String rol = (String) cboRol.getSelectedItem();

        try {
            Usuario creado = adminController.crearUsuario(
                    usuarioActual, txtUsername.getText(), password,
                    txtNombres.getText(), txtApellidos.getText(), rol);
            txtUsername.setText("");
            txtPassword.setText("");
            txtNombres.setText("");
            txtApellidos.setText("");
            cargarUsuarios();
            JOptionPane.showMessageDialog(this,
                    "Usuario '" + creado.getUsername() + "' creado con rol " + creado.getRol() + ".",
                    "Usuario Registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Usuario", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al crear usuario:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarEstadoUsuarioSeleccionado() {
        int fila = tblUsuarios.getSelectedRow();
        if (fila < 0 || fila >= usuariosActuales.size()) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un usuario de la tabla.",
                    "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario seleccionado = usuariosActuales.get(fila);
        try {
            String nuevoEstado = adminController.alternarEstadoUsuario(usuarioActual, seleccionado);
            cargarUsuarios();
            JOptionPane.showMessageDialog(this,
                    "El usuario '" + seleccionado.getUsername() + "' pasó a estado " + nuevoEstado + ".",
                    "Estado Actualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar el estado del usuario:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarReporte() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar Reporte Operativo PETROPERÚ");
        FileNameExtensionFilter csvFilter = new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv");
        FileNameExtensionFilter txtFilter = new FileNameExtensionFilter("Archivo de Texto (*.txt)", "txt");
        chooser.addChoosableFileFilter(csvFilter);
        chooser.addChoosableFileFilter(txtFilter);
        chooser.setFileFilter(csvFilter);
        chooser.setSelectedFile(new File("reporte_operativo_petroperu.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")
                && !archivo.getName().toLowerCase().endsWith(".txt")) {
            String ext = chooser.getFileFilter() == txtFilter ? ".txt" : ".csv";
            archivo = new File(archivo.getAbsolutePath() + ext);
        }

        boolean esCsv = archivo.getName().toLowerCase().endsWith(".csv");
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            if (esCsv) {
                writer.write("REPORTE OPERATIVO PETROPERU S.A.");
                writer.newLine();
                writer.write("Pedidos Aprobados," + resumenActual.getTotalPedidosAprobados());
                writer.newLine();
                writer.write("Pedidos Rechazados," + resumenActual.getTotalPedidosRechazados());
                writer.newLine();
                writer.write("Volumen Despachado (GAL)," + resumenActual.getVolumenTotalDespachadoGal());
                writer.newLine();
                writer.write("Guias Emitidas," + resumenActual.getTotalGuiasEmitidas());
                writer.newLine();
                writer.write("Tanques en Alerta," + resumenActual.getTanquesEnAlerta());
                writer.newLine();
                writer.newLine();
                writer.write("N_GUIA,FECHA_EMISION,RUC,RAZON_SOCIAL,PRODUCTO,PLACA,PESO_NETO_KG,VOLUMEN_GAL,HASH_SUNAT,ESTADO");
                writer.newLine();
                for (GuiaRemision g : guiasActuales) {
                    writer.write(String.join(",",
                            limpiarCsv(g.getNumeroGuiaE()),
                            limpiarCsv(g.getFechaEmision() != null ? g.getFechaEmision().format(FORMATO_FECHA) : ""),
                            limpiarCsv(g.getRucDestinatario()),
                            limpiarCsv(g.getRazonSocialDestinatario()),
                            limpiarCsv(g.getProducto()),
                            limpiarCsv(g.getPlacaCisterna()),
                            g.getPesoNetoKg() != null ? g.getPesoNetoKg().toPlainString() : "0",
                            g.getVolumenDespachado() != null ? g.getVolumenDespachado().toPlainString() : "0",
                            limpiarCsv(g.getHashSunat()),
                            limpiarCsv(g.getEstadoEmision())));
                    writer.newLine();
                }
            } else {
                writer.write("==========================================================================");
                writer.newLine();
                writer.write("          REPORTE OPERATIVO - PETROPERU S.A. (RF06)");
                writer.newLine();
                writer.write("==========================================================================");
                writer.newLine();
                writer.write("Pedidos Aprobados       : " + resumenActual.getTotalPedidosAprobados());
                writer.newLine();
                writer.write("Pedidos Rechazados      : " + resumenActual.getTotalPedidosRechazados());
                writer.newLine();
                writer.write("Volumen Despachado (GAL): " + resumenActual.getVolumenTotalDespachadoGal());
                writer.newLine();
                writer.write("Guias Emitidas          : " + resumenActual.getTotalGuiasEmitidas());
                writer.newLine();
                writer.write("Tanques en Alerta       : " + resumenActual.getTanquesEnAlerta());
                writer.newLine();
                writer.write("--------------------------------------------------------------------------");
                writer.newLine();
                for (GuiaRemision g : guiasActuales) {
                    writer.write(String.format("%s | %s | %s | %s | Placa: %s | %s GAL | Hash: %s",
                            g.getNumeroGuiaE(),
                            g.getFechaEmision() != null ? g.getFechaEmision().format(FORMATO_FECHA) : "-",
                            g.getRazonSocialDestinatario(),
                            g.getProducto(),
                            g.getPlacaCisterna(),
                            g.getVolumenDespachado(),
                            g.getHashSunat()));
                    writer.newLine();
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Reporte exportado correctamente en:\n" + archivo.getAbsolutePath(),
                    "Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al exportar el reporte:\n" + ex.getMessage(),
                    "Error de Archivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String limpiarCsv(String val) {
        if (val == null) {
            return "";
        }
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }

    private static class UsuarioCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column == 0 || column == 4 || column == 5) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
            if (column == 5) {
                String estado = String.valueOf(value);
                comp.setFont(EstilosAccesibilidad.fuenteBase(Font.BOLD, 13));
                if ("ACTIVO".equalsIgnoreCase(estado)) {
                    comp.setBackground(rsu ? new Color(0, 110, 40) : new Color(220, 252, 231));
                    comp.setForeground(rsu ? Color.WHITE : new Color(22, 101, 52));
                } else {
                    comp.setBackground(rsu ? EstilosAccesibilidad.RSU_ALERTA_BG : EstilosAccesibilidad.STD_ALERTA_BG);
                    comp.setForeground(rsu ? Color.WHITE : EstilosAccesibilidad.STD_ALERTA_FG);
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

    private static class ReporteGuiaCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column == 5 || column == 6) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 4 || column == 8) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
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
