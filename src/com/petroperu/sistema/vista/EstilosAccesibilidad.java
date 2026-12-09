package com.petroperu.sistema.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;

/**
 * Gestor de estilos y accesibilidad RSU (Responsabilidad Social Universitaria).
 * Permite alternar en tiempo real entre Modo Estándar corporativo y Modo Accesible RSU
 * (Alto Contraste + Fuente ampliada para personas con discapacidad visual).
 */
public final class EstilosAccesibilidad {

    public static final String PROP_ROL_UI = "petroperu.rolUi";
    public static final String ROL_HEADER = "HEADER";
    public static final String ROL_CARD = "CARD";
    public static final String ROL_TITULO = "TITULO";
    public static final String ROL_SUBTITULO = "SUBTITULO";
    public static final String ROL_PRIMARIO = "PRIMARIO";
    public static final String ROL_SECUNDARIO = "SECUNDARIO";
    public static final String ROL_EXITO = "EXITO";
    public static final String ROL_ALERTA_BANNER = "ALERTA_BANNER";
    public static final String ROL_ACCESIBILIDAD_BTN = "ACCESIBILIDAD_BTN";

    // Paleta Modo Estándar (Corporativo PETROPERÚ S.A.)
    public static final Color STD_BG_APP = new Color(244, 246, 249);
    public static final Color STD_BG_CARD = Color.WHITE;
    public static final Color STD_BG_HEADER = new Color(15, 39, 68);
    public static final Color STD_ROJO_PETROPERU = new Color(196, 22, 28);
    public static final Color STD_AZUL_SECUNDARIO = new Color(36, 78, 128);
    public static final Color STD_VERDE_EXITO = new Color(24, 121, 78);
    public static final Color STD_TEXTO_PRINCIPAL = new Color(30, 36, 44);
    public static final Color STD_TEXTO_SECUNDARIO = new Color(92, 102, 114);
    public static final Color STD_BORDE = new Color(208, 215, 224);
    public static final Color STD_TABLA_PAR = new Color(248, 250, 252);
    public static final Color STD_ALERTA_BG = new Color(254, 226, 226);
    public static final Color STD_ALERTA_FG = new Color(153, 27, 27);
    public static final Color STD_NARANJA_BG = new Color(255, 237, 213);
    public static final Color STD_NARANJA_FG = new Color(154, 52, 18);

    // Paleta Modo Accesible RSU (Alto Contraste WCAG AAA)
    public static final Color RSU_BG_APP = new Color(12, 12, 12);
    public static final Color RSU_BG_CARD = new Color(24, 24, 24);
    public static final Color RSU_BG_HEADER = Color.BLACK;
    public static final Color RSU_AMARILLO_ALTO = new Color(255, 221, 0);
    public static final Color RSU_CIAN_ALTO = new Color(0, 230, 255);
    public static final Color RSU_VERDE_ALTO = new Color(102, 255, 102);
    public static final Color RSU_TEXTO_BLANCO = Color.WHITE;
    public static final Color RSU_BORDE_ALTO = new Color(255, 221, 0);
    public static final Color RSU_ALERTA_BG = new Color(165, 0, 0);
    public static final Color RSU_ALERTA_FG = Color.WHITE;

    private static final String FAMILIA_FUENTE = "Segoe UI";

    private static boolean modoAccesible = false;
    private static final List<Runnable> LISTENERS = new ArrayList<>();

    private EstilosAccesibilidad() {
    }

    public static boolean isModoAccesible() {
        return modoAccesible;
    }

    public static void setModoAccesible(boolean activar) {
        if (modoAccesible != activar) {
            modoAccesible = activar;
            notificarListeners();
        }
    }

    public static boolean alternarModo() {
        modoAccesible = !modoAccesible;
        notificarListeners();
        return modoAccesible;
    }

