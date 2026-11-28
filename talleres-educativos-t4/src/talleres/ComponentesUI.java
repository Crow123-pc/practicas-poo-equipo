package talleres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Construcción visual y conversión de entradas; las reglas de negocio están en el servicio. */
final class ComponentesUI {
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private ComponentesUI() { }

    static JTextField campo(String nombre, String inicial) {
        JTextField campo = new JTextField(inicial, 14);
        campo.setName(nombre);
        return campo;
    }
    static String texto(JTextField campo) { return campo.getText().strip(); }
    static int entero(JTextField campo, String nombre) {
        try { return Integer.parseInt(texto(campo)); }
        catch (NumberFormatException error) { throw new IllegalArgumentException(nombre + ": ingrese un número entero"); }
    }
    static LocalDateTime fechaHora(JTextField campo) {
        try { return LocalDateTime.parse(texto(campo), FECHA_HORA); }
        catch (DateTimeParseException error) { throw new IllegalArgumentException("Fecha/hora inválida: use AAAA-MM-DD HH:mm"); }
    }
    static String mostrar(LocalDateTime fecha) { return fecha.format(FECHA_HORA); }

    static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }
    static void limpiar(DefaultTableModel modelo) { modelo.setRowCount(0); }

    static JPanel formulario(Object... pares) {
        JPanel panel = new JPanel(new GridLayout(0, 4, 9, 8));
        panel.setOpaque(false);
        for (int i = 0; i < pares.length; i += 2) {
            panel.add(new JLabel((String) pares[i]));
            panel.add((Component) pares[i + 1]);
        }
        if ((pares.length / 2) % 2 != 0) { panel.add(new JLabel()); panel.add(new JLabel()); }
        return panel;
    }
    static JPanel acciones() {
        JPanel panel = new JPanel(new GridLayout(0, 4, 8, 8));
        panel.setOpaque(false);
        return panel;
    }
    static JPanel vista(String titulo, String ayuda, JPanel formulario, JPanel acciones, JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(new Color(247, 249, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.setOpaque(false);
        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(encabezado.getFont().deriveFont(Font.BOLD, 17f));
        JPanel textos = new JPanel(new GridLayout(0, 1));
        textos.setOpaque(false);
        textos.add(encabezado); textos.add(new JLabel(ayuda));
        superior.add(textos, BorderLayout.NORTH);
        JPanel controles = new JPanel(new BorderLayout(0, 10));
        controles.setOpaque(false);
        controles.add(formulario, BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        superior.add(controles, BorderLayout.CENTER);
        tabla.setRowHeight(25);
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }
}
