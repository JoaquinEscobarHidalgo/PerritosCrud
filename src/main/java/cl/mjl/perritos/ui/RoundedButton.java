package cl.mjl.perritos.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Botón plano con esquinas redondeadas. Variante rellena (principal) o con contorno (secundaria). */
public class RoundedButton extends JButton {

    public enum Estilo { RELLENO, CONTORNO }

    private final Color color;
    private final Color colorHover;
    private final Estilo estilo;
    private boolean hover;

    public RoundedButton(String texto, Estilo estilo, Color color, Color colorHover) {
        super(texto);
        this.estilo = estilo;
        this.color = color;
        this.colorHover = colorHover;
        setFont(Theme.NEGRITA);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public static RoundedButton principal(String texto) {
        return new RoundedButton(texto, Estilo.RELLENO, Theme.VERDE_AGUA, Theme.VERDE_AGUA_OSCURO);
    }

    public static RoundedButton secundario(String texto) {
        return new RoundedButton(texto, Estilo.CONTORNO, Theme.VERDE_AGUA_OSCURO, Theme.VERDE_AGUA_CLARO);
    }

    public static RoundedButton peligro(String texto) {
        return new RoundedButton(texto, Estilo.CONTORNO, Theme.CORAL, new Color(0xFD, 0xF0, 0xF0));
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arc = 14;
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        boolean activo = isEnabled();

        if (estilo == Estilo.RELLENO) {
            g2.setColor(!activo ? Theme.BORDE : (hover ? colorHover : color));
            g2.fillRoundRect(0, 0, w, h, arc, arc);
        } else {
            g2.setColor(activo && hover ? colorHover : Theme.BLANCO);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
            g2.setColor(activo ? color : Theme.BORDE);
            g2.drawRoundRect(0, 0, w, h, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Color getForeground() {
        // El texto cambia de color según el estilo y si el botón está activo
        if (estilo == null) {
            return super.getForeground();
        }
        if (!isEnabled()) {
            return Theme.TEXTO_SUAVE;
        }
        return estilo == Estilo.RELLENO ? Theme.BLANCO : color;
    }
}
