package cl.mjl.perritos.ui;

import cl.mjl.perritos.dao.DataAccessException;
import cl.mjl.perritos.dao.PerritoDao;
import cl.mjl.perritos.dao.PerritoDao.Filtro;
import cl.mjl.perritos.model.Perrito;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Ventana principal: lista de perritos (MJL-2) y botones para crear, ver, editar y borrar (MJL-1). */
public class MainFrame extends JFrame {

    private final PerritoDao dao;

    private final PerritoTableModel modelo = new PerritoTableModel();
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = new PlaceholderTextField("Buscar por nombre o raza...");
    private final JComboBox<String> cmbFiltro = new JComboBox<>(new String[]{"Todos", "En adopción", "Adoptados"});
    private final JLabel lblResumen = new JLabel();

    private final RoundedButton btnAgregar = RoundedButton.principal("+ Agregar");
    private final RoundedButton btnVer = RoundedButton.secundario("Ver");
    private final RoundedButton btnEditar = RoundedButton.secundario("Editar");
    private final RoundedButton btnEliminar = RoundedButton.peligro("Eliminar");

    public MainFrame(PerritoDao dao, String urlConexion) {
        super("Perritos en adopción");
        this.dao = dao;

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Theme.BLANCO);
        raiz.setBorder(BorderFactory.createEmptyBorder(22, 28, 14, 28));
        raiz.add(crearCabecera(), BorderLayout.NORTH);
        raiz.add(crearCentro(), BorderLayout.CENTER);
        raiz.add(crearPie(urlConexion), BorderLayout.SOUTH);
        setContentPane(raiz);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 560));
        setSize(980, 640);
        setLocationRelativeTo(null);

        recargar();
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Theme.BLANCO);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.VERDE_AGUA),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)));

        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setBackground(Theme.BLANCO);
        JLabel titulo = new JLabel("Perritos en adopción");
        titulo.setFont(Theme.TITULO);
        titulo.setForeground(Theme.VERDE_AGUA_OSCURO);
        JLabel subtitulo = new JLabel("Panel de administración");
        subtitulo.setFont(Theme.SUBTITULO);
        subtitulo.setForeground(Theme.TEXTO_SUAVE);
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(subtitulo, BorderLayout.SOUTH);

        lblResumen.setFont(Theme.SUBTITULO);
        lblResumen.setForeground(Theme.TEXTO_SUAVE);
        lblResumen.setVerticalAlignment(SwingConstants.BOTTOM);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(lblResumen, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setBackground(Theme.BLANCO);

        // Barra de búsqueda y filtro
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setBackground(Theme.BLANCO);
        Theme.estilizarCampo(txtBuscar);
        txtBuscar.setPreferredSize(new Dimension(320, 38));
        cmbFiltro.setFont(Theme.NORMAL);
        cmbFiltro.setBackground(Theme.BLANCO);
        cmbFiltro.setPreferredSize(new Dimension(160, 38));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setBackground(Theme.BLANCO);
        izquierda.add(txtBuscar);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setBackground(Theme.BLANCO);
        JLabel lblMostrar = new JLabel("Mostrar:");
        lblMostrar.setForeground(Theme.TEXTO_SUAVE);
        derecha.add(lblMostrar);
        derecha.add(cmbFiltro);

        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);

        // Búsqueda con pequeña espera para no consultar en cada tecla
        Timer espera = new Timer(250, e -> recargar());
        espera.setRepeats(false);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { espera.restart(); }
            public void removeUpdate(DocumentEvent e) { espera.restart(); }
            public void changedUpdate(DocumentEvent e) { espera.restart(); }
        });
        cmbFiltro.addActionListener(e -> recargar());

        configurarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDE));
        scroll.getViewport().setBackground(Theme.BLANCO);

        centro.add(barra, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        return centro;
    }

    private void configurarTabla() {
        tabla.setRowHeight(36);
        tabla.setFont(Theme.NORMAL);
        tabla.setForeground(Theme.TEXTO);
        tabla.setBackground(Theme.BLANCO);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Theme.BORDE);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(Theme.VERDE_AGUA_SELECCION);
        tabla.setSelectionForeground(Theme.TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(false);
        tabla.setRowSorter(new TableRowSorter<>(modelo));

        // Encabezado verde agua
        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                lbl.setOpaque(true);
                lbl.setBackground(Theme.VERDE_AGUA);
                lbl.setForeground(Theme.BLANCO);
                lbl.setFont(Theme.NEGRITA);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });

        // Celdas normales con padding y filas alternadas
        DefaultTableCellRenderer celda = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    lbl.setBackground(r % 2 == 0 ? Theme.BLANCO : Theme.VERDE_AGUA_CLARO);
                    lbl.setForeground(Theme.TEXTO);
                }
                return lbl;
            }
        };
        tabla.setDefaultRenderer(String.class, celda);
        tabla.setDefaultRenderer(Integer.class, celda);

        // Columna Estado: texto con color según adopción
        tabla.setDefaultRenderer(Boolean.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                boolean adoptado = Boolean.TRUE.equals(v);
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t,
                        adoptado ? "Adoptado" : "En adopción", sel, false, r, c);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                lbl.setFont(Theme.NEGRITA);
                lbl.setForeground(adoptado ? Theme.TEXTO_SUAVE : Theme.VERDE_AGUA_OSCURO);
                if (!sel) {
                    lbl.setBackground(r % 2 == 0 ? Theme.BLANCO : Theme.VERDE_AGUA_CLARO);
                }
                return lbl;
            }
        });

        int[] anchos = {60, 170, 170, 90, 70, 100, 130};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotones();
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    ver();
                }
            }
        });
    }

    private JPanel crearPie(String urlConexion) {
        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setBackground(Theme.BLANCO);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setBackground(Theme.BLANCO);
        acciones.add(btnVer);
        acciones.add(btnEditar);
        acciones.add(btnEliminar);
        acciones.add(btnAgregar);

        btnAgregar.addActionListener(e -> agregar());
        btnVer.addActionListener(e -> ver());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        actualizarBotones();

        JLabel conexion = new JLabel("Conectado a " + urlConexion);
        conexion.setFont(Theme.PEQUENA);
        conexion.setForeground(Theme.TEXTO_SUAVE);

        pie.add(acciones, BorderLayout.NORTH);
        pie.add(conexion, BorderLayout.SOUTH);
        return pie;
    }

    // ---------- Acciones CRUD ----------

    /** Read (MJL-2) */
    private void recargar() {
        Integer idSeleccionado = seleccionado() == null ? null : seleccionado().getId();
        Filtro filtro = switch (cmbFiltro.getSelectedIndex()) {
            case 1 -> Filtro.EN_ADOPCION;
            case 2 -> Filtro.ADOPTADOS;
            default -> Filtro.TODOS;
        };
        try {
            List<Perrito> perritos = dao.listar(filtro, txtBuscar.getText());
            modelo.setPerritos(perritos);
            actualizarResumen();
            if (idSeleccionado != null) {
                seleccionarPorId(idSeleccionado);
            }
        } catch (DataAccessException ex) {
            mostrarError(ex);
        }
        actualizarBotones();
    }

    /** Create (MJL-3) */
    private void agregar() {
        if (PerritoFormDialog.mostrar(this, dao, null)) {
            recargar();
        }
    }

    private void ver() {
        Perrito p = seleccionado();
        if (p != null) {
            PerritoDetalleDialog.mostrar(this, p);
        }
    }

    /** Update (MJL-4) */
    private void editar() {
        Perrito p = seleccionado();
        if (p != null && PerritoFormDialog.mostrar(this, dao, p)) {
            recargar();
        }
    }

    /** Delete (MJL-5): solo se eliminan perritos que ya fueron adoptados. */
    private void eliminar() {
        Perrito p = seleccionado();
        if (p == null) {
            return;
        }
        if (!p.isAdoptado()) {
            JOptionPane.showMessageDialog(this,
                    p.getNombre() + " todavía está en adopción.\n"
                            + "Solo se pueden eliminar perritos que ya fueron adoptados.\n"
                            + "Si fue adoptado, primero edítalo y cambia su estado a \"Adoptado\".",
                    "No se puede eliminar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a " + p.getNombre() + " (ID " + p.getId() + ")?\nEsta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.eliminar(p.getId());
            recargar();
        } catch (DataAccessException ex) {
            mostrarError(ex);
        }
    }

    // ---------- Utilidades ----------

    private Perrito seleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        return modelo.getPerrito(tabla.convertRowIndexToModel(filaVista));
    }

    private void seleccionarPorId(int id) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (modelo.getPerrito(i).getId() == id) {
                int filaVista = tabla.convertRowIndexToView(i);
                if (filaVista >= 0) {
                    tabla.setRowSelectionInterval(filaVista, filaVista);
                }
                return;
            }
        }
    }

    private void actualizarBotones() {
        boolean haySeleccion = tabla.getSelectedRow() >= 0;
        btnVer.setEnabled(haySeleccion);
        btnEditar.setEnabled(haySeleccion);
        btnEliminar.setEnabled(haySeleccion);
    }

    private void actualizarResumen() {
        try {
            int total = dao.listar(Filtro.TODOS, null).size();
            int enAdopcion = dao.listar(Filtro.EN_ADOPCION, null).size();
            lblResumen.setText("Total: " + total + "   ·   En adopción: " + enAdopcion
                    + "   ·   Adoptados: " + (total - enAdopcion));
        } catch (DataAccessException ex) {
            lblResumen.setText("");
        }
    }

    private void mostrarError(DataAccessException ex) {
        String detalle = ex.getCause() != null ? "\n\nDetalle: " + ex.getCause().getMessage() : "";
        JOptionPane.showMessageDialog(this, ex.getMessage() + detalle, "Error de base de datos",
                JOptionPane.ERROR_MESSAGE);
    }

    /** Campo de texto con texto de ayuda cuando está vacío. */
    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.TEXTO_SUAVE);
                g2.setFont(getFont());
                int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(placeholder, getInsets().left, y);
                g2.dispose();
            }
        }
    }
}
