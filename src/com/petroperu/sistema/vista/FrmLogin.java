package com.petroperu.sistema.vista;

import com.petroperu.sistema.controlador.LoginController;
import com.petroperu.sistema.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Ventana de inicio de sesión del Sistema Integrado de Gestión Comercial y Despacho.
 */
public class FrmLogin extends JFrame {

    private final LoginController loginController;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JButton btnAccesibilidad;
    private JLabel lblMensaje;
    private final Runnable temaListener = this::aplicarEstilosVentana;

    public FrmLogin() {
        this.loginController = new LoginController();
        inicializarComponentes();
        EstilosAccesibilidad.registrarListener(temaListener);
        aplicarEstilosVentana();
    }

    private void inicializarComponentes() {
        setTitle("PETROPERÚ S.A. - Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 420));
        setSize(540, 440);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        // Cabecera corporativa
        JPanel pnlHeader = new JPanel(new BorderLayout());
        EstilosAccesibilidad.marcarRol(pnlHeader, EstilosAccesibilidad.ROL_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblMarca = new JLabel("PETROPERÚ S.A.", SwingConstants.LEFT);
        EstilosAccesibilidad.marcarRol(lblMarca, EstilosAccesibilidad.ROL_HEADER);

        JLabel lblSistema = new JLabel("Sistema Integrado de Gestión Comercial y Despacho");
        EstilosAccesibilidad.marcarRol(lblSistema, EstilosAccesibilidad.ROL_HEADER);

        JPanel pnlTitulos = new JPanel(new BorderLayout(0, 4));
        EstilosAccesibilidad.marcarRol(pnlTitulos, EstilosAccesibilidad.ROL_HEADER);
        pnlTitulos.add(lblMarca, BorderLayout.NORTH);
        pnlTitulos.add(lblSistema, BorderLayout.SOUTH);

        btnAccesibilidad = new JButton();
        EstilosAccesibilidad.marcarRol(btnAccesibilidad, EstilosAccesibilidad.ROL_ACCESIBILIDAD_BTN);
        btnAccesibilidad.addActionListener(e -> EstilosAccesibilidad.alternarModo());

        pnlHeader.add(pnlTitulos, BorderLayout.CENTER);
        pnlHeader.add(btnAccesibilidad, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // Contenedor central
        JPanel pnlCentro = new JPanel(new GridBagLayout());
        pnlCentro.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel cardLogin = new JPanel(new GridBagLayout());
        EstilosAccesibilidad.marcarRol(cardLogin, EstilosAccesibilidad.ROL_CARD);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTituloCard = new JLabel("Control de Acceso de Operadores");
        EstilosAccesibilidad.marcarRol(lblTituloCard, EstilosAccesibilidad.ROL_TITULO);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        cardLogin.add(lblTituloCard, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.gridx = 0;
        gbc.gridy = 1;
        cardLogin.add(new JLabel("Usuario:"), gbc);

        txtUsername = new JTextField(20);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cardLogin.add(txtUsername, gbc);

        gbc.weightx = 0.0;
        gbc.gridx = 0;
        gbc.gridy = 2;
        cardLogin.add(new JLabel("Contraseña:"), gbc);

        txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cardLogin.add(txtPassword, gbc);

        lblMensaje = new JLabel(" ", SwingConstants.CENTER);
        EstilosAccesibilidad.marcarRol(lblMensaje, EstilosAccesibilidad.ROL_SUBTITULO);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        cardLogin.add(lblMensaje, gbc);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        EstilosAccesibilidad.marcarRol(pnlBotones, EstilosAccesibilidad.ROL_CARD);
        btnIngresar = new JButton("Iniciar Sesión");
        EstilosAccesibilidad.marcarRol(btnIngresar, EstilosAccesibilidad.ROL_PRIMARIO);
        btnIngresar.addActionListener(e -> ejecutarLogin());
        pnlBotones.add(btnIngresar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        cardLogin.add(pnlBotones, gbc);

        GridBagConstraints gbcOuter = new GridBagConstraints();
        gbcOuter.fill = GridBagConstraints.BOTH;
        gbcOuter.weightx = 1.0;
        gbcOuter.weighty = 1.0;
        pnlCentro.add(cardLogin, gbcOuter);

        add(pnlCentro, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void ejecutarLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        lblMensaje.setText("Validando credenciales...");

        try {
            Usuario usuario = loginController.iniciarSesion(username, password);
            EstilosAccesibilidad.removerListener(temaListener);
            FrmMenuPrincipal menu = new FrmMenuPrincipal(usuario);
            menu.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (SQLException ex) {
            lblMensaje.setText("Error de conexión con MySQL.");
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos petroperu_db.\nDetalle: " + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicarEstilosVentana() {
        btnAccesibilidad.setText(EstilosAccesibilidad.isModoAccesible()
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
