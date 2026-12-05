package cl.mjl.perritos.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/** Paleta y tipografía de la app: fondo blanco, verde agua y estilo minimalista (MJL-1). */
public final class Theme {

    public static final Color BLANCO = Color.WHITE;
    public static final Color VERDE_AGUA = new Color(0x2B, 0xB5, 0xA8);
    public static final Color VERDE_AGUA_OSCURO = new Color(0x1F, 0x94, 0x8A);
    public static final Color VERDE_AGUA_CLARO = new Color(0xEE, 0xF9, 0xF7);
    public static final Color VERDE_AGUA_SELECCION = new Color(0xB4, 0xE5, 0xDE);
    public static final Color BORDE = new Color(0xDD, 0xE7, 0xE6);
    public static final Color TEXTO = new Color(0x2F, 0x3B, 0x3A);
    public static final Color TEXTO_SUAVE = new Color(0x7A, 0x8A, 0x88);
    public static final Color CORAL = new Color(0xE0, 0x6C, 0x6C);

    private static final String FAMILIA = "Segoe UI";

    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);

    private Theme() {
    }

    /** Aplica colores y fuentes por defecto a los componentes Swing. */
    public static void aplicarGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si falla, se queda con el look and feel por defecto
        }
        UIManager.put("Panel.background", BLANCO);
        UIManager.put("OptionPane.background", BLANCO);
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NORMAL);
        UIManager.put("Label.font", NORMAL);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("TextField.font", NORMAL);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("Spinner.font", NORMAL);
        UIManager.put("Table.font", NORMAL);
        UIManager.put("ScrollPane.background", BLANCO);
        UIManager.put("Viewport.background", BLANCO);
    }

    public static Border campoBorde() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setFont(NORMAL);
        campo.setForeground(TEXTO);
        campo.setBackground(BLANCO);
        campo.setBorder(campoBorde());
    }
}
