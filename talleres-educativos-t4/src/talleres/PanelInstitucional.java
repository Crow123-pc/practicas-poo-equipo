package talleres;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Portada fotográfica. La imagen está incluida en el JAR y funciona sin Internet. */
final class PanelInstitucional extends JPanel {
    private BufferedImage fotografia;

    PanelInstitucional() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(34, 36, 28, 36));
        try (var recurso = getClass().getResourceAsStream("recursos/colegio-toribio-casanova.png")) {
            if (recurso != null) fotografia = ImageIO.read(recurso);
        } catch (IOException error) {
            // El fondo de color permite ingresar incluso si una copia carece de la fotografía.
            fotografia = null;
        }

        JPanel identidad = transparente(new BorderLayout(14, 0));
        JLabel iniciales = new JLabel("TC", SwingConstants.CENTER);
        iniciales.setFont(EstiloAcceso.fuente(Font.BOLD, 21));
        iniciales.setForeground(EstiloAcceso.DORADO);
        iniciales.setPreferredSize(new Dimension(54, 54));
        iniciales.setBorder(BorderFactory.createLineBorder(new Color(218, 186, 121, 150), 1, true));
        identidad.add(iniciales, BorderLayout.WEST);
        JPanel nombre = transparente(new GridLayout(2, 1, 0, 3));
        nombre.add(texto("INSTITUCIÓN EDUCATIVA", 10, Font.BOLD, new Color(226, 232, 240)));
        nombre.add(texto("Toribio Casanova López", 17, Font.BOLD, Color.WHITE));
        identidad.add(nombre, BorderLayout.CENTER);
        add(identidad, BorderLayout.NORTH);

        JPanel presentacion = transparente(null);
        presentacion.setLayout(new BoxLayout(presentacion, BoxLayout.Y_AXIS));
        JLabel ciudad = texto("CAJAMARCA · PERÚ", 11, Font.BOLD, EstiloAcceso.DORADO);
        presentacion.add(ciudad);
        presentacion.add(Box.createVerticalStrut(16));
        JLabel titulo = texto("<html>Gestión de<br>talleres educativos</html>", 36, Font.BOLD, Color.WHITE);
        presentacion.add(titulo);
        presentacion.add(Box.createVerticalStrut(16));
        presentacion.add(texto("Participantes · Talleres · Resultados", 13, Font.PLAIN, new Color(222, 230, 239)));
        presentacion.add(Box.createVerticalStrut(28));
        JPanel acento = new JPanel();
        acento.setBackground(EstiloAcceso.DORADO);
        acento.setMaximumSize(new Dimension(58, 3));
        acento.setAlignmentX(LEFT_ALIGNMENT);
        presentacion.add(acento);
        presentacion.add(Box.createVerticalStrut(22));
        presentacion.add(texto("Fotografía de la institución", 10, Font.PLAIN, new Color(198, 210, 224)));
        add(presentacion, BorderLayout.SOUTH);
    }

    private static JPanel transparente(LayoutManager layout) {
        JPanel panel = new JPanel(layout); panel.setOpaque(false); return panel;
    }
    private static JLabel texto(String contenido, int tamano, int estilo, Color color) {
        JLabel label = new JLabel(contenido);
        label.setFont(EstiloAcceso.fuente(estilo, tamano));
        label.setForeground(color);label.setAlignmentX(LEFT_ALIGNMENT);return label;
    }
    @Override protected void paintComponent(Graphics original) {
        super.paintComponent(original);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        Graphics2D g = (Graphics2D) original.create();
        int w = getWidth(), h = getHeight();
        g.setColor(EstiloAcceso.AZUL);g.fillRect(0, 0, w, h);
        if (fotografia != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            double escala = Math.max((double) w / fotografia.getWidth(), (double) h / fotografia.getHeight());
            int ancho = (int) Math.ceil(fotografia.getWidth() * escala);
            int alto = (int) Math.ceil(fotografia.getHeight() * escala);
            // El encuadre prioriza la entrada del colegio, situada a la derecha.
            int izquierda = (int) Math.round((w - ancho) * .85);
            g.drawImage(fotografia, izquierda, (h - alto) / 2, ancho, alto, null);
        }
        g.setPaint(new LinearGradientPaint(0, 0, 0, h,
                new float[]{0, .42f, 1}, new Color[]{new Color(13, 34, 57, 150),
                new Color(13, 34, 57, 95), new Color(10, 29, 49, 250)}));
        g.fillRect(0, 0, w, h);
        g.dispose();
    }
}
