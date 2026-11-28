package talleres;

import java.awt.Component;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Formularios de agenda, materiales y banco de preguntas. El servicio aplica las reglas. */
final class ActividadesUI {
    private ActividadesUI() { }

    static void agendaYMateriales(Component padre, ServicioTalleres servicio, String taller) throws java.io.IOException {
        String id = servicio.buscarTaller(taller).codigo();
        String[] opciones = {"Guardar agenda", "Ver agenda", "Registrar material", "Ver materiales"};
        int opcion = JOptionPane.showOptionDialog(padre, "Taller " + id + ": elija una acción", "Agenda y materiales",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (opcion < 0) throw new AccionesUI.Cancelada();
        if (opcion == 0) {
            JTextArea agenda = new JTextArea(10, 48);
            agenda.setLineWrap(true); agenda.setWrapStyleWord(true);
            agenda.setText(String.join("\n", servicio.consultarAgenda(id).stream().map(Agenda::actividad).toList()));
            Object[] mensaje = {"Un punto de agenda por línea (se reemplaza la agenda actual)", new JScrollPane(agenda)};
            confirmar(padre, mensaje, "Agenda del taller " + id);
            List<String> actividades = Arrays.stream(agenda.getText().split("\\R")).map(String::strip).filter(s -> !s.isEmpty()).toList();
            servicio.registrarAgenda(id, actividades);
        } else if (opcion == 1) {
            DefaultTableModel modelo = ComponentesUI.modelo("Orden", "Actividad");
            servicio.consultarAgenda(id).forEach(a -> modelo.addRow(new Object[]{a.orden(), a.actividad()}));
            tabla(padre, modelo, "Agenda del taller " + id, "Sin puntos de agenda");
        } else if (opcion == 2) {
            JTextField codigo = new JTextField(22), nombre = new JTextField(22), recurso = new JTextField(22);
            JPanel formulario = ComponentesUI.formulario("Código", codigo, "Nombre", nombre, "Ruta o enlace del recurso", recurso);
            confirmar(padre, formulario, "Registrar material en " + id);
            servicio.registrarMaterial(ComponentesUI.texto(codigo), id, ComponentesUI.texto(nombre), ComponentesUI.texto(recurso));
        } else {
            DefaultTableModel modelo = ComponentesUI.modelo("Código", "Nombre", "Referencia");
            servicio.consultarMateriales(id).forEach(m -> modelo.addRow(new Object[]{m.codigo(), m.nombre(), m.recurso()}));
            tabla(padre, modelo, "Materiales del taller " + id, "Sin materiales registrados");
        }
    }

    static void bancoPreguntas(Component padre, ServicioTalleres servicio, String taller) throws java.io.IOException {
        String[] opciones = {"Crear pregunta", "Editar pregunta", "Asignar al taller", "Ver preguntas del taller", "Ver banco"};
        int opcion = JOptionPane.showOptionDialog(padre, "Cada pregunta tiene tres alternativas y una respuesta correcta.", "Banco de preguntas",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (opcion < 0) throw new AccionesUI.Cancelada();
        if (opcion == 0 || opcion == 1) {
            JTextField codigo = new JTextField(22), enunciado = new JTextField(22), a = new JTextField(22), b = new JTextField(22), c = new JTextField(22);
            JComboBox<Integer> correcta = new JComboBox<>(new Integer[]{1, 2, 3});
            if (opcion == 1) {
                String buscar = JOptionPane.showInputDialog(padre, "Código de la pregunta a editar");
                if (buscar == null) throw new AccionesUI.Cancelada();
                Pregunta p = servicio.buscarPregunta(buscar);
                codigo.setText(p.codigo()); codigo.setEditable(false); enunciado.setText(p.enunciado());
                a.setText(p.opcionA()); b.setText(p.opcionB()); c.setText(p.opcionC()); correcta.setSelectedItem(p.correcta());
            }
            JPanel formulario = ComponentesUI.formulario("Código", codigo, "Enunciado", enunciado,
                    "1 · Alternativa A", a, "2 · Alternativa B", b, "3 · Alternativa C", c, "Correcta", correcta);
            confirmar(padre, formulario, opcion == 0 ? "Crear pregunta" : "Editar pregunta");
            if (opcion == 0) servicio.crearPregunta(ComponentesUI.texto(codigo), ComponentesUI.texto(enunciado),
                    ComponentesUI.texto(a), ComponentesUI.texto(b), ComponentesUI.texto(c), (Integer) correcta.getSelectedItem());
            else servicio.editarPregunta(ComponentesUI.texto(codigo), ComponentesUI.texto(enunciado),
                    ComponentesUI.texto(a), ComponentesUI.texto(b), ComponentesUI.texto(c), (Integer) correcta.getSelectedItem());
        } else if (opcion == 2) {
            String id = servicio.buscarTaller(taller).codigo();
            String pregunta = JOptionPane.showInputDialog(padre, "Código de pregunta para asignar a " + id);
            if (pregunta == null) throw new AccionesUI.Cancelada();
            servicio.asociarPregunta(id, pregunta);
        } else {
            List<Pregunta> preguntas = opcion == 3 ? servicio.preguntasDelTaller(taller) : servicio.listarPreguntas();
            DefaultTableModel modelo = ComponentesUI.modelo("Código", "Enunciado", "1 · A", "2 · B", "3 · C", "Correcta");
            preguntas.forEach(p -> modelo.addRow(new Object[]{p.codigo(), p.enunciado(), p.opcionA(), p.opcionB(), p.opcionC(), p.correcta()}));
            tabla(padre, modelo, opcion == 3 ? "Preguntas del taller " + taller : "Banco de preguntas", "Sin preguntas registradas");
        }
    }

    static void confirmar(Component padre, Object formulario, String titulo) {
        if (JOptionPane.showConfirmDialog(padre, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) throw new AccionesUI.Cancelada();
    }
    static void tabla(Component padre, DefaultTableModel modelo, String titulo, String vacio) {
        if (modelo.getRowCount() == 0) { JOptionPane.showMessageDialog(padre, vacio, titulo, JOptionPane.INFORMATION_MESSAGE); return; }
        JTable tabla = new JTable(modelo); tabla.setRowHeight(28);
        JScrollPane panel = new JScrollPane(tabla); panel.setPreferredSize(new Dimension(900, 300));
        JOptionPane.showMessageDialog(padre, panel, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
