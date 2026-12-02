package interfaz;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import negocio.Sistema;

public class SwingUtil {

    public static final Font FUENTE_TITULO = new Font("Arial", Font.BOLD, 18);
    public static final Font FUENTE_NORMAL = new Font("Arial", Font.PLAIN, 13);

    public static JPanel panelConBorde(String titulo) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        return panel;
    }

    public static void agregar(JPanel panel, Component componente, int x, int y, int ancho) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = ancho;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        panel.add(componente, c);
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_NORMAL);
        return l;
    }

    public static JLabel mensaje() {
        JLabel l = new JLabel(" ");
        l.setFont(FUENTE_NORMAL);
        return l;
    }

    public static void exito(JLabel label, String texto) {
        label.setForeground(new Color(0, 100, 0));
        label.setText(texto);
    }

    public static void error(JLabel label, String texto) {
        label.setForeground(Color.RED);
        label.setText(texto);
    }

    public static JScrollPane scrollTabla(JTable tabla) {
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        return new JScrollPane(tabla);
    }

    public static DefaultTableModel modelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void ajustarColumnas(JTable tabla, int[] anchos) {
        TableColumnModel cm = tabla.getColumnModel();
        for (int i = 0; i < anchos.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public static String texto(JTextField campo) {
        return campo.getText().trim();
    }

    public static String texto(JTextArea campo) {
        return campo.getText().trim();
    }

    public static int entero(JTextField campo, String nombreCampo) throws Exception {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new Exception("El campo '" + nombreCampo + "' debe ser numérico.");
        }
    }

    public static void guardar(Sistema sistema, JLabel label) {
        
    }

    public static String valorCombo(JComboBox<?> combo) {
        Object valor = combo.getSelectedItem();
        return valor == null ? "" : valor.toString();
    }
}
