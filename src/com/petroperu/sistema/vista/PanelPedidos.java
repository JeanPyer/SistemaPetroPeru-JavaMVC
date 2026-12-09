package com.petroperu.sistema.vista;

import com.petroperu.sistema.controlador.PedidoController;
import com.petroperu.sistema.modelo.ClienteMayorista;
import com.petroperu.sistema.modelo.LineaCredito;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Tanque;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.VentaService;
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
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Panel comercial B2B para gestión de clientes mayoristas, crédito y solicitudes de pedidos.
 */
public class PanelPedidos extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Usuario usuarioActual;
    private final PedidoController pedidoController;

    private JComboBox<ClienteMayorista> cboCliente;
    private JComboBox<Tanque> cboTanque;
    private JLabel lblInfoCredito;
    private JLabel lblInfoTanque;
    private JTextField txtVolumen;
    private JTextField txtPrecioUnitario;
    private JLabel lblMontoEstimado;
    private JButton btnNuevoCliente;
    private JButton btnRecargarCredito;
    private JButton btnRegistrarPedido;
    private JButton btnActualizar;
    private JTable tblHistorial;
    private DefaultTableModel modeloHistorial;

    public PanelPedidos(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.pedidoController = new PedidoController();
        inicializarComponentes();
        cargarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Barra superior de gestión comercial de clientes
        JPanel pnlClientesBar = new JPanel(new BorderLayout(8, 8));
        JPanel pnlTitulos = new JPanel(new BorderLayout(2, 2));
        JLabel lblTitulo = new JLabel("Gestión Comercial B2B, Clientes Mayoristas y Líneas de Crédito");
        EstilosAccesibilidad.marcarRol(lblTitulo, EstilosAccesibilidad.ROL_TITULO);
        JLabel lblSub = new JLabel("Registre clientes mayoristas, amplíe líneas de crédito y genere solicitudes B2B.");
        EstilosAccesibilidad.marcarRol(lblSub, EstilosAccesibilidad.ROL_SUBTITULO);
        pnlTitulos.add(lblTitulo, BorderLayout.NORTH);
        pnlTitulos.add(lblSub, BorderLayout.SOUTH);

        JPanel pnlBtnsClientes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnNuevoCliente = new JButton("Nuevo Cliente Mayorista");
        EstilosAccesibilidad.marcarRol(btnNuevoCliente, EstilosAccesibilidad.ROL_EXITO);
        btnNuevoCliente.addActionListener(e -> abrirDialogoNuevoCliente());

        btnRecargarCredito = new JButton("Recargar / Ampliar Crédito");
        EstilosAccesibilidad.marcarRol(btnRecargarCredito, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnRecargarCredito.addActionListener(e -> abrirDialogoRecargarCredito());

        pnlBtnsClientes.add(btnNuevoCliente);
        pnlBtnsClientes.add(btnRecargarCredito);
        pnlClientesBar.add(pnlTitulos, BorderLayout.CENTER);
        pnlClientesBar.add(pnlBtnsClientes, BorderLayout.EAST);

        // Formulario de registro de pedido
        JPanel cardForm = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(cardForm, EstilosAccesibilidad.ROL_CARD);
        cardForm.setBorder(BorderFactory.createTitledBorder("Nueva Solicitud de Pedido B2B"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboCliente = new JComboBox<>();
        cboCliente.addActionListener(e -> actualizarInfoCredito());

        cboTanque = new JComboBox<>();
        cboTanque.addActionListener(e -> actualizarInfoTanque());

        lblInfoCredito = new JLabel("Seleccione un cliente para visualizar su línea de crédito.");
        EstilosAccesibilidad.marcarRol(lblInfoCredito, EstilosAccesibilidad.ROL_SUBTITULO);

        lblInfoTanque = new JLabel("Seleccione un producto/tanque para visualizar el stock disponible.");
        EstilosAccesibilidad.marcarRol(lblInfoTanque, EstilosAccesibilidad.ROL_SUBTITULO);

        txtVolumen = new JTextField("1000.00", 12);
        txtPrecioUnitario = new JTextField("14.50", 12);
        lblMontoEstimado = new JLabel("S/ 14,500.00");

        DocumentListener calcListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalcularMontoEstimado();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalcularMontoEstimado();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalcularMontoEstimado();
            }
        };
        txtVolumen.getDocument().addDocumentListener(calcListener);
        txtPrecioUnitario.getDocument().addDocumentListener(calcListener);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Cliente Mayorista:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        cardForm.add(cboCliente, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.45;
        cardForm.add(lblInfoCredito, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Producto / Tanque:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        cardForm.add(cboTanque, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.45;
        cardForm.add(lblInfoTanque, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Volumen (GAL):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.3;
        cardForm.add(txtVolumen, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Precio Ref. (S/ x GAL):"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.3;
        cardForm.add(txtPrecioUnitario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        cardForm.add(new JLabel("Monto Estimado:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.3;
        cardForm.add(lblMontoEstimado, gbc);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstilosAccesibilidad.marcarRol(pnlBotones, EstilosAccesibilidad.ROL_CARD);

        btnActualizar = new JButton("Actualizar");
        EstilosAccesibilidad.marcarRol(btnActualizar, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnActualizar.addActionListener(e -> cargarDatos());

        btnRegistrarPedido = new JButton("Registrar Solicitud de Pedido");
        EstilosAccesibilidad.marcarRol(btnRegistrarPedido, EstilosAccesibilidad.ROL_PRIMARIO);
        btnRegistrarPedido.addActionListener(e -> registrarPedido());

        pnlBotones.add(btnActualizar);
        pnlBotones.add(btnRegistrarPedido);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.7;
        cardForm.add(pnlBotones, gbc);

        JPanel pnlNorte = new JPanel(new BorderLayout(0, 10));
        pnlNorte.add(pnlClientesBar, BorderLayout.NORTH);
        pnlNorte.add(cardForm, BorderLayout.CENTER);
        add(pnlNorte, BorderLayout.NORTH);

        // Tabla de historial
        JPanel cardTabla = new JPanel(new BorderLayout(8, 8));
        EstilosAccesibilidad.marcarRol(cardTabla, EstilosAccesibilidad.ROL_CARD);
        cardTabla.setBorder(BorderFactory.createTitledBorder("Historial de Solicitudes de Pedido"));

        modeloHistorial = new DefaultTableModel(
                new Object[]{
                    "Código Pedido", "Fecha", "Cliente", "Producto",
                    "Volumen (GAL)", "Monto Est. (S/)", "Estado"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblHistorial = new JTable(modeloHistorial);
        tblHistorial.setDefaultRenderer(Object.class, new EstadoPedidoCellRenderer());
        tblHistorial.getTableHeader().setReorderingAllowed(false);

        cardTabla.add(new JScrollPane(tblHistorial), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);
    }

    /**
     * Carga clientes con crédito, tanques e historial de pedidos desde la base de datos.
     */
    public final void cargarDatos() {
        try {
            cargarClientes();
            cargarTanques();
            cargarHistorial();
            recalcularMontoEstimado();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los datos comerciales:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarClientes() throws SQLException {
        Object seleccionado = cboCliente.getSelectedItem();
        int idSel = (seleccionado instanceof ClienteMayorista c) ? c.getIdCliente() : -1;

        cboCliente.removeAllItems();
        List<ClienteMayorista> clientes = pedidoController.listarClientesConCredito();
        for (ClienteMayorista c : clientes) {
            cboCliente.addItem(c);
            if (c.getIdCliente() == idSel) {
                cboCliente.setSelectedItem(c);
            }
        }
        actualizarInfoCredito();
    }

    private void cargarTanques() throws SQLException {
        Object seleccionado = cboTanque.getSelectedItem();
        int idSel = (seleccionado instanceof Tanque t) ? t.getIdTanque() : -1;

        cboTanque.removeAllItems();
        List<Tanque> tanques = pedidoController.listarTanquesDisponibles();
        for (Tanque t : tanques) {
            cboTanque.addItem(t);
            if (t.getIdTanque() == idSel) {
                cboTanque.setSelectedItem(t);
            }
        }
        actualizarInfoTanque();
    }

    private void cargarHistorial() throws SQLException {
        List<SolicitudPedido> historial = pedidoController.listarHistorialPedidos();
        modeloHistorial.setRowCount(0);

        for (SolicitudPedido p : historial) {
            String clienteDesc = (p.getRucCliente() != null ? p.getRucCliente() + " - " : "")
                    + (p.getRazonSocialCliente() != null ? p.getRazonSocialCliente() : "");
            modeloHistorial.addRow(new Object[]{
                p.getCodigoPedido(),
                p.getFechaSolicitud() != null ? p.getFechaSolicitud().format(FORMATO_FECHA) : "",
                clienteDesc,
                p.getProducto(),
                String.format("%,.2f", p.getVolumenSolicitado()),
                String.format("S/ %,.2f", p.getMontoEstimado()),
                p.getEstadoPedido()
            });
        }
    }

    private void actualizarInfoCredito() {
        ClienteMayorista cliente = (ClienteMayorista) cboCliente.getSelectedItem();
        if (cliente == null) {
            lblInfoCredito.setText("Sin cliente seleccionado.");
            return;
        }
        LineaCredito lc = cliente.getLineaCredito();
        if (lc == null) {
            lblInfoCredito.setText("Línea de Crédito: NO REGISTRADA");
        } else {
            String disp = lc.getSaldoDisponible() != null
                    ? String.format("S/ %,.2f", lc.getSaldoDisponible())
                    : "S/ 0.00";
            String aprob = lc.getMontoAprobado() != null
                    ? String.format("S/ %,.2f", lc.getMontoAprobado())
                    : "S/ 0.00";
            lblInfoCredito.setText("Línea: " + lc.getEstadoLinea()
                    + " | Saldo Disponible: " + disp + " (Límite: " + aprob + ")");
        }
    }

    private void actualizarInfoTanque() {
        Tanque tanque = (Tanque) cboTanque.getSelectedItem();
        if (tanque == null) {
            lblInfoTanque.setText("Sin tanque seleccionado.");
            return;
        }
        String disp = tanque.getStockDisponible() != null ? String.format("%,.2f", tanque.getStockDisponible()) : "0.00";
        String res = tanque.getStockReservado() != null ? String.format("%,.2f", tanque.getStockReservado()) : "0.00";
        lblInfoTanque.setText("Disponible: " + disp + " GAL | Reservado: " + res + " GAL");
    }

    private void recalcularMontoEstimado() {
        try {
            BigDecimal vol = new BigDecimal(txtVolumen.getText().trim().replace(",", ""));
            BigDecimal precio = new BigDecimal(txtPrecioUnitario.getText().trim().replace(",", ""));
            if (vol.compareTo(BigDecimal.ZERO) > 0 && precio.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal total = vol.multiply(precio).setScale(2, RoundingMode.HALF_UP);
                lblMontoEstimado.setText(String.format("S/ %,.2f", total));
            } else {
                lblMontoEstimado.setText("S/ 0.00");
            }
        } catch (NumberFormatException ex) {
            lblMontoEstimado.setText("S/ 0.00");
        }
    }

    private void abrirDialogoNuevoCliente() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Registrar Nuevo Cliente Mayorista", true);
        dlg.setSize(new Dimension(520, 410));
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(pnlForm, EstilosAccesibilidad.ROL_CARD);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtRuc = new JTextField(16);
        JTextField txtRazon = new JTextField(20);
        JTextField txtDireccion = new JTextField(20);
        JTextField txtTelefono = new JTextField(14);
        JTextField txtEmail = new JTextField(20);
        JTextField txtCredito = new JTextField("150000.00", 14);

        int r = 0;
        agregarFilaDialogo(pnlForm, gbc, r++, "RUC (11 dígitos):", txtRuc);
        agregarFilaDialogo(pnlForm, gbc, r++, "Razón Social:", txtRazon);
        agregarFilaDialogo(pnlForm, gbc, r++, "Dirección Fiscal:", txtDireccion);
        agregarFilaDialogo(pnlForm, gbc, r++, "Teléfono:", txtTelefono);
        agregarFilaDialogo(pnlForm, gbc, r++, "Email Contacto:", txtEmail);
        agregarFilaDialogo(pnlForm, gbc, r, "Línea Crédito Inicial (S/):", txtCredito);

        dlg.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dlg.dispose());

        JButton btnGuardar = new JButton("Registrar Cliente");
        EstilosAccesibilidad.marcarRol(btnGuardar, EstilosAccesibilidad.ROL_PRIMARIO);
        btnGuardar.addActionListener(e -> {
            try {
                BigDecimal credito = new BigDecimal(txtCredito.getText().trim().replace(",", ""));
                ClienteMayorista nuevo = pedidoController.registrarNuevoCliente(
                        usuarioActual, txtRuc.getText(), txtRazon.getText(), txtDireccion.getText(),
                        txtTelefono.getText(), txtEmail.getText(), credito);
                dlg.dispose();
                cargarDatos();
                seleccionarClientePorId(nuevo.getIdCliente());
                JOptionPane.showMessageDialog(this,
                        "Cliente " + nuevo.getRazonSocial() + " registrado con línea VIGENTE de S/ "
                        + String.format("%,.2f", credito),
                        "Cliente Registrado", JOptionPane.INFORMATION_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Ingrese un monto válido para la línea de crédito.",
                        "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Validación", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Error al registrar el cliente mayorista:\n" + ex.getMessage(),
                        "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }
        });

        pnlBtns.add(btnCancelar);
        pnlBtns.add(btnGuardar);
        dlg.add(pnlBtns, BorderLayout.SOUTH);

        EstilosAccesibilidad.aplicarTema(dlg.getContentPane());
        dlg.setVisible(true);
    }

    private void abrirDialogoRecargarCredito() {
        ClienteMayorista cliente = (ClienteMayorista) cboCliente.getSelectedItem();
        if (cliente == null || cliente.getLineaCredito() == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un cliente que cuente con una línea de crédito registrada.",
                    "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LineaCredito lc = cliente.getLineaCredito();
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Recargar / Ampliar Línea de Crédito", true);
        dlg.setSize(new Dimension(490, 320));
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(pnlForm, EstilosAccesibilidad.ROL_CARD);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtMontoAdicional = new JTextField("50000.00", 14);
        int r = 0;
        agregarFilaDialogo(pnlForm, gbc, r++, "Cliente:", new JLabel(cliente.toString()));
        agregarFilaDialogo(pnlForm, gbc, r++, "Estado Actual:", new JLabel(lc.getEstadoLinea()));
        agregarFilaDialogo(pnlForm, gbc, r++, "Monto Aprobado Actual:",
                new JLabel(String.format("S/ %,.2f", lc.getMontoAprobado())));
        agregarFilaDialogo(pnlForm, gbc, r++, "Saldo Disponible Actual:",
                new JLabel(String.format("S/ %,.2f", lc.getSaldoDisponible())));
        agregarFilaDialogo(pnlForm, gbc, r, "Monto Adicional a Recargar (S/):", txtMontoAdicional);

        dlg.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dlg.dispose());

        JButton btnConfirmar = new JButton("Aplicar Recarga");
        EstilosAccesibilidad.marcarRol(btnConfirmar, EstilosAccesibilidad.ROL_PRIMARIO);
        btnConfirmar.addActionListener(e -> {
            try {
                BigDecimal adicional = new BigDecimal(txtMontoAdicional.getText().trim().replace(",", ""));
                LineaCredito actualizada = pedidoController.recargarAmpliarCredito(
                        usuarioActual, cliente.getIdCliente(), adicional);
                dlg.dispose();
                cargarDatos();
                JOptionPane.showMessageDialog(this,
                        "Línea de crédito actualizada correctamente.\n"
                        + "Estado: " + actualizada.getEstadoLinea()
                        + " | Nuevo Saldo Disponible: S/ " + String.format("%,.2f", actualizada.getSaldoDisponible()),
                        "Crédito Actualizado", JOptionPane.INFORMATION_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Ingrese un monto numérico válido.",
                        "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                        "Validación", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Error al ampliar la línea de crédito:\n" + ex.getMessage(),
                        "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }
        });

        pnlBtns.add(btnCancelar);
        pnlBtns.add(btnConfirmar);
        dlg.add(pnlBtns, BorderLayout.SOUTH);

        EstilosAccesibilidad.aplicarTema(dlg.getContentPane());
        dlg.setVisible(true);
    }

    private void seleccionarClientePorId(int idCliente) {
        for (int i = 0; i < cboCliente.getItemCount(); i++) {
            ClienteMayorista item = cboCliente.getItemAt(i);
            if (item != null && item.getIdCliente() == idCliente) {
                cboCliente.setSelectedIndex(i);
                break;
            }
        }
    }

    private void agregarFilaDialogo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, Component comp) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void registrarPedido() {
        ClienteMayorista cliente = (ClienteMayorista) cboCliente.getSelectedItem();
        Tanque tanque = (Tanque) cboTanque.getSelectedItem();
        if (cliente == null || tanque == null) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un cliente mayorista y un tanque/producto.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal volumen;
        BigDecimal precio;
        try {
            volumen = new BigDecimal(txtVolumen.getText().trim().replace(",", ""));
            precio = new BigDecimal(txtPrecioUnitario.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese valores numéricos válidos para volumen y precio unitario.",
                    "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            SolicitudPedido resultado = pedidoController.registrarPedido(
                    usuarioActual,
                    cliente.getIdCliente(),
                    tanque.getIdTanque(),
                    volumen,
                    precio);

            cargarDatos();

            if (VentaService.ESTADO_APROBADO.equals(resultado.getEstadoPedido())) {
                JOptionPane.showMessageDialog(this,
                        "Pedido " + resultado.getCodigoPedido() + " APROBADO.\n"
                        + "Se actualizó la línea de crédito y se reservó el volumen en tanque.",
                        "Pedido Aprobado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Pedido " + resultado.getCodigoPedido() + " registrado como RECHAZADO.\n"
                        + "Motivo: " + resultado.getMotivoRechazo(),
                        "Pedido Rechazado", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Pedido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar la solicitud de pedido:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class EstadoPedidoCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column == 4 || column == 5) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 6) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
            String estado = String.valueOf(table.getValueAt(row, 6));

            if (column == 6) {
                comp.setFont(EstilosAccesibilidad.fuenteBase(Font.BOLD, 13));
                if ("APROBADO".equals(estado)) {
                    comp.setBackground(rsu ? new Color(0, 110, 40) : new Color(220, 252, 231));
                    comp.setForeground(rsu ? Color.WHITE : new Color(22, 101, 52));
                } else if ("RECHAZADO".equals(estado)) {
                    comp.setBackground(rsu ? EstilosAccesibilidad.RSU_ALERTA_BG : EstilosAccesibilidad.STD_ALERTA_BG);
                    comp.setForeground(rsu ? Color.WHITE : EstilosAccesibilidad.STD_ALERTA_FG);
                } else {
                    comp.setBackground(rsu ? new Color(0, 85, 130) : new Color(219, 234, 254));
                    comp.setForeground(rsu ? Color.WHITE : new Color(30, 64, 175));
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
