package talleres;

import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Entrada de respuestas, valoración y exportación de constancia. */
final class ResultadosUI {
    private ResultadosUI() { }

    static void responder(Component padre, ServicioTalleres servicio, String taller, String participante) throws java.io.IOException {
        servicio.consultarRespuestas(taller, participante);
        List<Pregunta> preguntas = servicio.preguntasDelTaller(taller);
        if (preguntas.isEmpty()) throw new IllegalArgumentException("El taller no tiene preguntas asignadas");
        JComboBox<String> selector = new JComboBox<>(preguntas.stream().map(Pregunta::codigo).toArray(String[]::new));
        ActividadesUI.confirmar(padre, new Object[]{"Seleccione la pregunta", selector}, "Responder evaluación");
        Pregunta p = servicio.buscarPregunta((String) selector.getSelectedItem());
        JTextArea contenido = new JTextArea(p.enunciado() + "\n\n1 · " + p.opcionA() + "\n2 · " + p.opcionB()
                + "\n3 · " + p.opcionC(), 12, 52);
        contenido.setEditable(false); contenido.setLineWrap(true); contenido.setWrapStyleWord(true); contenido.setCaretPosition(0);
        JComboBox<Integer> respuesta = new JComboBox<>(new Integer[]{1, 2, 3});
        ActividadesUI.confirmar(padre, new Object[]{new JScrollPane(contenido), "Seleccione el número de alternativa", respuesta,
                "Una respuesta nueva reemplaza la respuesta anterior de esta pregunta."}, "Pregunta " + p.codigo());
        servicio.registrarRespuesta(taller, participante, p.codigo(), respuesta.getSelectedIndex() + 1);
    }

    static void autoevaluacion(Component padre, ServicioTalleres servicio, String taller, String participante) {
        ServicioTalleres.Autoevaluacion r = servicio.calcularAutoevaluacion(taller, participante);
        JOptionPane.showMessageDialog(padre, "Aciertos: " + r.aciertos() + " de " + r.total() + "\nNota calculada: " + r.nota()
                + " / 20\nEste resultado no modifica la nota manual de la inscripción.", "Autoevaluación", JOptionPane.INFORMATION_MESSAGE);
    }

    static void satisfaccion(Component padre, ServicioTalleres servicio, String taller, String participante) throws java.io.IOException {
        String[] opciones = {"Registrar valoración", "Ver resumen", "Quitar valoración"};
        int opcion = JOptionPane.showOptionDialog(padre, "Valoración del taller en escala de 1 a 5.", "Satisfacción",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (opcion < 0) throw new AccionesUI.Cancelada();
        if (opcion == 0) {
            JComboBox<Integer> puntos = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
            JTextField comentario = new JTextField(24);
            JPanel formulario = ComponentesUI.formulario("Puntuación", puntos, "Comentario opcional", comentario);
            ActividadesUI.confirmar(padre, formulario, "Registrar satisfacción");
            servicio.registrarSatisfaccion(taller, participante, (Integer) puntos.getSelectedItem(), ComponentesUI.texto(comentario));
        } else if (opcion == 2) {
            ActividadesUI.confirmar(padre, "¿Quitar la valoración registrada de este participante?", "Quitar valoración");
            servicio.quitarSatisfaccion(taller, participante);
        } else {
            ServicioTalleres.ResumenSatisfaccion r = servicio.consultarSatisfaccion(taller);
            JOptionPane.showMessageDialog(padre, "Respuestas: " + r.respuestas() + "\nPromedio: "
                    + String.format(java.util.Locale.ROOT, "%.2f / 5", r.promedio()), "Satisfacción", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    static void constancia(Component padre, ServicioTalleres servicio, String taller, String participante) throws java.io.IOException {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File("constancia-" + participante + "-" + taller + ".txt"));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) throw new AccionesUI.Cancelada();
        Path destino = selector.getSelectedFile().toPath();
        if (Files.exists(destino) && JOptionPane.showConfirmDialog(padre, "¿Reemplazar el archivo existente?",
                "Confirmar constancia", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) throw new AccionesUI.Cancelada();
        Path guardado = servicio.generarConstancia(taller, participante, destino);
        JOptionPane.showMessageDialog(padre, "Constancia académica guardada en " + guardado.toAbsolutePath(),
                "Constancia", JOptionPane.INFORMATION_MESSAGE);
    }
}
