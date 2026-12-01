package talleres;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicToggleButtonUI;

/** Menú lateral y contenido a la derecha. CardLayout muestra una sección cada vez. */
public final class VistaPrincipal extends JFrame {
    private final CardLayout distribucion = new CardLayout();
    private final JPanel secciones = new JPanel(distribucion);
    private final ButtonGroup menu = new ButtonGroup();

    public VistaPrincipal(ServicioTalleres servicio) {
        super("Gestión de talleres educativos | I. E. Toribio Casanova");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1080, pantalla.width), Math.min(680, pantalla.height)));
        setSize(Math.min(1380, pantalla.width), Math.min(900, pantalla.height));
        setLocationRelativeTo(null);

        JLabel estado = new JLabel("Listo. Los cambios válidos se guardan automáticamente.");
        estado.setFont(EstiloUI.fuente(Font.PLAIN, 12));
        estado.setForeground(EstiloUI.SECUNDARIO);
        estado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, EstiloUI.BORDE),
                BorderFactory.createEmptyBorder(12, 26, 12, 26)));
        AccionesUI acciones = new AccionesUI(this, estado);

        secciones.setName("secciones");
        secciones.add(new PanelParticipantes(servicio, acciones), "participantes");
        secciones.add(new PanelTalleres(servicio, acciones, this), "talleres");
        secciones.add(new PanelInscripciones(servicio, acciones, this), "inscripciones");

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.add(cabecera(), BorderLayout.NORTH);
        contenido.add(secciones, BorderLayout.CENTER);
        contenido.add(estado, BorderLayout.SOUTH);

        add(menuLateral(), BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
    }

    private JPanel cabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(20, 0));
        cabecera.setBackground(Color.WHITE);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, EstiloUI.BORDE),
                BorderFactory.createEmptyBorder(22, 28, 22, 28)));
        cabecera.add(EstiloUI.etiqueta("Gestión de talleres educativos", 22,
                Font.BOLD, EstiloUI.TEXTO), BorderLayout.CENTER);
        JLabel sesion = EstiloUI.etiqueta("●  Sesión activa", 12, Font.PLAIN, new Color(34, 117, 87));
        cabecera.add(sesion, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel menuLateral() {
        JPanel lateral = new JPanel(new BorderLayout(0, 32));
        lateral.setBackground(EstiloUI.AZUL);
        lateral.setPreferredSize(new Dimension(244, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(28, 18, 22, 18));

        JPanel identidad = new JPanel(new BorderLayout(12, 0));
        identidad.setOpaque(false);
        identidad.add(EstiloUI.logo(48), BorderLayout.WEST);
        identidad.add(EstiloUI.etiqueta("<html>Toribio<br>Casanova López</html>",
                15, Font.BOLD, Color.WHITE), BorderLayout.CENTER);

        JPanel superior = new JPanel();
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));
        superior.setOpaque(false);
        identidad.setAlignmentX(LEFT_ALIGNMENT);
        identidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        superior.add(identidad);
        superior.add(Box.createVerticalStrut(34));
        JLabel rotulo = EstiloUI.etiqueta("MENÚ PRINCIPAL", 10, Font.BOLD, EstiloUI.DORADO);
        rotulo.setAlignmentX(LEFT_ALIGNMENT);
        superior.add(rotulo);
        superior.add(Box.createVerticalStrut(14));
        superior.add(opcion("Participantes", "participantes", true));
        superior.add(Box.createVerticalStrut(8));
        superior.add(opcion("Talleres", "talleres", false));
        superior.add(Box.createVerticalStrut(8));
        superior.add(opcion("<html>Inscripciones<br>y resultados</html>", "inscripciones", false));
        lateral.add(superior, BorderLayout.NORTH);

        JPanel inferior = new JPanel(new BorderLayout(0, 18));
        inferior.setOpaque(false);
        JButton cerrar = EstiloUI.boton("Cerrar sesión", false);
        cerrar.setName("sesion.cerrar");
        cerrar.addActionListener(evento -> {
            dispose();
            new AccesoSwing(new Credenciales(java.nio.file.Path.of("datos/acceso.txt")),
                    java.nio.file.Path.of("datos/sistema_ef")).setVisible(true);
        });
        inferior.add(cerrar, BorderLayout.NORTH);
        inferior.add(EstiloUI.etiqueta("CAJAMARCA · PERÚ", 10, Font.BOLD,
                new Color(172, 190, 207)), BorderLayout.SOUTH);
        lateral.add(inferior, BorderLayout.SOUTH);
        return lateral;
    }

    private JToggleButton opcion(String titulo, String nombre, boolean elegida) {
        JToggleButton boton = new JToggleButton(titulo, elegida);
        boton.setName("menu." + nombre);
        boton.setUI(new BasicToggleButtonUI());
        boton.setFont(EstiloUI.fuente(Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(true);
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 12));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, nombre.equals("inscripciones") ? 72 : 50));
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addItemListener(evento -> boton.setBackground(boton.isSelected()
                ? new Color(47, 78, 107) : EstiloUI.AZUL));
        boton.setBackground(elegida ? new Color(47, 78, 107) : EstiloUI.AZUL);
        boton.addActionListener(evento -> distribucion.show(secciones, nombre));
        menu.add(boton);
        return boton;
    }
}
