package talleres;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
        setSize(1080, 700);
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);

        JPanel portada = new JPanel(new GridLayout(1, 2));
        portada.add(new PanelInstitucional());
        portada.add(formulario());
        setContentPane(portada);
    }

    /** Componentes y distribución del formulario. La comprobación está en ingresar(). */
    private JPanel formulario() {
        boolean primerAcceso = !credenciales.configuradas();
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        contenido.add(EstiloAcceso.etiqueta("PORTAL DE TALLERES", 11, Font.BOLD, EstiloAcceso.SECUNDARIO));
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(EstiloAcceso.etiqueta(primerAcceso ? "Crea tu acceso" : "Bienvenido", 30,
                Font.BOLD, EstiloAcceso.TEXTO));
        contenido.add(Box.createVerticalStrut(10));
        String mensaje = primerAcceso
                ? "<html>Configura una contraseña para comenzar<br>a gestionar los talleres del colegio.</html>"
                : "<html>Ingresa tu contraseña para continuar<br>con la gestión de talleres.</html>";
        contenido.add(EstiloAcceso.etiqueta(mensaje, 14, Font.PLAIN, EstiloAcceso.SECUNDARIO));
        contenido.add(Box.createVerticalStrut(30));
        agregarCampo(contenido, "Contraseña", clave);
        if (primerAcceso) {
            contenido.add(Box.createVerticalStrut(7));
            contenido.add(EstiloAcceso.etiqueta("Mínimo 8 caracteres", 11, Font.PLAIN, EstiloAcceso.SECUNDARIO));
            contenido.add(Box.createVerticalStrut(18));
            agregarCampo(contenido, "Confirma tu contraseña", repeticion);
        }

        contenido.add(Box.createVerticalStrut(14));
        JCheckBox mostrar = new JCheckBox("Mostrar contraseña");
        mostrar.setName("acceso.mostrar");
        mostrar.setOpaque(false);
        mostrar.setFont(EstiloAcceso.fuente(Font.PLAIN, 12));
        mostrar.setForeground(EstiloAcceso.SECUNDARIO);
        mostrar.setAlignmentX(LEFT_ALIGNMENT);
        mostrar.addActionListener(evento -> {
            char caracter = mostrar.isSelected() ? '\0' : '•';
            clave.setEchoChar(caracter);
            repeticion.setEchoChar(caracter);
        });
        contenido.add(mostrar);
        contenido.add(Box.createVerticalStrut(24));
        JButton ingresar = EstiloAcceso.boton(primerAcceso ? "Crear acceso e ingresar" : "Ingresar");
        ingresar.addActionListener(evento -> ingresar());
        clave.addActionListener(evento -> ingresar());
        repeticion.addActionListener(evento -> ingresar());
        getRootPane().setDefaultButton(ingresar);
        contenido.add(ingresar);

        JPanel centrado = new JPanel(new GridBagLayout());
        centrado.setOpaque(false);
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.weightx = 1;
        centrado.add(contenido, posicion);

        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(38, 54, 30, 54));
        panel.add(centrado, BorderLayout.CENTER);
        JLabel pie = EstiloAcceso.etiqueta("Coordinación académica · Acceso local", 11,
                Font.PLAIN, EstiloAcceso.SECUNDARIO);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private void agregarCampo(JPanel panel, String titulo, JPasswordField campo) {
        JLabel etiqueta = EstiloAcceso.etiqueta(titulo, 13, Font.BOLD, EstiloAcceso.TEXTO);
        etiqueta.setLabelFor(campo);
        panel.add(etiqueta);
        panel.add(Box.createVerticalStrut(8));
        EstiloAcceso.campo(campo);
        panel.add(campo);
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
