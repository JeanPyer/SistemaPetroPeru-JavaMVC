package com.petroperu.sistema.vista;

import com.petroperu.sistema.modelo.Usuario;
import com.petroperu.sistema.servicio.PermisoService;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 * Ventana principal con control de acceso basado en roles (RBAC) validado vía PermisoService.
 */
public class FrmMenuPrincipal extends JFrame {

    private final Usuario usuarioActual;
    private final Runnable temaListener = this::aplicarEstilosVentana;

    private JButton btnModoAccesible;
    private JButton btnCerrarSesion;
    private JTabbedPane tabPrincipal;

    private PanelTanques panelTanques;
    private PanelPedidos panelPedidos;
    private PanelDespacho panelDespacho;
    private PanelAdministracion panelAdministracion;

    public FrmMenuPrincipal(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        inicializarComponentes();
        EstilosAccesibilidad.registrarListener(temaListener);
        aplicarEstilosVentana();
    }

    private void inicializarComponentes() {
        setTitle("PETROPERÚ S.A. - Sistema Integrado de Gestión Comercial y Despacho");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1300, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        // Cabecera principal
        JPanel pnlHeader = new JPanel(new BorderLayout(16, 0));
        EstilosAccesibilidad.marcarRol(pnlHeader, EstilosAccesibilidad.ROL_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel pnlInfoIzq = new JPanel(new BorderLayout(0, 2));
        EstilosAccesibilidad.marcarRol(pnlInfoIzq, EstilosAccesibilidad.ROL_HEADER);
        JLabel lblTitulo = new JLabel("PETROPERÚ S.A. — Gestión Comercial y Despacho de Combustibles");
        EstilosAccesibilidad.marcarRol(lblTitulo, EstilosAccesibilidad.ROL_HEADER);
        JLabel lblUsuario = new JLabel("Operador: " + usuarioActual.getNombreCompleto()
                + "   |   Rol: " + usuarioActual.getRolNormalizado());
        EstilosAccesibilidad.marcarRol(lblUsuario, EstilosAccesibilidad.ROL_HEADER);
        pnlInfoIzq.add(lblTitulo, BorderLayout.NORTH);
        pnlInfoIzq.add(lblUsuario, BorderLayout.SOUTH);

        JPanel pnlAccionesHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        EstilosAccesibilidad.marcarRol(pnlAccionesHeader, EstilosAccesibilidad.ROL_HEADER);

        btnModoAccesible = new JButton();
        EstilosAccesibilidad.marcarRol(btnModoAccesible, EstilosAccesibilidad.ROL_ACCESIBILIDAD_BTN);
        btnModoAccesible.addActionListener(e -> EstilosAccesibilidad.alternarModo());

        btnCerrarSesion = new JButton("Cerrar Sesión");
        EstilosAccesibilidad.marcarRol(btnCerrarSesion, EstilosAccesibilidad.ROL_PRIMARIO);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        pnlAccionesHeader.add(btnModoAccesible);
        pnlAccionesHeader.add(btnCerrarSesion);

        pnlHeader.add(pnlInfoIzq, BorderLayout.CENTER);
        pnlHeader.add(pnlAccionesHeader, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // Construcción de pestañas según PermisoService (RBAC)
        tabPrincipal = new JTabbedPane();
        configurarPestanasPorRol();

        tabPrincipal.addChangeListener(e -> {
            Component sel = tabPrincipal.getSelectedComponent();
            if (sel == panelTanques && panelTanques != null) {
                panelTanques.cargarDatos();
            } else if (sel == panelPedidos && panelPedidos != null) {
                panelPedidos.cargarDatos();
            } else if (sel == panelDespacho && panelDespacho != null) {
                panelDespacho.cargarDatos();
            } else if (sel == panelAdministracion && panelAdministracion != null) {
                panelAdministracion.cargarDatos();
            }
        });

        add(tabPrincipal, BorderLayout.CENTER);
    }

    private void configurarPestanasPorRol() {
        if (PermisoService.puedeConsultarTanques(usuarioActual)) {
            panelTanques = new PanelTanques(usuarioActual);
            tabPrincipal.addTab("Gestión de Tanques", panelTanques);
        }

        if (PermisoService.puedeGestionarVentasYClientes(usuarioActual)) {
            panelPedidos = new PanelPedidos(usuarioActual);
            tabPrincipal.addTab("Pedidos B2B y Clientes", panelPedidos);
        }

        if (PermisoService.puedeProgramarYPesarDespacho(usuarioActual)
                || PermisoService.puedeEmitirGuiaRemision(usuarioActual)) {
            panelDespacho = new PanelDespacho(usuarioActual);
            tabPrincipal.addTab("Programación y Despacho", panelDespacho);
        }

        if (PermisoService.puedeAdministrarYReportes(usuarioActual)) {
            panelAdministracion = new PanelAdministracion(usuarioActual);
            tabPrincipal.addTab("Administración y Reportes", panelAdministracion);
        }

        if (tabPrincipal.getTabCount() == 0) {
            JPanel pnlSinAcceso = new JPanel(new BorderLayout());
            JLabel lblAviso = new JLabel(
                    "El rol '" + usuarioActual.getRolNormalizado()
                    + "' no tiene módulos asignados. Contacte al Administrador.",
                    SwingConstants.CENTER);
            EstilosAccesibilidad.marcarRol(lblAviso, EstilosAccesibilidad.ROL_TITULO);
            pnlSinAcceso.add(lblAviso, BorderLayout.CENTER);
            tabPrincipal.addTab("Acceso Restringido", pnlSinAcceso);
        }
    }

    private void cerrarSesion() {
        EstilosAccesibilidad.removerListener(temaListener);
        FrmLogin login = new FrmLogin();
        login.setVisible(true);
        dispose();
    }

    private void aplicarEstilosVentana() {
        btnModoAccesible.setText(EstilosAccesibilidad.isModoAccesible()
                ? "Modo Estándar"
                : "Modo Accesible (RSU)");
        EstilosAccesibilidad.aplicarTema(getContentPane());
    }

    @Override
    public void dispose() {
        EstilosAccesibilidad.removerListener(temaListener);
        super.dispose();
    }
}
