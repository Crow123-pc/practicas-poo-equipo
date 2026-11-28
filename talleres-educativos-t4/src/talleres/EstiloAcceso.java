package talleres;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicPasswordFieldUI;

/** Aspecto visual de la portada; no contiene autenticación ni reglas del negocio. */
final class EstiloAcceso {
    static final Color AZUL = new Color(19, 43, 67);
    static final Color DORADO = new Color(218, 186, 121);
    static final Color TEXTO = new Color(31, 45, 61);
    static final Color SECUNDARIO = new Color(104, 116, 132);
    private EstiloAcceso() { }
    static Font fuente(int estilo, int tamano) { return new Font(Font.SANS_SERIF, estilo, tamano); }
    static JLabel etiqueta(String texto, int tamano, int estilo, Color color) {
        JLabel label = new JLabel(texto);label.setFont(fuente(estilo, tamano));
        label.setForeground(color);label.setAlignmentX(Component.LEFT_ALIGNMENT);return label;
    }
    static void campo(JPasswordField campo) {
        campo.setUI(new BasicPasswordFieldUI());
        campo.setFont(fuente(Font.PLAIN, 18));campo.setEchoChar('•');
        campo.setBackground(new Color(248, 250, 252));campo.setForeground(TEXTO);
        campo.setCaretColor(AZUL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 220, 229), 1, true),
                BorderFactory.createEmptyBorder(10, 13, 10, 13)));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        campo.setPreferredSize(new Dimension(350, 48));
    }
    static JButton boton(String texto) {
        JButton boton = new JButton(texto) {
            @Override protected void paintComponent(Graphics original) {
                Graphics2D g = (Graphics2D) original.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getModel().isPressed() ? new Color(10, 30, 50)
                        : getModel().isRollover() ? new Color(34, 67, 96) : AZUL);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (hasFocus()) {g.setColor(DORADO);g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 10, 10);}
                g.dispose();super.paintComponent(original);
            }
        };
        boton.setFont(fuente(Font.BOLD, 14));boton.setForeground(Color.WHITE);
        boton.setContentAreaFilled(false);boton.setOpaque(false);boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setPreferredSize(new Dimension(350, 48));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));return boton;
    }
}
