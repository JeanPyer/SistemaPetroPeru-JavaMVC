package com.petroperu.sistema.vista;

import com.petroperu.sistema.controlador.DespachoController;
import com.petroperu.sistema.modelo.GuiaRemision;
import com.petroperu.sistema.modelo.OrdenDespacho;
import com.petroperu.sistema.modelo.Pesaje;
import com.petroperu.sistema.modelo.SolicitudPedido;
import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.DespachoService;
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
 * Panel del flujo de despacho en 3 pasos con segregación estricta por roles (RBAC):
 * Paso 1 (DESPACHADOR/ADMIN): Programar cisterna -> PROGRAMADA
 * Paso 2 (DESPACHADOR/ADMIN): Pesaje con tolerancia +/-5% CU03 -> LLENADO_CONCLUIDO
 * Paso 3 (FACTURADOR/ADMIN): Emisión de Guía de Remisión Electrónica -> DESPACHADA / FACTURADO
 */
public class PanelDespacho extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Usuario usuarioActual;
    private final boolean puedeProgramarYPesar;
    private final boolean puedeEmitirGuia;
    private final DespachoController despachoController;

    // Tarjetas de los 3 pasos
    private JPanel cardPaso1;
    private JPanel cardPaso2;
    private JPanel cardPaso3;

    // Paso 1: Programación de cisterna
    private JComboBox<SolicitudPedido> cboPedidosAprobados;
    private JTextField txtPlaca;
    private JTextField txtDniConductor;
    private JTextField txtNombreConductor;
    private JButton btnProgramar;

    // Paso 2: Pesaje y confirmación de llenado
    private JComboBox<OrdenDespacho> cboOrdenesProgramadas;
    private JTextField txtPesoInicial;
    private JTextField txtPesoFinal;
    private JLabel lblCalculoBalanza;
    private JButton btnRegistrarPesaje;

    // Paso 3: Emisión de Guía de Remisión Electrónica
    private JComboBox<OrdenDespacho> cboOrdenesLlenadoConcluido;
    private JLabel lblResumenFacturacion;
    private JButton btnEmitirGuia;

    // Tabla de órdenes y consulta de guía
    private JTable tblOrdenes;
    private DefaultTableModel modeloOrdenes;
    private List<OrdenDespacho> ordenesActuales;
    private JButton btnActualizar;
    private JButton btnVerGuia;

    public PanelDespacho(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.puedeProgramarYPesar = PermisoService.puedeProgramarYPesarDespacho(usuarioActual);
        this.puedeEmitirGuia = PermisoService.puedeEmitirGuiaRemision(usuarioActual);
        this.despachoController = new DespachoController();
        inicializarComponentes();
        aplicarSegregacionRBAC();
        cargarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Contenedor superior con GridBagLayout para que los paneles ocultos no dejen huecos
        JPanel pnlPasos = new JPanel(new GridBagLayout());
        GridBagConstraints gbcPasos = new GridBagConstraints();
        gbcPasos.gridy = 0;
        gbcPasos.fill = GridBagConstraints.BOTH;
        gbcPasos.weightx = 1.0;
        gbcPasos.weighty = 1.0;
        gbcPasos.insets = new Insets(0, 0, 0, 10);

        cardPaso1 = crearCardPaso1Programacion();
        cardPaso2 = crearCardPaso2Pesaje();
        cardPaso3 = crearCardPaso3Facturacion();

        gbcPasos.gridx = 0;
        pnlPasos.add(cardPaso1, gbcPasos);

        gbcPasos.gridx = 1;
        pnlPasos.add(cardPaso2, gbcPasos);

        gbcPasos.gridx = 2;
        gbcPasos.insets = new Insets(0, 0, 0, 0);
        pnlPasos.add(cardPaso3, gbcPasos);

        add(pnlPasos, BorderLayout.NORTH);

        // Tabla inferior de órdenes de despacho
        JPanel cardTabla = new JPanel(new BorderLayout(8, 8));
        EstilosAccesibilidad.marcarRol(cardTabla, EstilosAccesibilidad.ROL_CARD);
        cardTabla.setBorder(BorderFactory.createTitledBorder("Órdenes de Despacho y Guías de Remisión"));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstilosAccesibilidad.marcarRol(pnlToolbar, EstilosAccesibilidad.ROL_CARD);

        btnActualizar = new JButton("Actualizar Listas");
        EstilosAccesibilidad.marcarRol(btnActualizar, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnActualizar.addActionListener(e -> cargarDatos());

        btnVerGuia = new JButton("Ver Guía de Remisión");
        EstilosAccesibilidad.marcarRol(btnVerGuia, EstilosAccesibilidad.ROL_EXITO);
        btnVerGuia.addActionListener(e -> verGuiaSeleccionada());

        pnlToolbar.add(btnActualizar);
        pnlToolbar.add(btnVerGuia);
        cardTabla.add(pnlToolbar, BorderLayout.NORTH);

        modeloOrdenes = new DefaultTableModel(
                new Object[]{
                    "Código Orden", "Pedido", "Cliente", "Producto", "Tanque",
                    "Vol. Autorizado", "Placa", "Conductor", "Estado", "F. Programación"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblOrdenes = new JTable(modeloOrdenes);
        tblOrdenes.setDefaultRenderer(Object.class, new OrdenDespachoCellRenderer());
        tblOrdenes.getTableHeader().setReorderingAllowed(false);

        cardTabla.add(new JScrollPane(tblOrdenes), BorderLayout.CENTER);
        add(cardTabla, BorderLayout.CENTER);
    }

    private JPanel crearCardPaso1Programacion() {
        JPanel card = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(card, EstilosAccesibilidad.ROL_CARD);
        card.setBorder(BorderFactory.createTitledBorder("1. Programar Cisterna (APROBADO -> PROGRAMADA)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboPedidosAprobados = new JComboBox<>();
        txtPlaca = new JTextField(12);
        txtDniConductor = new JTextField(12);
        txtNombreConductor = new JTextField(16);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        card.add(new JLabel("Pedido Aprobado:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(cboPedidosAprobados, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        card.add(new JLabel("Placa Cisterna:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtPlaca, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        card.add(new JLabel("DNI Conductor:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtDniConductor, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        card.add(new JLabel("Conductor:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtNombreConductor, gbc);

        btnProgramar = new JButton("Programar Cisterna");
        EstilosAccesibilidad.marcarRol(btnProgramar, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnProgramar.addActionListener(e -> programarCisterna());

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        EstilosAccesibilidad.marcarRol(pnlBtn, EstilosAccesibilidad.ROL_CARD);
        pnlBtn.add(btnProgramar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        card.add(pnlBtn, gbc);

        return card;
    }

    private JPanel crearCardPaso2Pesaje() {
        JPanel card = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(card, EstilosAccesibilidad.ROL_CARD);
        card.setBorder(BorderFactory.createTitledBorder("2. Registro de Pesaje (+/- 5% CU03)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboOrdenesProgramadas = new JComboBox<>();
        cboOrdenesProgramadas.addActionListener(e -> recalcularPesajePreview());
        txtPesoInicial = new JTextField("12000.00", 12);
        txtPesoFinal = new JTextField("15200.00", 12);
        lblCalculoBalanza = new JLabel("Neto: 3,200.00 kg | Vol: 1,000.00 GAL");
        EstilosAccesibilidad.marcarRol(lblCalculoBalanza, EstilosAccesibilidad.ROL_SUBTITULO);

        DocumentListener pesajeListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalcularPesajePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalcularPesajePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalcularPesajePreview();
            }
        };
        txtPesoInicial.getDocument().addDocumentListener(pesajeListener);
        txtPesoFinal.getDocument().addDocumentListener(pesajeListener);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        card.add(new JLabel("Orden PROGRAMADA:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(cboOrdenesProgramadas, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        card.add(new JLabel("Peso Inicial (kg):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtPesoInicial, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        card.add(new JLabel("Peso Final (kg):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtPesoFinal, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(lblCalculoBalanza, gbc);

        btnRegistrarPesaje = new JButton("Confirmar Llenado y Pesaje");
        EstilosAccesibilidad.marcarRol(btnRegistrarPesaje, EstilosAccesibilidad.ROL_SECUNDARIO);
        btnRegistrarPesaje.addActionListener(e -> registrarPesajeYConfirmarLlenado());

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        EstilosAccesibilidad.marcarRol(pnlBtn, EstilosAccesibilidad.ROL_CARD);
        pnlBtn.add(btnRegistrarPesaje);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        card.add(pnlBtn, gbc);

        return card;
    }

    private JPanel crearCardPaso3Facturacion() {
        JPanel card = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(card, EstilosAccesibilidad.ROL_CARD);
        card.setBorder(BorderFactory.createTitledBorder("3. Emisión de Guía de Remisión Electrónica"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboOrdenesLlenadoConcluido = new JComboBox<>();
        cboOrdenesLlenadoConcluido.addActionListener(e -> actualizarResumenFacturacion());

        lblResumenFacturacion = new JLabel("Seleccione una orden con LLENADO_CONCLUIDO.");
        EstilosAccesibilidad.marcarRol(lblResumenFacturacion, EstilosAccesibilidad.ROL_SUBTITULO);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        card.add(new JLabel("Orden Concluida:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(cboOrdenesLlenadoConcluido, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        card.add(lblResumenFacturacion, gbc);

        btnEmitirGuia = new JButton("Emitir Guía de Remisión Electrónica");
        EstilosAccesibilidad.marcarRol(btnEmitirGuia, EstilosAccesibilidad.ROL_PRIMARIO);
        btnEmitirGuia.addActionListener(e -> emitirGuiaRemision());

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        EstilosAccesibilidad.marcarRol(pnlBtn, EstilosAccesibilidad.ROL_CARD);
        pnlBtn.add(btnEmitirGuia);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        card.add(pnlBtn, gbc);

        return card;
    }

    private void aplicarSegregacionRBAC() {
        // Caso FACTURADOR: oculta completamente secciones 1 y 2
        cardPaso1.setVisible(puedeProgramarYPesar);
        cardPaso2.setVisible(puedeProgramarYPesar);

        // Caso DESPACHADOR: oculta completamente sección 3 y botón Emitir Guía
        cardPaso3.setVisible(puedeEmitirGuia);
        btnEmitirGuia.setVisible(puedeEmitirGuia);
        btnEmitirGuia.setEnabled(puedeEmitirGuia);
    }

    /**
     * Recarga pedidos aprobados, órdenes programadas, órdenes concluidas e historial de órdenes.
     */
    public final void cargarDatos() {
        try {
            cboPedidosAprobados.removeAllItems();
            for (SolicitudPedido p : despachoController.listarPedidosAprobados()) {
                cboPedidosAprobados.addItem(p);
            }

            cboOrdenesProgramadas.removeAllItems();
            for (OrdenDespacho o : despachoController.listarOrdenesProgramadas()) {
                cboOrdenesProgramadas.addItem(o);
            }

            cboOrdenesLlenadoConcluido.removeAllItems();
            for (OrdenDespacho o : despachoController.listarOrdenesLlenadoConcluido()) {
                cboOrdenesLlenadoConcluido.addItem(o);
            }

            ordenesActuales = despachoController.listarTodasLasOrdenes();
            modeloOrdenes.setRowCount(0);
            for (OrdenDespacho o : ordenesActuales) {
                modeloOrdenes.addRow(new Object[]{
                    o.getCodigoOrden(),
                    o.getCodigoPedido(),
                    o.getRazonSocialCliente(),
                    o.getProducto(),
                    o.getCodigoTanque(),
                    o.getVolumenAutorizado() != null ? String.format("%,.2f GAL", o.getVolumenAutorizado()) : "-",
                    o.getPlacaCisterna(),
                    o.getConductorNombre() + " (" + o.getConductorDni() + ")",
                    o.getEstadoOrden(),
                    o.getFechaProgramacion() != null ? o.getFechaProgramacion().format(FORMATO_FECHA) : "-"
                });
            }
            recalcularPesajePreview();
            actualizarResumenFacturacion();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar datos de despacho:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recalcularPesajePreview() {
        try {
            BigDecimal inicial = new BigDecimal(txtPesoInicial.getText().trim().replace(",", ""));
            BigDecimal fin = new BigDecimal(txtPesoFinal.getText().trim().replace(",", ""));
            if (inicial.compareTo(BigDecimal.ZERO) > 0 && fin.compareTo(inicial) > 0) {
                BigDecimal neto = fin.subtract(inicial).setScale(2, RoundingMode.HALF_UP);
                BigDecimal volumen = neto.divide(DespachoService.FACTOR_DENSIDAD_GALON, 2, RoundingMode.HALF_UP);
                String texto = String.format("Neto: %,.2f kg | Vol: %,.2f GAL", neto, volumen);
                OrdenDespacho sel = (OrdenDespacho) cboOrdenesProgramadas.getSelectedItem();
                if (sel != null && sel.getVolumenAutorizado() != null) {
                    texto += String.format(" (Aut: %,.2f)", sel.getVolumenAutorizado());
                }
                lblCalculoBalanza.setText(texto);
            } else {
                lblCalculoBalanza.setText("El peso final debe ser mayor al peso inicial.");
            }
        } catch (NumberFormatException ex) {
            lblCalculoBalanza.setText("Ingrese pesos válidos en kilogramos.");
        }
    }

    private void actualizarResumenFacturacion() {
        OrdenDespacho sel = (OrdenDespacho) cboOrdenesLlenadoConcluido.getSelectedItem();
        if (sel == null) {
            lblResumenFacturacion.setText("Sin órdenes en estado LLENADO_CONCLUIDO.");
        } else {
            lblResumenFacturacion.setText(sel.getRazonSocialCliente() + " | " + sel.getProducto());
        }
    }

    private void programarCisterna() {
        SolicitudPedido pedido = (SolicitudPedido) cboPedidosAprobados.getSelectedItem();
        if (pedido == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay pedidos aprobados pendientes de programación.",
                    "Sin Pedidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            OrdenDespacho orden = despachoController.programarCisterna(
                    usuarioActual,
                    pedido.getIdSolicitud(),
                    txtPlaca.getText(),
                    txtDniConductor.getText(),
                    txtNombreConductor.getText());

            txtPlaca.setText("");
            txtDniConductor.setText("");
            txtNombreConductor.setText("");
            cargarDatos();

            JOptionPane.showMessageDialog(this,
                    "Orden de Despacho " + orden.getCodigoOrden() + " programada en estado PROGRAMADA.",
                    "Paso 1 Completado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Programación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al programar la cisterna:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarPesajeYConfirmarLlenado() {
        OrdenDespacho orden = (OrdenDespacho) cboOrdenesProgramadas.getSelectedItem();
        if (orden == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay órdenes en estado PROGRAMADA pendientes de pesaje.",
                    "Sin Órdenes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal pesoInicial;
        BigDecimal pesoFinal;
        try {
            pesoInicial = new BigDecimal(txtPesoInicial.getText().trim().replace(",", ""));
            pesoFinal = new BigDecimal(txtPesoFinal.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese valores numéricos válidos para peso inicial y peso final.",
                    "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Pesaje pesaje = despachoController.registrarPesajeYConfirmarLlenado(
                    usuarioActual,
                    orden.getIdOrden(),
                    pesoInicial,
                    pesoFinal);

            cargarDatos();
            JOptionPane.showMessageDialog(this,
                    "Pesaje registrado para " + orden.getCodigoOrden() + ".\n"
                    + "Peso Neto: " + String.format("%,.2f kg", pesaje.getPesoNetoKg())
                    + " | Volumen Calculado: " + String.format("%,.2f GAL", pesaje.getVolumenCalculadoGal()) + "\n"
                    + "Estado actualizado a LLENADO_CONCLUIDO (listo para facturación).",
                    "Paso 2 Completado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Alerta de Auditoría / Bloqueo", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Pesaje", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar pesaje:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emitirGuiaRemision() {
        OrdenDespacho orden = (OrdenDespacho) cboOrdenesLlenadoConcluido.getSelectedItem();
        if (orden == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay órdenes en estado LLENADO_CONCLUIDO para emitir guía.",
                    "Sin Órdenes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            GuiaRemision guia = despachoController.emitirGuiaRemisionElectronica(usuarioActual, orden.getIdOrden());
            cargarDatos();
            mostrarDialogoGuia(guia);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación de Facturación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al emitir la Guía de Remisión Electrónica:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verGuiaSeleccionada() {
        int fila = tblOrdenes.getSelectedRow();
        if (fila < 0 || ordenesActuales == null || fila >= ordenesActuales.size()) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una orden despachada de la tabla.",
                    "Selección Requerida", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        OrdenDespacho orden = ordenesActuales.get(fila);
        try {
            GuiaRemision guia = despachoController.obtenerGuiaPorOrden(orden.getIdOrden());
            if (guia == null) {
                JOptionPane.showMessageDialog(this,
                        "La orden " + orden.getCodigoOrden() + " aún no cuenta con Guía de Remisión emitida.",
                        "Sin Guía", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            mostrarDialogoGuia(guia);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar la Guía de Remisión:\n" + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarDialogoGuia(GuiaRemision guia) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Guía de Remisión Electrónica - " + guia.getNumeroGuiaE(), true);
        dialogo.setSize(new Dimension(620, 490));
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        EstilosAccesibilidad.marcarRol(pnlHeader, EstilosAccesibilidad.ROL_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel lblEncabezado = new JLabel("GUÍA DE REMISIÓN ELECTRÓNICA - PETROPERÚ S.A.");
        EstilosAccesibilidad.marcarRol(lblEncabezado, EstilosAccesibilidad.ROL_HEADER);
        JLabel lblCorrelativo = new JLabel("N° " + guia.getNumeroGuiaE());
        EstilosAccesibilidad.marcarRol(lblCorrelativo, EstilosAccesibilidad.ROL_HEADER);
        pnlHeader.add(lblEncabezado, BorderLayout.WEST);
        pnlHeader.add(lblCorrelativo, BorderLayout.EAST);
        dialogo.add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlDatos = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(pnlDatos, EstilosAccesibilidad.ROL_CARD);
        pnlDatos.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        agregarFilaGuia(pnlDatos, gbc, row++, "N° Guía Electrónica:", guia.getNumeroGuiaE());
        agregarFilaGuia(pnlDatos, gbc, row++, "Fecha de Emisión:",
                guia.getFechaEmision() != null ? guia.getFechaEmision().format(FORMATO_FECHA) : "-");
        agregarFilaGuia(pnlDatos, gbc, row++, "Estado Emisión:", guia.getEstadoEmision());
        agregarFilaGuia(pnlDatos, gbc, row++, "Hash SUNAT (UUID):", guia.getHashSunat());
        agregarFilaGuia(pnlDatos, gbc, row++, "Destinatario:",
                (guia.getRucDestinatario() != null ? guia.getRucDestinatario() + " - " : "")
                + (guia.getRazonSocialDestinatario() != null ? guia.getRazonSocialDestinatario() : "-"));
        agregarFilaGuia(pnlDatos, gbc, row++, "Dirección Fiscal:", guia.getDireccionLlegada());
        agregarFilaGuia(pnlDatos, gbc, row++, "Unidad / Placa:", guia.getPlacaCisterna());
        agregarFilaGuia(pnlDatos, gbc, row++, "Conductor:",
                (guia.getConductorNombre() != null ? guia.getConductorNombre() : "-")
                + " (DNI: " + (guia.getConductorDni() != null ? guia.getConductorDni() : "-") + ")");
        agregarFilaGuia(pnlDatos, gbc, row++, "Producto:", guia.getProducto());
        agregarFilaGuia(pnlDatos, gbc, row++, "Peso Neto (Balanza):",
                guia.getPesoNetoKg() != null ? String.format("%,.2f kg", guia.getPesoNetoKg()) : "-");
        agregarFilaGuia(pnlDatos, gbc, row, "Volumen Despachado:",
                guia.getVolumenDespachado() != null ? String.format("%,.2f GAL", guia.getVolumenDespachado()) : "-");

        dialogo.add(new JScrollPane(pnlDatos), BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JButton btnCerrar = new JButton("Cerrar");
        EstilosAccesibilidad.marcarRol(btnCerrar, EstilosAccesibilidad.ROL_PRIMARIO);
        btnCerrar.addActionListener(e -> dialogo.dispose());
        pnlFooter.add(btnCerrar);
        dialogo.add(pnlFooter, BorderLayout.SOUTH);

        EstilosAccesibilidad.aplicarTema(dialogo.getContentPane());
        dialogo.setVisible(true);
    }

    private void agregarFilaGuia(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, String valor) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JLabel lblValor = new JLabel(valor != null ? valor : "-");
        EstilosAccesibilidad.marcarRol(lblValor, EstilosAccesibilidad.ROL_SUBTITULO);
        panel.add(lblValor, gbc);
    }

    private static class OrdenDespachoCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (column == 5) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (column == 0 || column == 1 || column == 4 || column == 6 || column == 8) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                return comp;
            }

            boolean rsu = EstilosAccesibilidad.isModoAccesible();
            String estado = String.valueOf(table.getValueAt(row, 8));

            if (column == 8) {
                comp.setFont(EstilosAccesibilidad.fuenteBase(Font.BOLD, 13));
                if ("DESPACHADA".equals(estado)) {
                    comp.setBackground(rsu ? new Color(0, 110, 40) : new Color(220, 252, 231));
                    comp.setForeground(rsu ? Color.WHITE : new Color(22, 101, 52));
                } else if ("LLENADO_CONCLUIDO".equals(estado)) {
                    comp.setBackground(rsu ? new Color(0, 85, 130) : new Color(219, 234, 254));
                    comp.setForeground(rsu ? Color.WHITE : new Color(30, 64, 175));
                } else {
                    comp.setBackground(rsu ? new Color(150, 75, 0) : EstilosAccesibilidad.STD_NARANJA_BG);
                    comp.setForeground(rsu ? Color.WHITE : EstilosAccesibilidad.STD_NARANJA_FG);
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
