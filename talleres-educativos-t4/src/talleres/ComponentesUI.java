package talleres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Construcción visual y conversión de entradas; las reglas de negocio están en el servicio. */
final class ComponentesUI {
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private ComponentesUI() { }

    static JTextField campo(String nombre, String inicial) {
        JTextField campo = new JTextField(inicial, 14);
        campo.setName(nombre);
        campo.setUI(new BasicTextFieldUI());
        campo.setFont(EstiloUI.fuente(Font.PLAIN, 13));
        campo.setForeground(EstiloUI.TEXTO);
        campo.setBackground(new Color(250, 252, 254));
        campo.setCaretColor(EstiloUI.AZUL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(207, 218, 230)),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        campo.setPreferredSize(new Dimension(180, 38));
        campo.setMinimumSize(new Dimension(90, 38));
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
        return formularioColumnas(2, pares);
    }

    /** Cada campo conserva su etiqueta encima, como en un formulario de un portal. */
    static JPanel formularioColumnas(int columnas, Object... pares) {
        JPanel panel = new JPanel(new GridLayout(0, columnas, 18, 14));
        panel.setOpaque(false);
        for (int i = 0; i < pares.length; i += 2) {
            Component campo = (Component) pares[i + 1];
            JLabel etiqueta = EstiloUI.etiqueta((String) pares[i], 12, Font.BOLD, EstiloUI.TEXTO);
            etiqueta.setLabelFor(campo);
            if (campo instanceof JComboBox<?> lista) {
                lista.setFont(EstiloUI.fuente(Font.PLAIN, 13));
                lista.setPreferredSize(new Dimension(180, 38));
                lista.setBackground(Color.WHITE);
            }
            JPanel grupo = new JPanel(new BorderLayout(0, 7));
            grupo.setOpaque(false);
            grupo.add(etiqueta, BorderLayout.NORTH);
            grupo.add(campo, BorderLayout.CENTER);
            panel.add(grupo);
        }
        return panel;
    }
    static JPanel acciones() {
        JPanel panel = new JPanel(new GridLayout(0, 4, 8, 8));
        panel.setOpaque(false);
        return panel;
    }
    static JPanel vista(String titulo, String ayuda, JPanel formulario, JPanel acciones, JTable tabla) {
        JPanel contenido = new ContenidoDesplazable();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(EstiloUI.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 26, 26, 26));

        JPanel textos = new JPanel(new BorderLayout(0, 8));
        textos.setOpaque(false);
        textos.add(EstiloUI.etiqueta(titulo, 26, Font.BOLD, EstiloUI.TEXTO), BorderLayout.NORTH);
        textos.add(EstiloUI.etiqueta("<html>" + ayuda + "</html>", 13,
                Font.PLAIN, EstiloUI.SECUNDARIO), BorderLayout.CENTER);
        alturaFija(textos);
        contenido.add(textos);
        contenido.add(Box.createVerticalStrut(22));

        JPanel datos = EstiloUI.tarjeta();
        datos.setLayout(new BorderLayout(0, 18));
        String encabezado = switch (titulo) {
            case "Participantes" -> "Datos del participante";
            case "Talleres" -> "Datos y programación del taller";
            default -> "Datos de la inscripción";
        };
        datos.add(EstiloUI.etiqueta(encabezado, 15, Font.BOLD, EstiloUI.TEXTO), BorderLayout.NORTH);
        datos.add(formulario, BorderLayout.CENTER);
        JPanel controles = new JPanel(new BorderLayout(0, 10));
        controles.setOpaque(false);
        controles.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, EstiloUI.BORDE),
                BorderFactory.createEmptyBorder(16, 0, 0, 0)));
        controles.add(EstiloUI.etiqueta("ACCIONES DISPONIBLES", 10, Font.BOLD,
                EstiloUI.SECUNDARIO), BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        datos.add(controles, BorderLayout.SOUTH);
        alturaFija(datos);
        contenido.add(datos);
        contenido.add(Box.createVerticalStrut(20));

        JPanel registros = EstiloUI.tarjeta();
        registros.setLayout(new BorderLayout(0, 14));
        registros.setAlignmentX(Component.LEFT_ALIGNMENT);
        registros.setPreferredSize(new Dimension(600, 252));
        registros.setMinimumSize(new Dimension(0, 230));
        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);
        cabecera.add(EstiloUI.etiqueta("Registros", 15, Font.BOLD, EstiloUI.TEXTO), BorderLayout.WEST);
        JLabel cantidad = EstiloUI.etiqueta("", 12, Font.PLAIN, EstiloUI.SECUNDARIO);
        Runnable contar = () -> cantidad.setText(tabla.getRowCount()
                + (tabla.getRowCount() == 1 ? " registro" : " registros"));
        tabla.getModel().addTableModelListener(evento -> contar.run());
        contar.run();
        cabecera.add(cantidad, BorderLayout.EAST);
        registros.add(cabecera, BorderLayout.NORTH);
        prepararTabla(tabla);
        JScrollPane listado = new JScrollPane(tabla);
        listado.setBorder(BorderFactory.createLineBorder(EstiloUI.BORDE));
        listado.getViewport().setBackground(Color.WHITE);
        registros.add(listado, BorderLayout.CENTER);
        registros.add(EstiloUI.etiqueta("Selecciona una fila para cargar sus datos.",
                11, Font.PLAIN, EstiloUI.SECUNDARIO), BorderLayout.SOUTH);
        contenido.add(registros);

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(22);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(desplazamiento, BorderLayout.CENTER);
        return panel;
    }

    private static void alturaFija(JPanel panel) {
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
    }

    private static void prepararTabla(JTable tabla) {
        tabla.setFont(EstiloUI.fuente(Font.PLAIN, 12));
        tabla.setRowHeight(34);
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(238, 242, 247));
        tabla.setSelectionBackground(new Color(224, 235, 248));
        tabla.setSelectionForeground(EstiloUI.TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(EstiloUI.fuente(Font.BOLD, 12));
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable origen, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                JLabel celda = (JLabel) super.getTableCellRendererComponent(origen, valor,
                        false, false, fila, columna);
                celda.setFont(EstiloUI.fuente(Font.BOLD, 12));
                celda.setBackground(EstiloUI.FONDO);
                celda.setForeground(EstiloUI.SECUNDARIO);
                celda.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return celda;
            }
        });
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable origen, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                JLabel celda = (JLabel) super.getTableCellRendererComponent(origen, valor,
                        seleccionada, foco, fila, columna);
                celda.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                celda.setHorizontalAlignment(SwingConstants.LEFT);
                if (!seleccionada) {
                    celda.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                    celda.setForeground(EstiloUI.TEXTO);
                }
                celda.setToolTipText(valor == null ? null : valor.toString());
                return celda;
            }
        });
    }

    /** Ajusta el ancho al panel derecho; permite bajar hasta el último control. */
    private static final class ContenidoDesplazable extends JPanel implements Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle area, int eje, int direccion) { return 22; }
        public int getScrollableBlockIncrement(Rectangle area, int eje, int direccion) { return area.height - 22; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
