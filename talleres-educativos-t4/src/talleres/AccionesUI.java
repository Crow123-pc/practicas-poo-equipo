package talleres;

import java.awt.Color;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Un solo lugar para eventos, try/catch y mensajes visibles de error. */
final class AccionesUI {
    @FunctionalInterface interface Operacion { void ejecutar() throws IOException; }
    static final class Cancelada extends RuntimeException { }

    private final JFrame ventana;
    private final JLabel estado;

    AccionesUI(JFrame ventana, JLabel estado) { this.ventana = ventana; this.estado = estado; }

    JButton boton(JPanel panel, String titulo, Operacion operacion) {
        JButton boton = EstiloUI.boton(titulo, panel.getComponentCount() == 0);
        boton.addActionListener(evento -> {
            try {
                operacion.ejecutar();
                estado.setForeground(new Color(24, 91, 66));
                estado.setText("Operación completada: " + titulo);
            } catch (Cancelada cancelada) {
                estado.setForeground(new Color(60, 70, 85));
                estado.setText("Operación cancelada");
            } catch (IllegalArgumentException | IOException error) {
                estado.setForeground(new Color(165, 43, 43));
                estado.setText("Error: " + error.getMessage());
                JOptionPane.showMessageDialog(ventana, error.getMessage(), "Revise los datos",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(boton);
        return boton;
    }
}
