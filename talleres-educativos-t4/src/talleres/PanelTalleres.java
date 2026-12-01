package talleres;

import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Gestión de temas, docentes, expositores y talleres programados. */
final class PanelTalleres extends JPanel {
    private final ServicioTalleres servicio;
    private final DefaultTableModel modelo = ComponentesUI.modelo("Código", "Título", "Descripción", "Inicio",
            "Fin", "Cupo", "Tema", "Docente", "Expositor");
    private final JTextField codigo = ComponentesUI.campo("taller.codigo", "");
    private final JTextField titulo = ComponentesUI.campo("taller.titulo", "");
    private final JTextField descripcion = ComponentesUI.campo("taller.descripcion", "");
    private final JTextField inicio = ComponentesUI.campo("taller.inicio", ComponentesUI.mostrar(LocalDate.now().atTime(9, 0)));
    private final JTextField fin = ComponentesUI.campo("taller.fin", ComponentesUI.mostrar(LocalDate.now().atTime(10, 0)));
    private final JTextField cupo = ComponentesUI.campo("taller.cupo", "30");
    private final JTextField tema = ComponentesUI.campo("taller.tema", "");
    private final JTextField docente = ComponentesUI.campo("taller.docente", "");
    private final JTextField expositor = ComponentesUI.campo("taller.expositor", "");
    private final JTextField desde = ComponentesUI.campo("taller.desde", ComponentesUI.mostrar(LocalDate.now().atStartOfDay()));
    private final JTextField hasta = ComponentesUI.campo("taller.hasta", ComponentesUI.mostrar(LocalDate.now().plusDays(7).atTime(23, 59)));

    PanelTalleres(ServicioTalleres servicio, AccionesUI acciones, Component padre) {
        super(new BorderLayout());
        this.servicio = servicio;
        JTable tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (evento.getValueIsAdjusting() || tabla.getSelectedRow() < 0) return;
            int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
            JTextField[] campos = {codigo, titulo, descripcion, inicio, fin, cupo, tema, docente, expositor};
            for (int i = 0; i < campos.length; i++) campos[i].setText("" + modelo.getValueAt(fila, i));
        });
        JPanel botones = ComponentesUI.acciones();
        acciones.boton(botones, "Crear taller", () -> { guardar(false); mostrar(servicio.listarTalleres()); });
        acciones.boton(botones, "Listar", () -> mostrar(servicio.listarTalleres()));
        acciones.boton(botones, "Buscar", () -> mostrar(List.of(servicio.buscarTaller(ComponentesUI.texto(codigo)))));
        acciones.boton(botones, "Actualizar", () -> { guardar(true); mostrar(servicio.listarTalleres()); });
        acciones.boton(botones, "Eliminar", () -> {
            ActividadesUI.confirmar(padre, "¿Eliminar el taller " + ComponentesUI.texto(codigo)
                    + "?\nTambién se eliminarán su agenda, materiales y asignaciones de preguntas.", "Confirmar eliminación de taller");
            servicio.eliminarTaller(ComponentesUI.texto(codigo)); mostrar(servicio.listarTalleres());
        });
        acciones.boton(botones, "Filtrar fechas", () -> mostrar(servicio.filtrarTalleresPorFechas(
                ComponentesUI.fechaHora(desde), ComponentesUI.fechaHora(hasta))));
        acciones.boton(botones, "Ver cupos", () -> JOptionPane.showMessageDialog(padre,
                "Cupos disponibles: " + servicio.cuposDisponibles(ComponentesUI.texto(codigo)),
                "Cupos", JOptionPane.INFORMATION_MESSAGE));
        acciones.boton(botones, "Asignar expositor", () -> {
            servicio.asignarExpositor(ComponentesUI.texto(codigo), ComponentesUI.texto(expositor));
            mostrar(servicio.listarTalleres());
        });
        acciones.boton(botones, "Nuevo tema", () -> CatalogosUI.nuevoTema(padre, servicio));
        acciones.boton(botones, "Nuevo docente", () -> CatalogosUI.nuevoDocente(padre, servicio));
        acciones.boton(botones, "Nuevo expositor", () -> CatalogosUI.nuevoExpositor(padre, servicio));
        acciones.boton(botones, "Ver catálogos", () -> CatalogosUI.mostrar(padre, servicio));
        acciones.boton(botones, "Agenda y materiales", () -> ActividadesUI.agendaYMateriales(padre, servicio, ComponentesUI.texto(codigo)));
        acciones.boton(botones, "Banco de preguntas", () -> ActividadesUI.bancoPreguntas(padre, servicio, ComponentesUI.texto(codigo)));
        mostrar(servicio.listarTalleres());
        add(ComponentesUI.vista("Talleres", "Primero registre tema, docente y expositor. El título puede repetirse en otra edición.",
                ComponentesUI.formularioColumnas(3, "Código", codigo, "Título", titulo, "Descripción", descripcion,
                        "Inicio AAAA-MM-DD HH:mm", inicio, "Fin AAAA-MM-DD HH:mm", fin, "Cupo", cupo,
                        "Código de tema", tema, "Código de docente", docente, "Código de expositor", expositor,
                        "Filtrar desde", desde, "Filtrar hasta", hasta), botones, tabla));
    }

    private void guardar(boolean actualizar) throws java.io.IOException {
        if (actualizar) servicio.actualizarTaller(ComponentesUI.texto(codigo), ComponentesUI.texto(titulo),
                ComponentesUI.texto(descripcion), ComponentesUI.fechaHora(inicio), ComponentesUI.fechaHora(fin),
                ComponentesUI.entero(cupo, "Cupo"), ComponentesUI.texto(tema),
                ComponentesUI.texto(docente), ComponentesUI.texto(expositor));
        else servicio.crearTaller(ComponentesUI.texto(codigo), ComponentesUI.texto(titulo),
                ComponentesUI.texto(descripcion), ComponentesUI.fechaHora(inicio), ComponentesUI.fechaHora(fin),
                ComponentesUI.entero(cupo, "Cupo"), ComponentesUI.texto(tema),
                ComponentesUI.texto(docente), ComponentesUI.texto(expositor));
    }

    private void mostrar(List<Taller> datos) {
        ComponentesUI.limpiar(modelo);
        for (Taller t : datos) modelo.addRow(new Object[]{t.codigo(), t.titulo(), t.descripcion(),
                ComponentesUI.mostrar(t.horario().inicio()), ComponentesUI.mostrar(t.horario().fin()),
                t.cupo(), t.temaCodigo(), t.docenteCodigo(), t.expositorCodigo()});
    }
}
