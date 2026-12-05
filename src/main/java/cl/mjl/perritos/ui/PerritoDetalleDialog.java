package cl.mjl.perritos.ui;

import cl.mjl.perritos.model.Perrito;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;

/** Vista de solo lectura con la información de un perrito (MJL-2). */
public class PerritoDetalleDialog extends JDialog {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private PerritoDetalleDialog(JFrame owner, Perrito p) {
        super(owner, "Detalle del perrito", true);

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Theme.BLANCO);
        raiz.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel cabecera = new JPanel(new BorderLayout(0, 4));
        cabecera.setBackground(Theme.BLANCO);
        JLabel nombre = new JLabel(p.getNombre());
        nombre.setFont(Theme.TITULO);
        nombre.setForeground(Theme.VERDE_AGUA_OSCURO);
        JLabel estado = new JLabel(p.getEstadoTexto());
        estado.setFont(Theme.NEGRITA);
        estado.setForeground(p.isAdoptado() ? Theme.TEXTO_SUAVE : Theme.VERDE_AGUA);
        cabecera.add(nombre, BorderLayout.NORTH);
        cabecera.add(estado, BorderLayout.SOUTH);
        raiz.add(cabecera, BorderLayout.NORTH);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBackground(Theme.BLANCO);
        datos.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BORDE));
        int fila = 0;
        agregar(datos, fila++, "ID", String.valueOf(p.getId()));
        agregar(datos, fila++, "Raza", p.getRaza());
        agregar(datos, fila++, "Género", p.getGenero().getEtiqueta());
        agregar(datos, fila++, "Edad", p.getEdad() + (p.getEdad() == 1 ? " año" : " años"));
        agregar(datos, fila++, "Tamaño", p.getTamano().getEtiqueta());
        agregar(datos, fila, "Ingreso", p.getFechaIngreso() == null ? "-" : p.getFechaIngreso().format(FECHA));
        raiz.add(datos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botones.setBackground(Theme.BLANCO);
        RoundedButton cerrar = RoundedButton.principal("Cerrar");
        cerrar.addActionListener(e -> dispose());
        botones.add(cerrar);
        raiz.add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(cerrar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setContentPane(raiz);
        pack();
        setSize(Math.max(getWidth(), 360), getHeight());
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public static void mostrar(JFrame owner, Perrito perrito) {
        new PerritoDetalleDialog(owner, perrito).setVisible(true);
    }

    private void agregar(JPanel panel, int fila, String etiqueta, String valor) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = fila;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(fila == 0 ? 12 : 5, 0, 5, 40);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(Theme.NORMAL);
        lbl.setForeground(Theme.TEXTO_SUAVE);
        gbc.gridx = 0;
        panel.add(lbl, gbc);

        JLabel val = new JLabel(valor);
        val.setFont(Theme.NEGRITA);
        val.setForeground(Theme.TEXTO);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(fila == 0 ? 12 : 5, 0, 5, 0);
        panel.add(val, gbc);
    }
}
