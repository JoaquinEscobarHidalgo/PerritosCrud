package cl.mjl.perritos.ui;

import cl.mjl.perritos.model.Perrito;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PerritoTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {"ID", "Nombre", "Raza", "Género", "Edad", "Tamaño", "Estado"};
    public static final int COL_ESTADO = 6;

    private List<Perrito> perritos = new ArrayList<>();

    public void setPerritos(List<Perrito> perritos) {
        this.perritos = new ArrayList<>(perritos);
        fireTableDataChanged();
    }

    public Perrito getPerrito(int fila) {
        return perritos.get(fila);
    }

    @Override
    public int getRowCount() {
        return perritos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return switch (columna) {
            case 0, 4 -> Integer.class;
            case COL_ESTADO -> Boolean.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Perrito p = perritos.get(fila);
        return switch (columna) {
            case 0 -> p.getId();
            case 1 -> p.getNombre();
            case 2 -> p.getRaza();
            case 3 -> p.getGenero().getEtiqueta();
            case 4 -> p.getEdad();
            case 5 -> p.getTamano().getEtiqueta();
            case COL_ESTADO -> p.isAdoptado();
            default -> null;
        };
    }
}
