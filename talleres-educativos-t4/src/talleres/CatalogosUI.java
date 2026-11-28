package talleres;

import java.awt.Component;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Formularios breves para las clases Tema, Docente y Expositor. */
final class CatalogosUI {
    private CatalogosUI() { }

    private static JTextField campo(String nombre) { return ComponentesUI.campo(nombre, ""); }
    private static void aceptar(Component padre, String titulo, JPanel formulario) {
        if (JOptionPane.showConfirmDialog(padre, formulario, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            throw new AccionesUI.Cancelada();
    }
    static void nuevoTema(Component padre, ServicioTalleres servicio) throws IOException {
        JTextField codigo = campo("tema.codigo"), nombre = campo("tema.nombre"), descripcion = campo("tema.descripcion");
        JPanel form = ComponentesUI.formulario("Código", codigo, "Nombre", nombre, "Descripción", descripcion);
        aceptar(padre, "Nuevo tema", form);
        servicio.registrarTema(ComponentesUI.texto(codigo), ComponentesUI.texto(nombre), ComponentesUI.texto(descripcion));
    }
    static void nuevoDocente(Component padre, ServicioTalleres servicio) throws IOException {
        JTextField codigo = campo("docente.codigo"), nombre = campo("docente.nombre"),
                apellido = campo("docente.apellido"), dni = campo("docente.dni"), area = campo("docente.area");
        JPanel form = ComponentesUI.formulario("Código", codigo, "Nombre", nombre, "Apellido", apellido,
                "DNI", dni, "Área", area);
        aceptar(padre, "Nuevo docente", form);
        servicio.registrarDocente(ComponentesUI.texto(codigo), ComponentesUI.texto(nombre),
                ComponentesUI.texto(apellido), ComponentesUI.texto(dni), ComponentesUI.texto(area));
    }
    static void nuevoExpositor(Component padre, ServicioTalleres servicio) throws IOException {
        JTextField codigo = campo("expositor.codigo"), nombre = campo("expositor.nombre"),
                apellido = campo("expositor.apellido"), dni = campo("expositor.dni"), especialidad = campo("expositor.especialidad");
        JPanel form = ComponentesUI.formulario("Código", codigo, "Nombre", nombre, "Apellido", apellido,
                "DNI", dni, "Especialidad", especialidad);
        aceptar(padre, "Nuevo expositor", form);
        servicio.registrarExpositor(ComponentesUI.texto(codigo), ComponentesUI.texto(nombre),
                ComponentesUI.texto(apellido), ComponentesUI.texto(dni), ComponentesUI.texto(especialidad));
    }
    static void mostrar(Component padre, ServicioTalleres servicio) {
        StringBuilder s = new StringBuilder("Temas:\n");
        servicio.listarTemas().forEach(t -> s.append(t).append('\n'));
        s.append("\nDocentes:\n");
        servicio.listarDocentes().forEach(d -> s.append(d).append('\n'));
        s.append("\nExpositores:\n");
        servicio.listarExpositores().forEach(x -> s.append(x).append('\n'));
        JOptionPane.showMessageDialog(padre, s.toString(), "Catálogos disponibles", JOptionPane.INFORMATION_MESSAGE);
    }
}
