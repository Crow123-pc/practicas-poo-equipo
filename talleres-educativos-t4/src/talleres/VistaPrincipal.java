package talleres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** Ventana principal: tres apartados, sin reglas de negocio ni validaciones de datos. */
public final class VistaPrincipal extends JFrame {
    public VistaPrincipal(ServicioTalleres servicio) {
        super("Gestión de talleres educativos | I. E. Toribio Casanova");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1050, pantalla.width), Math.min(680, pantalla.height)));
        setSize(Math.min(1320, pantalla.width), Math.min(820, pantalla.height));
        setLocationRelativeTo(null);

        JLabel estado = new JLabel("Listo. Los cambios válidos se guardan automáticamente.");
        estado.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        AccionesUI acciones = new AccionesUI(this, estado);
        JTabbedPane vistas = new JTabbedPane();
        vistas.setName("vistas");
        vistas.setFont(vistas.getFont().deriveFont(Font.BOLD, 14f));
        vistas.addTab("Participantes", new PanelParticipantes(servicio, acciones));
        vistas.addTab("Talleres", new PanelTalleres(servicio, acciones, this));
        vistas.addTab("Inscripciones y resultados", new PanelInscripciones(servicio, acciones, this));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(new Color(30, 65, 95));
        cabecera.setBorder(BorderFactory.createEmptyBorder(13, 20, 13, 20));
        JLabel titulo = new JLabel("I. E. Toribio Casanova  |  Gestión de talleres educativos");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 19f));
        cabecera.add(titulo, BorderLayout.CENTER);
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.addActionListener(evento -> {
            dispose();
            new AccesoSwing(new Credenciales(java.nio.file.Path.of("datos/acceso.txt")),
                    java.nio.file.Path.of("datos/sistema_ef")).setVisible(true);
        });
        cabecera.add(cerrar, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);
        add(vistas, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);
    }
}