    public static void registrarListener(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removerListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    private static void notificarListeners() {
        for (Runnable r : new ArrayList<>(LISTENERS)) {
            r.run();
        }
    }

    public static void marcarRol(JComponent comp, String rol) {
        comp.putClientProperty(PROP_ROL_UI, rol);
    }

    public static Font fuenteBase(int estilo, int tamanoEstandar) {
        int incremento = modoAccesible ? 4 : 0;
        return new Font(FAMILIA_FUENTE, estilo, tamanoEstandar + incremento);
    }

    public static Color colorFondoApp() {
        return modoAccesible ? RSU_BG_APP : STD_BG_APP;
    }

    public static Color colorFondoCard() {
        return modoAccesible ? RSU_BG_CARD : STD_BG_CARD;
    }

    public static Color colorTextoPrincipal() {
        return modoAccesible ? RSU_TEXTO_BLANCO : STD_TEXTO_PRINCIPAL;
    }

    public static Color colorTextoSecundario() {
        return modoAccesible ? RSU_AMARILLO_ALTO : STD_TEXTO_SECUNDARIO;
    }

    public static Color colorBorde() {
        return modoAccesible ? RSU_BORDE_ALTO : STD_BORDE;
    }

    /**
     * Aplica recursivamente el tema activo (Estándar o RSU Alto Contraste) a todo el árbol de componentes.
     *
     * @param componente raíz a estilizar
     */
    public static void aplicarTema(Component componente) {
        if (componente == null) {
            return;
        }
        estilizarComponente(componente);
        if (componente instanceof Container container) {
            for (Component hijo : container.getComponents()) {
                aplicarTema(hijo);
            }
        }
        componente.revalidate();
        componente.repaint();
    }

    private static void estilizarComponente(Component comp) {
        String rol = (comp instanceof JComponent jc)
                ? (String) jc.getClientProperty(PROP_ROL_UI)
                : null;

        if (comp instanceof JPanel panel) {
            estilizarPanel(panel, rol);
        } else if (comp instanceof JLabel label) {
            estilizarLabel(label, rol);
        } else if (comp instanceof JButton || comp instanceof JToggleButton) {
            estilizarBoton((javax.swing.AbstractButton) comp, rol);
        } else if (comp instanceof JTextField || comp instanceof JPasswordField) {
            estilizarCampoTexto((JTextField) comp);
        } else if (comp instanceof JTextArea area) {
            area.setFont(fuenteBase(Font.PLAIN, 13));
            area.setBackground(modoAccesible ? Color.BLACK : Color.WHITE);
            area.setForeground(modoAccesible ? RSU_TEXTO_BLANCO : STD_TEXTO_PRINCIPAL);
            area.setCaretColor(modoAccesible ? RSU_AMARILLO_ALTO : STD_TEXTO_PRINCIPAL);
        } else if (comp instanceof JComboBox<?> combo) {
            combo.setFont(fuenteBase(Font.PLAIN, 13));
            combo.setBackground(modoAccesible ? Color.BLACK : Color.WHITE);
            combo.setForeground(modoAccesible ? RSU_TEXTO_BLANCO : STD_TEXTO_PRINCIPAL);
            combo.setBorder(BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1));
        } else if (comp instanceof JTable tabla) {
            estilizarTabla(tabla);
        } else if (comp instanceof JTabbedPane tabs) {
            tabs.setFont(fuenteBase(Font.BOLD, 14));
            tabs.setBackground(modoAccesible ? RSU_BG_CARD : STD_BG_APP);
            tabs.setForeground(modoAccesible ? RSU_AMARILLO_ALTO : STD_TEXTO_PRINCIPAL);
        } else if (comp instanceof JScrollPane scroll) {
            scroll.getViewport().setBackground(colorFondoCard());
            scroll.setBorder(BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1));
        }
    }

    private static void estilizarPanel(JPanel panel, String rol) {
        if (ROL_HEADER.equals(rol)) {
            panel.setBackground(modoAccesible ? RSU_BG_HEADER : STD_BG_HEADER);
            if (modoAccesible) {
                panel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, RSU_AMARILLO_ALTO));
            } else {
                panel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, STD_ROJO_PETROPERU));
            }
        } else if (ROL_CARD.equals(rol)) {
            panel.setBackground(colorFondoCard());
            Border actual = panel.getBorder();
            if (actual instanceof TitledBorder tb) {
                tb.setTitleColor(modoAccesible ? RSU_AMARILLO_ALTO : STD_BG_HEADER);
                tb.setTitleFont(fuenteBase(Font.BOLD, 14));
                tb.setBorder(BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1));
            } else {
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            }
        } else if (ROL_ALERTA_BANNER.equals(rol)) {
            panel.setBackground(modoAccesible ? RSU_ALERTA_BG : STD_ALERTA_BG);
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(modoAccesible ? RSU_AMARILLO_ALTO : STD_ROJO_PETROPERU,
                            modoAccesible ? 2 : 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        } else {
            panel.setBackground(colorFondoApp());
            if (panel.getBorder() instanceof TitledBorder tb) {
                tb.setTitleColor(modoAccesible ? RSU_AMARILLO_ALTO : STD_BG_HEADER);
                tb.setTitleFont(fuenteBase(Font.BOLD, 14));
                tb.setBorder(BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1));
            }
        }
    }

    private static void estilizarLabel(JLabel label, String rol) {
        if (ROL_HEADER.equals(rol)) {
            label.setForeground(modoAccesible ? RSU_AMARILLO_ALTO : Color.WHITE);
            label.setFont(fuenteBase(Font.BOLD, 16));
        } else if (ROL_TITULO.equals(rol)) {
            label.setForeground(modoAccesible ? RSU_AMARILLO_ALTO : STD_BG_HEADER);
            label.setFont(fuenteBase(Font.BOLD, 18));
        } else if (ROL_SUBTITULO.equals(rol)) {
            label.setForeground(colorTextoSecundario());
            label.setFont(fuenteBase(Font.PLAIN, 12));
        } else if (ROL_ALERTA_BANNER.equals(rol)) {
            label.setForeground(modoAccesible ? RSU_ALERTA_FG : STD_ALERTA_FG);
            label.setFont(fuenteBase(Font.BOLD, 13));
        } else {
            label.setForeground(colorTextoPrincipal());
            label.setFont(fuenteBase(Font.BOLD, 13));
        }
    }

    private static void estilizarBoton(javax.swing.AbstractButton btn, String rol) {
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(true);
        btn.setFont(fuenteBase(Font.BOLD, 13));

        Color fondo;
        Color texto;
        Color borde;

        if (ROL_ACCESIBILIDAD_BTN.equals(rol)) {
            fondo = modoAccesible ? RSU_AMARILLO_ALTO : new Color(255, 193, 7);
            texto = Color.BLACK;
            borde = modoAccesible ? Color.WHITE : new Color(204, 150, 0);
        } else if (ROL_PRIMARIO.equals(rol)) {
            fondo = modoAccesible ? RSU_AMARILLO_ALTO : STD_ROJO_PETROPERU;
            texto = modoAccesible ? Color.BLACK : Color.WHITE;
            borde = modoAccesible ? Color.WHITE : new Color(150, 14, 20);
        } else if (ROL_EXITO.equals(rol)) {
            fondo = modoAccesible ? RSU_VERDE_ALTO : STD_VERDE_EXITO;
            texto = modoAccesible ? Color.BLACK : Color.WHITE;
            borde = modoAccesible ? Color.WHITE : new Color(18, 92, 59);
        } else if (ROL_SECUNDARIO.equals(rol)) {
            fondo = modoAccesible ? RSU_CIAN_ALTO : STD_AZUL_SECUNDARIO;
            texto = modoAccesible ? Color.BLACK : Color.WHITE;
            borde = modoAccesible ? Color.WHITE : new Color(25, 58, 96);
        } else {
            fondo = modoAccesible ? new Color(45, 45, 45) : new Color(230, 235, 242);
            texto = modoAccesible ? Color.WHITE : STD_TEXTO_PRINCIPAL;
            borde = colorBorde();
        }

        btn.setBackground(fondo);
        btn.setForeground(texto);
        if (!btn.isEnabled()) {
            btn.setBackground(modoAccesible ? new Color(35, 35, 35) : new Color(220, 224, 230));
            btn.setForeground(modoAccesible ? new Color(150, 150, 150) : new Color(130, 138, 148));
            borde = modoAccesible ? new Color(100, 100, 100) : new Color(195, 200, 208);
        }
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde, modoAccesible ? 2 : 1),
                BorderFactory.createEmptyBorder(modoAccesible ? 9 : 7, 14, modoAccesible ? 9 : 7, 14)));
    }

    private static void estilizarCampoTexto(JTextField campo) {
        campo.setFont(fuenteBase(Font.PLAIN, 13));
        if (!campo.isEnabled() || !campo.isEditable()) {
            campo.setBackground(modoAccesible ? new Color(30, 30, 30) : new Color(236, 239, 244));
            campo.setForeground(modoAccesible ? new Color(180, 180, 180) : new Color(105, 114, 125));
        } else {
            campo.setBackground(modoAccesible ? Color.BLACK : Color.WHITE);
            campo.setForeground(modoAccesible ? RSU_TEXTO_BLANCO : STD_TEXTO_PRINCIPAL);
        }
        campo.setCaretColor(modoAccesible ? RSU_AMARILLO_ALTO : STD_TEXTO_PRINCIPAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde(), modoAccesible ? 2 : 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    private static void estilizarTabla(JTable tabla) {
        tabla.setFont(fuenteBase(Font.PLAIN, 13));
        tabla.setRowHeight(modoAccesible ? 38 : 28);
        tabla.setBackground(colorFondoCard());
        tabla.setForeground(colorTextoPrincipal());
        tabla.setGridColor(colorBorde());
        tabla.setSelectionBackground(modoAccesible ? RSU_AMARILLO_ALTO : new Color(219, 234, 254));
        tabla.setSelectionForeground(modoAccesible ? Color.BLACK : STD_BG_HEADER);

        JTableHeader header = tabla.getTableHeader();
        if (header != null) {
            header.setFont(fuenteBase(Font.BOLD, 13));
            header.setBackground(modoAccesible ? Color.BLACK : STD_BG_HEADER);
            header.setForeground(modoAccesible ? RSU_AMARILLO_ALTO : Color.WHITE);
            header.setOpaque(true);
        }
    }
}
