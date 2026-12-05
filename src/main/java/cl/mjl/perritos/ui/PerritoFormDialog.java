package cl.mjl.perritos.ui;

import cl.mjl.perritos.dao.DataAccessException;
import cl.mjl.perritos.dao.PerritoDao;
import cl.mjl.perritos.model.Genero;
import cl.mjl.perritos.model.Perrito;
import cl.mjl.perritos.model.Tamano;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;

/** Formulario para crear (MJL-3) o editar (MJL-4) un perrito. */
public class PerritoFormDialog extends JDialog {

    private static final int MAX_TEXTO = 60;

    private final PerritoDao dao;
    private final boolean edicion;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtRaza = new JTextField();
    private final JComboBox<Genero> cmbGenero = new JComboBox<>(Genero.values());
    private final JSpinner spnEdad = new JSpinner(new SpinnerNumberModel(1, 0, 30, 1));
    private final JComboBox<Tamano> cmbTamano = new JComboBox<>(Tamano.values());
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"En adopción", "Adoptado"});

    private boolean guardado;

    private PerritoFormDialog(JFrame owner, PerritoDao dao, Perrito perrito) {
        super(owner, perrito == null ? "Agregar perrito" : "Editar perrito", true);
        this.dao = dao;
        this.edicion = perrito != null;

        JPanel raiz = new JPanel(new BorderLayout(0, 18));
        raiz.setBackground(Theme.BLANCO);
        raiz.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JLabel titulo = new JLabel(edicion ? "Editar perrito" : "Nuevo perrito");
        titulo.setFont(Theme.TITULO);
        titulo.setForeground(Theme.VERDE_AGUA_OSCURO);
        raiz.add(titulo, BorderLayout.NORTH);
        raiz.add(crearFormulario(), BorderLayout.CENTER);
        raiz.add(crearBotones(), BorderLayout.SOUTH);

        if (edicion) {
            cargar(perrito);
        }

        setContentPane(raiz);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Abre el formulario. perrito == null para crear. Devuelve true si se guardó. */
    public static boolean mostrar(JFrame owner, PerritoDao dao, Perrito perrito) {
        PerritoFormDialog dialog = new PerritoFormDialog(owner, dao, perrito);
        dialog.setVisible(true);
        return dialog.guardado;
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BLANCO);

        for (JComponent c : new JComponent[]{txtId, txtNombre, txtRaza}) {
            Theme.estilizarCampo(c);
        }
        for (JComponent c : new JComponent[]{cmbGenero, cmbTamano, cmbEstado, spnEdad}) {
            c.setFont(Theme.NORMAL);
            c.setBackground(Theme.BLANCO);
        }
        if (spnEdad.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.getTextField().setHorizontalAlignment(JTextField.LEFT);
        }
        if (edicion) {
            txtId.setEditable(false);
            txtId.setBackground(Theme.VERDE_AGUA_CLARO);
            txtId.setToolTipText("El ID no se puede modificar");
        }

        int fila = 0;
        agregarFila(form, fila++, "ID", txtId);
        agregarFila(form, fila++, "Nombre", txtNombre);
        agregarFila(form, fila++, "Raza", txtRaza);
        agregarFila(form, fila++, "Género", cmbGenero);
        agregarFila(form, fila++, "Edad (años)", spnEdad);
        agregarFila(form, fila++, "Tamaño", cmbTamano);
        agregarFila(form, fila, "Estado", cmbEstado);
        return form;
    }

    private void agregarFila(JPanel form, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = fila;
        gbc.insets = new Insets(6, 0, 6, 14);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(Theme.NORMAL);
        lbl.setForeground(Theme.TEXTO_SUAVE);
        gbc.gridx = 0;
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        campo.setPreferredSize(new Dimension(260, 36));
        form.add(campo, gbc);
    }

    private JPanel crearBotones() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setBackground(Theme.BLANCO);

        RoundedButton cancelar = RoundedButton.secundario("Cancelar");
        cancelar.addActionListener(e -> dispose());

        RoundedButton guardar = RoundedButton.principal("Guardar");
        guardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(guardar);

        botones.add(cancelar);
        botones.add(guardar);
        return botones;
    }

    private void cargar(Perrito p) {
        txtId.setText(String.valueOf(p.getId()));
        txtNombre.setText(p.getNombre());
        txtRaza.setText(p.getRaza());
        cmbGenero.setSelectedItem(p.getGenero());
        spnEdad.setValue(p.getEdad());
        cmbTamano.setSelectedItem(p.getTamano());
        cmbEstado.setSelectedIndex(p.isAdoptado() ? 1 : 0);
    }

    private void guardar() {
        String error = validar();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Revisa los datos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Perrito p = new Perrito(
                Integer.parseInt(txtId.getText().trim()),
                txtNombre.getText().trim(),
                txtRaza.getText().trim(),
                (Genero) cmbGenero.getSelectedItem(),
                (Integer) spnEdad.getValue(),
                (Tamano) cmbTamano.getSelectedItem(),
                cmbEstado.getSelectedIndex() == 1);

        try {
            if (edicion) {
                if (!dao.actualizar(p)) {
                    JOptionPane.showMessageDialog(this, "El perrito ya no existe (puede que lo hayan eliminado).",
                            "No encontrado", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } else {
                if (dao.existe(p.getId())) {
                    JOptionPane.showMessageDialog(this, "Ya existe un perrito con el ID " + p.getId() + ".",
                            "ID repetido", JOptionPane.WARNING_MESSAGE);
                    txtId.requestFocus();
                    return;
                }
                dao.insertar(p);
            }
            guardado = true;
            dispose();
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String validar() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            return "Ingresa el ID del perrito.";
        }
        try {
            if (Integer.parseInt(id) <= 0) {
                return "El ID debe ser un número mayor que 0.";
            }
        } catch (NumberFormatException e) {
            return "El ID debe ser un número entero.";
        }
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            return "Ingresa el nombre del perrito.";
        }
        if (nombre.length() > MAX_TEXTO) {
            return "El nombre no puede tener más de " + MAX_TEXTO + " caracteres.";
        }
        String raza = txtRaza.getText().trim();
        if (raza.isEmpty()) {
            return "Ingresa la raza del perrito.";
        }
        if (raza.length() > MAX_TEXTO) {
            return "La raza no puede tener más de " + MAX_TEXTO + " caracteres.";
        }
        return null;
    }
}
