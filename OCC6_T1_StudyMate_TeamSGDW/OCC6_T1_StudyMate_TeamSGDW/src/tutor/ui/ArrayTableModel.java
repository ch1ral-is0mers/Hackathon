package tutor.ui;

import javax.swing.table.AbstractTableModel;

/**
 * Table model backed by a plain String[][] so the GUI never needs a collection
 * either. Each row is built from the backend arrays when a screen refreshes.
 */
public class ArrayTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private String[][] rows;

    public ArrayTableModel(String[] columns) {
        this.columns = new String[columns.length];
        for (int i = 0; i < columns.length; i++) {
            this.columns[i] = columns[i];
        }
        this.rows = new String[0][0];
    }

    public void setRows(String[][] rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    public String[] rowAt(int index) {
        return rows[index];
    }

    @Override
    public int getRowCount() {
        return rows.length;
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return rows[rowIndex][columnIndex];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}
