package talleres;

import java.nio.file.Path;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Único punto de entrada. Las validaciones viven en Validador y ServicioTalleres. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignorado) { /* Se usa el aspecto estándar de Swing. */ }
            Path carpeta = Path.of("datos");
            new AccesoSwing(new Credenciales(carpeta.resolve("acceso.txt")),
                    carpeta.resolve("sistema_t4.csv")).setVisible(true);
        });
    }
}
