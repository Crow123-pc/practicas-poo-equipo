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
        BufferedImage imagen=new BufferedImage(ventana.getWidth(),ventana.getHeight(),BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=imagen.createGraphics();ventana.paint(g);g.dispose();ImageIO.write(imagen,"png",destino.toFile());
    }
    public static void main(String[] args) throws Exception {
        Path carpeta=Files.createTempDirectory("ef-interfaz-");
        Path salida=Path.of(args.length>0?args[0]:"docs/EF/Capturas");Files.createDirectories(salida);
        ServicioTalleres s=new ServicioTalleres(carpeta.resolve("sistema_ef"));
        s.registrarParticipante("P1","Ana","Pérez","12345678",16,"5to");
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
                JTabbedPane tabs=buscar(vista,JTabbedPane.class,"vistas");
                if(tabs==null) {
                    for(Component c: vista.getContentPane().getComponents()) if(c instanceof JTabbedPane)tabs=(JTabbedPane)c;
                }
                if(tabs==null)throw new AssertionError("No se encontraron pestañas");
                for(int i=0;i<3;i++){
                    tabs.setSelectedIndex(i);vista.validate();
                    if(i==2){buscar(vista,JButton.class,"Consultar con SQL").doClick();
                        JTable datos=buscarTabla(vista);if(datos==null||datos.getRowCount()!=1)throw new AssertionError("JOIN sin resultado en GUI");}
                    foto(vista,salida.resolve("0"+(i+2)+"_"+new String[]{"Participantes","Talleres","Resultados"}[i]+".png"));
                }
                tabs.setSelectedIndex(0);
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
                foto(vista,salida.resolve("06_Error_en_estado.png"));vista.dispose();
            }catch(Throwable error){fallo[0]=error;for(Window w:Window.getWindows())w.dispose();}
        });
        if(fallo[0]!=null)throw new AssertionError("Falló recorrido Swing",fallo[0]);
        System.out.println("GUI EF: creación de acceso e ingreso por botón, 3 pestañas, consulta JOIN y rechazo DNI capturados con datos ficticios.");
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
