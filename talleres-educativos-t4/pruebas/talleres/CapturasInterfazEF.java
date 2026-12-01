package talleres;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Evidencia visual reproducible con datos ficticios; no usa datos de la institución. */
public final class CapturasInterfazEF {
    private static <T extends Component> T buscar(Container root, Class<T> tipo, String nombre) {
        for (Component c:root.getComponents()) {
            if (tipo.isInstance(c) && (nombre.equals(c.getName()) || c instanceof JButton && nombre.equals(((JButton)c).getText()))) return tipo.cast(c);
            if (c instanceof Container) { T hallado=buscar((Container)c,tipo,nombre); if(hallado!=null)return hallado; }
        }
        return null;
    }
    private static void foto(Window ventana,Path destino) throws Exception {
        Container area=ventana instanceof JFrame marco ? marco.getContentPane()
                : ventana instanceof JDialog dialogo ? dialogo.getContentPane() : ventana;
        BufferedImage imagen=new BufferedImage(area.getWidth(),area.getHeight(),BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=imagen.createGraphics();area.paint(g);g.dispose();ImageIO.write(imagen,"png",destino.toFile());
    }
    public static void main(String[] args) throws Exception {
        Path carpeta=Files.createTempDirectory("ef-interfaz-");
        Path salida=Path.of(args.length>0?args[0]:"docs/EF/Capturas");Files.createDirectories(salida);
        ServicioTalleres s=new ServicioTalleres(carpeta.resolve("sistema_ef"));
        s.registrarParticipante("P1","Ana","Pérez","12345678",16,"5to","987654321");
        s.registrarTema("M1","Matemática","Resolución de problemas");
        s.registrarDocente("D1","Rosa","Gómez","11223344","Ciencias");
        s.registrarExpositor("E1","Juan","Ruiz","44332211","Didáctica");
        s.crearTaller("T1","Aprender juntos","Taller educativo de demostración",LocalDateTime.of(2026,12,15,9,0),LocalDateTime.of(2026,12,15,10,0),2,"M1","D1","E1");
        s.inscribir("T1","P1");s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE);s.registrarEvaluacion("T1","P1",18);
        final Throwable[] fallo={null};
        SwingUtilities.invokeAndWait(()->{
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                AccesoSwing acceso=new AccesoSwing(new Credenciales(carpeta.resolve("acceso.txt")),carpeta.resolve("sistema_ef"));
                acceso.setVisible(true);acceso.validate();foto(acceso,salida.resolve("01_Acceso.png"));
                buscar(acceso,JPasswordField.class,"acceso.clave").setText("ClaveDemo2026");
                buscar(acceso,JPasswordField.class,"acceso.confirmacion").setText("ClaveDemo2026");
                buscar(acceso,JButton.class,"Crear acceso e ingresar").doClick();
                VistaPrincipal vista=null;
                for(Window w:Window.getWindows()) if(w instanceof VistaPrincipal && w.isVisible())vista=(VistaPrincipal)w;
                if(vista==null || acceso.isDisplayable())throw new AssertionError("No se completó el acceso desde el botón");
                vista.validate();
                String[] secciones={"participantes","talleres","inscripciones"};
                buscarTabla(vista).setRowSelectionInterval(0,0);
                buscar(vista,JTextField.class,"participante.grado").setText("5to A");
                for(int i=0;i<3;i++){
                    JToggleButton opcion=buscar(vista,JToggleButton.class,"menu."+secciones[i]);
                    if(opcion==null)throw new AssertionError("No se encontró la navegación lateral");
                    opcion.doClick();vista.validate();
                    if(!opcion.isSelected())throw new AssertionError("Menú sin estado activo");
                    String campoVisible=new String[]{"participante.codigo","taller.codigo","inscripcion.taller"}[i];
                    if(!buscar(vista,JTextField.class,campoVisible).isShowing())
                        throw new AssertionError("La sección elegida no se muestra");
                    if(i==2){buscar(vista,JButton.class,"Consultar con SQL").doClick();
                        JTable datos=buscarTabla(vista);if(datos==null||datos.getRowCount()!=1)throw new AssertionError("JOIN sin resultado en GUI");}
                    foto(vista,salida.resolve("0"+(i+2)+"_"+new String[]{"Participantes","Talleres","Resultados"}[i]+".png"));
                }
                buscar(vista,JToggleButton.class,"menu.participantes").doClick();
                if(!buscar(vista,JTextField.class,"participante.grado").getText().equals("5to A"))
                    throw new AssertionError("La navegación borró el formulario");
                buscar(vista,JTextField.class,"participante.codigo").setText("P2");
                buscar(vista,JTextField.class,"participante.nombre").setText("Luis");
                buscar(vista,JTextField.class,"participante.apellido").setText("Díaz");
                buscar(vista,JTextField.class,"participante.dni").setText("123");
                buscar(vista,JTextField.class,"participante.edad").setText("16");
                buscar(vista,JTextField.class,"participante.grado").setText("5to");
                Timer cerrar=new Timer(600,event->{
                    for(Window w:Window.getWindows())if(w instanceof JDialog && w.isVisible()){
                        try{foto(w,salida.resolve("05_Validacion_DNI.png"));}catch(Exception e){fallo[0]=e;}
                        w.dispose();
                    }
                });cerrar.setRepeats(false);cerrar.start();
                buscar(vista,JButton.class,"Registrar").doClick();
                if(new ServicioTalleres(carpeta.resolve("sistema_ef")).listarParticipantes().size()!=1)
                    throw new AssertionError("La GUI aceptó DNI inválido");
                foto(vista,salida.resolve("06_Error_en_estado.png"));
                buscar(vista,JTextField.class,"participante.dni").setText("87654321");
                buscar(vista,JTextField.class,"participante.telefono").setText("12A");
                Timer cerrarTelefono=new Timer(500,event->{
                    for(Window w:Window.getWindows())if(w instanceof JDialog && w.isVisible())w.dispose();
                });cerrarTelefono.setRepeats(false);cerrarTelefono.start();
                buscar(vista,JButton.class,"Registrar").doClick();
                if(new ServicioTalleres(carpeta.resolve("sistema_ef")).listarParticipantes().size()!=1)
                    throw new AssertionError("Se aceptó teléfono inválido");
                buscar(vista,JTextField.class,"participante.telefono").setText("+51 912345678");
                buscar(vista,JButton.class,"Registrar").doClick();
                if(!new ServicioTalleres(carpeta.resolve("sistema_ef")).buscarParticipante("P2").telefono().equals("912345678"))
                    throw new AssertionError("El teléfono no se guardó desde la interfaz");
                vista.setSize(1080,680);vista.validate();
                buscar(vista,JToggleButton.class,"menu.talleres").doClick();vista.validate();
                JButton ultimo=buscar(vista,JButton.class,"Banco de preguntas");
                ultimo.scrollRectToVisible(new java.awt.Rectangle(0,0,ultimo.getWidth(),ultimo.getHeight()));vista.validate();
                if(ultimo.getVisibleRect().height!=ultimo.getHeight())
                    throw new AssertionError("No se puede alcanzar la última acción en ventana reducida");
                foto(vista,salida.resolve("07_Talleres_pantalla_pequena.png"));
                vista.dispose();
            }catch(Throwable error){fallo[0]=error;for(Window w:Window.getWindows())w.dispose();}
        });
        if(fallo[0]!=null)throw new AssertionError("Falló recorrido Swing",fallo[0]);
        System.out.println("GUI EF: acceso, menú lateral, conservación del formulario, consulta JOIN, rechazo de DNI y teléfono inválidos, guardado de teléfono y ventana reducida. Datos ficticios.");
        System.exit(0);
    }
    private static JTable buscarTabla(Container c) {
        for(Component x:c.getComponents()) {
            if(x instanceof JTable && x.isShowing())return (JTable)x;
            if(x instanceof Container){JTable t=buscarTabla((Container)x);if(t!=null)return t;}
        }
        return null;
    }
}
