package talleres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.BoxLayout;
import javax.swing.Box;

/** Portada y acceso local para la I. E. Toribio Casanova. */
public final class AccesoSwing extends JFrame {
    private final Credenciales credenciales;
    private final Path datos;
    private final JPasswordField clave = new JPasswordField();
    private final JPasswordField repeticion = new JPasswordField();

    public AccesoSwing(Credenciales credenciales, Path datos) {
        super("Acceso | Gestión de talleres educativos");
        this.credenciales = credenciales;
        this.datos = datos;
        clave.setName("acceso.clave");
        repeticion.setName("acceso.confirmacion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(580, 520);
        setMinimumSize(new Dimension(560, 500));
        setLocationRelativeTo(null);
        JPanel fondo = new JPanel(new BorderLayout(0, 18));
        fondo.setBorder(BorderFactory.createEmptyBorder(25, 38, 30, 38));
        fondo.setBackground(new Color(247, 249, 252));

        JLabel emblema = new JLabel("TC", SwingConstants.CENTER);
        emblema.setOpaque(true);
        emblema.setBackground(new Color(30, 65, 95));
        emblema.setForeground(Color.WHITE);
        emblema.setFont(emblema.getFont().deriveFont(Font.BOLD, 32f));
        emblema.setPreferredSize(new Dimension(90, 90));
        JLabel escuela = new JLabel("I. E. Toribio Casanova", SwingConstants.CENTER);
        escuela.setFont(escuela.getFont().deriveFont(Font.BOLD, 21f));
        JLabel sistema = new JLabel("Gestión de talleres educativos", SwingConstants.CENTER);
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);
        emblema.setAlignmentX(CENTER_ALIGNMENT);
        emblema.setMaximumSize(new Dimension(90,90));
        escuela.setAlignmentX(CENTER_ALIGNMENT);
        sistema.setAlignmentX(CENTER_ALIGNMENT);
        cabecera.add(emblema); cabecera.add(Box.createVerticalStrut(14));
        cabecera.add(escuela); cabecera.add(Box.createVerticalStrut(8)); cabecera.add(sistema);
        fondo.add(cabecera, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 7));
        campos.setOpaque(false);
        campos.add(new JLabel(credenciales.configuradas() ? "Contraseña" : "Cree la contraseña de acceso (mínimo 8 caracteres)"));
        campos.add(clave);
        if (!credenciales.configuradas()) {
            campos.add(new JLabel("Repita la contraseña"));
            campos.add(repeticion);
        }
        fondo.add(campos, BorderLayout.CENTER);
        JButton ingresar = new JButton(credenciales.configuradas() ? "Ingresar" : "Crear acceso e ingresar");
        ingresar.addActionListener(evento -> ingresar());
        clave.addActionListener(evento -> ingresar());
        repeticion.addActionListener(evento -> ingresar());
        fondo.add(ingresar, BorderLayout.SOUTH);
        add(fondo);
    }

    private void ingresar() {
        char[] primera = clave.getPassword();
        char[] segunda = repeticion.getPassword();
        try {
            if (credenciales.configuradas()) {
                if (!credenciales.verificar(primera)) throw new IllegalArgumentException("Contraseña incorrecta");
            } else {
                credenciales.crear(primera, segunda);
            }
            ServicioTalleres servicio = new ServicioTalleres(datos);
            VistaPrincipal ventana = new VistaPrincipal(servicio);
            dispose();
            ventana.setVisible(true);
        } catch (Exception error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "No se pudo ingresar", JOptionPane.WARNING_MESSAGE);
        } finally {
            Arrays.fill(primera, '\0');
            Arrays.fill(segunda, '\0');
            clave.setText(""); repeticion.setText("");
        }
    }
}
