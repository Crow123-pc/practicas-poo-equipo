package talleres;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

/** Colores y componentes visuales compartidos. No contiene reglas del proyecto. */
final class EstiloUI {
    static final Color AZUL = new Color(19, 43, 67);
    static final Color FONDO = new Color(244, 247, 251);
    static final Color TEXTO = new Color(31, 45, 61);
    static final Color SECUNDARIO = new Color(108, 121, 137);
    static final Color BORDE = new Color(224, 231, 239);
    static final Color DORADO = new Color(218, 186, 121);

    private EstiloUI() { }

    static Font fuente(int estilo, int tamano) {
        return new Font(Font.SANS_SERIF, estilo, tamano);
    }

    static JLabel etiqueta(String texto, int tamano, int estilo, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    static JPanel tarjeta() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return panel;
    }

    static JButton boton(String titulo, boolean principal) {
        JButton boton = new JButton(titulo);
        boton.setUI(new BasicButtonUI());
        boton.setFont(fuente(Font.BOLD, 12));
        boton.setBackground(principal ? AZUL : Color.WHITE);
        boton.setForeground(principal ? Color.WHITE : TEXTO);
        boton.setOpaque(true);
        boton.setFocusPainted(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(principal ? AZUL : BORDE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        return boton;
    }

    /** Se carga desde el JAR, conservando la proporción de la imagen recibida. */
    static JLabel logo(int alto) {
        JLabel logo = new JLabel("", SwingConstants.CENTER);
        var ruta = EstiloUI.class.getResource("recursos/logo-colegio.png");
        if (ruta != null) {
            ImageIcon original = new ImageIcon(ruta);
            int ancho = Math.max(1, original.getIconWidth() * alto / original.getIconHeight());
            Image imagen = original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(imagen));
            logo.setPreferredSize(new Dimension(ancho + 12, alto + 12));
        } else {
            logo.setText("TC");
            logo.setFont(fuente(Font.BOLD, 20));
            logo.setForeground(AZUL);
        }
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        logo.setToolTipText("I. E. Toribio Casanova López");
        return logo;
    }
}
