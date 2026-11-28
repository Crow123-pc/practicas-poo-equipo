package talleres;

import java.awt.BorderLayout;
import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Una inscripción une participante y taller; aquí se maneja su asistencia y nota. */
final class PanelInscripciones extends JPanel {
    private final ServicioTalleres servicio;
    private final DefaultTableModel modelo = ComponentesUI.modelo("Taller", "Participante", "Nombre", "Asistencia", "Nota");
    private final JTextField taller = ComponentesUI.campo("inscripcion.taller", "");
    private final JTextField participante = ComponentesUI.campo("inscripcion.participante", "");
    private final JTextField nota = ComponentesUI.campo("inscripcion.nota", "");
    private final JComboBox<Inscripcion.Asistencia> asistencia = new JComboBox<>(Inscripcion.Asistencia.values());

    PanelInscripciones(ServicioTalleres servicio, AccionesUI acciones, Component padre) {
        super(new BorderLayout());
        this.servicio = servicio;
        JTable tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (evento.getValueIsAdjusting() || tabla.getSelectedRow() < 0) return;
            int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
            taller.setText((String) modelo.getValueAt(fila, 0));
            participante.setText((String) modelo.getValueAt(fila, 1));
            asistencia.setSelectedItem(modelo.getValueAt(fila, 3));
            Object valorNota = modelo.getValueAt(fila, 4);
            nota.setText(valorNota instanceof Number ? valorNota.toString() : "");
        });
        JPanel botones = ComponentesUI.acciones();
        acciones.boton(botones, "Inscribir", () -> {
            servicio.inscribir(ComponentesUI.texto(taller), ComponentesUI.texto(participante));
            mostrarInscritos();
        });
        acciones.boton(botones, "Listar inscritos", this::mostrarInscritos);
        acciones.boton(botones, "Consultar con SQL", () -> {
            ComponentesUI.limpiar(modelo);
            for (RepositorioJdbc.ResultadoTaller r : servicio.consultarResultadosSql(ComponentesUI.texto(taller)))
                modelo.addRow(new Object[]{r.tallerCodigo(), r.participanteCodigo(), r.nombreCompleto(),
                        r.asistencia(), r.nota() == null ? "Pendiente" : r.nota()});
        });
        acciones.boton(botones, "Cancelar inscripción", () -> {
            ActividadesUI.confirmar(padre, "¿Cancelar la inscripción de " + ComponentesUI.texto(participante)
                    + " en " + ComponentesUI.texto(taller) + "?\nSe eliminarán su asistencia, nota, respuestas y valoración de este taller.",
                    "Confirmar cancelación");
            servicio.cancelarInscripcion(ComponentesUI.texto(taller), ComponentesUI.texto(participante));
            mostrarInscritos();
        });
        acciones.boton(botones, "Registrar asistencia", () -> {
            servicio.registrarAsistencia(ComponentesUI.texto(taller), ComponentesUI.texto(participante),
                    (Inscripcion.Asistencia) asistencia.getSelectedItem());
            mostrarInscritos();
        });
        acciones.boton(botones, "Registrar nota", () -> {
            servicio.registrarEvaluacion(ComponentesUI.texto(taller), ComponentesUI.texto(participante),
                    ComponentesUI.entero(nota, "Nota"));
            mostrarInscritos();
        });
        acciones.boton(botones, "Historial", () -> {
            Participante p = servicio.buscarParticipante(ComponentesUI.texto(participante));
            ComponentesUI.limpiar(modelo);
            for (ServicioTalleres.Historial h : servicio.historialParticipante(p.codigo()))
                modelo.addRow(new Object[]{h.taller().codigo(), p.codigo(), p.nombreCompleto(),
                        h.asistencia(), h.nota() == null ? "Pendiente" : h.nota()});
        });
        acciones.boton(botones, "Resumen asistencia", () -> {
            ServicioTalleres.ResumenAsistencia r = servicio.resumenAsistencia(ComponentesUI.texto(taller));
            JOptionPane.showMessageDialog(padre, "Presentes: " + r.presentes() + "\nAusentes: " + r.ausentes()
                    + "\nPendientes: " + r.pendientes(), "Asistencia", JOptionPane.INFORMATION_MESSAGE);
        });
        acciones.boton(botones, "Promedio de notas", () -> {
            var promedio = servicio.promedioEvaluacion(ComponentesUI.texto(taller));
            String mensaje = promedio.isPresent()
                    ? String.format(java.util.Locale.ROOT, "Promedio: %.2f", promedio.getAsDouble())
                    : "Sin notas registradas";
            JOptionPane.showMessageDialog(padre, mensaje, "Evaluaciones", JOptionPane.INFORMATION_MESSAGE);
        });
        acciones.boton(botones, "Exportar reporte CSV", () -> {
            JFileChooser selector = new JFileChooser();
            selector.setSelectedFile(new java.io.File("reporte-taller.csv"));
            if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) throw new AccionesUI.Cancelada();
            Path destino = selector.getSelectedFile().toPath();
            if (Files.exists(destino) && JOptionPane.showConfirmDialog(padre,
                    "¿Reemplazar el archivo existente?", "Confirmar exportación",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) throw new AccionesUI.Cancelada();
            servicio.exportarReporte(ComponentesUI.texto(taller), destino);
            JOptionPane.showMessageDialog(padre, "Reporte guardado en " + destino.toAbsolutePath());
        });
        acciones.boton(botones, "Quitar nota", () -> {
            ActividadesUI.confirmar(padre, "¿Quitar la nota manual de esta inscripción?", "Confirmar corrección de nota");
            servicio.quitarEvaluacion(ComponentesUI.texto(taller), ComponentesUI.texto(participante));
            mostrarInscritos();
        });
        acciones.boton(botones, "Responder evaluación", () -> ResultadosUI.responder(padre, servicio,
                ComponentesUI.texto(taller), ComponentesUI.texto(participante)));
        acciones.boton(botones, "Calcular autoevaluación", () -> ResultadosUI.autoevaluacion(padre, servicio,
                ComponentesUI.texto(taller), ComponentesUI.texto(participante)));
        acciones.boton(botones, "Satisfacción", () -> ResultadosUI.satisfaccion(padre, servicio,
                ComponentesUI.texto(taller), ComponentesUI.texto(participante)));
        acciones.boton(botones, "Generar constancia", () -> ResultadosUI.constancia(padre, servicio,
                ComponentesUI.texto(taller), ComponentesUI.texto(participante)));
        if (!servicio.listarTalleres().isEmpty()) {
            taller.setText(servicio.listarTalleres().get(0).codigo());
            mostrarInscritos();
        }
        add(ComponentesUI.vista("Inscripciones y resultados", "Marque PRESENTE antes de asignar una nota de 0 a 20.",
                ComponentesUI.formulario("Código de taller", taller, "Código de participante", participante,
                        "Asistencia", asistencia, "Nota (0 a 20)", nota), botones, tabla));
    }

    private void mostrarInscritos() {
        ComponentesUI.limpiar(modelo);
        for (Inscripcion i : servicio.listarInscritos(ComponentesUI.texto(taller))) {
            Participante p = servicio.buscarParticipante(i.participanteCodigo());
            modelo.addRow(new Object[]{i.tallerCodigo(), i.participanteCodigo(), p.nombreCompleto(),
                    i.asistencia(), i.nota() == null ? "Pendiente" : i.nota()});
        }
    }
}
