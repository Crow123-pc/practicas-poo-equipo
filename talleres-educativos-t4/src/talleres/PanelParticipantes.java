package talleres;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Campos, botones y tabla de participantes. */
final class PanelParticipantes extends JPanel {
    private final ServicioTalleres servicio;
    private final DefaultTableModel modelo = ComponentesUI.modelo("Código", "Nombre", "Apellido", "DNI", "Edad", "Grado", "Teléfono");
    private final JTextField codigo = ComponentesUI.campo("participante.codigo", "");
    private final JTextField nombre = ComponentesUI.campo("participante.nombre", "");
    private final JTextField apellido = ComponentesUI.campo("participante.apellido", "");
    private final JTextField dni = ComponentesUI.campo("participante.dni", "");
    private final JTextField edad = ComponentesUI.campo("participante.edad", "");
    private final JTextField grado = ComponentesUI.campo("participante.grado", "");
    private final JTextField telefono = ComponentesUI.campo("participante.telefono", "");

    PanelParticipantes(ServicioTalleres servicio, AccionesUI acciones) {
        super(new BorderLayout());
        this.servicio = servicio;
        telefono.setToolTipText("Opcional. Ingrese 9 dígitos; también se admite el prefijo +51.");
        JTable tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (evento.getValueIsAdjusting() || tabla.getSelectedRow() < 0) return;
            int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
            codigo.setText((String) modelo.getValueAt(fila, 0));
            nombre.setText((String) modelo.getValueAt(fila, 1));
            apellido.setText((String) modelo.getValueAt(fila, 2));
            dni.setText((String) modelo.getValueAt(fila, 3));
            edad.setText("" + modelo.getValueAt(fila, 4));
            grado.setText((String) modelo.getValueAt(fila, 5));
            telefono.setText((String) modelo.getValueAt(fila, 6));
        });
        JPanel botones = ComponentesUI.acciones();
        acciones.boton(botones, "Registrar", () -> {
            servicio.registrarParticipante(ComponentesUI.texto(codigo), ComponentesUI.texto(nombre),
                    ComponentesUI.texto(apellido), ComponentesUI.texto(dni),
                    ComponentesUI.entero(edad, "Edad"), ComponentesUI.texto(grado), ComponentesUI.texto(telefono));
            mostrar(servicio.listarParticipantes());
        });
        acciones.boton(botones, "Listar", () -> mostrar(servicio.listarParticipantes()));
        acciones.boton(botones, "Buscar", () -> mostrar(List.of(servicio.buscarParticipante(ComponentesUI.texto(codigo)))));
        acciones.boton(botones, "Actualizar", () -> {
            servicio.actualizarParticipante(ComponentesUI.texto(codigo), ComponentesUI.texto(nombre),
                    ComponentesUI.texto(apellido), ComponentesUI.texto(dni),
                    ComponentesUI.entero(edad, "Edad"), ComponentesUI.texto(grado), ComponentesUI.texto(telefono));
            mostrar(servicio.listarParticipantes());
        });
        acciones.boton(botones, "Eliminar", () -> {
            ActividadesUI.confirmar(this, "¿Eliminar al participante " + ComponentesUI.texto(codigo) + "?",
                    "Confirmar eliminación de participante");
            servicio.eliminarParticipante(ComponentesUI.texto(codigo));
            mostrar(servicio.listarParticipantes());
        });
        acciones.boton(botones, "Filtrar por grado", () ->
                mostrar(servicio.filtrarParticipantesPorGrado(ComponentesUI.texto(grado))));
        acciones.boton(botones, "Ordenar por apellido", () -> mostrar(servicio.participantesOrdenadosPorNombre()));
        acciones.boton(botones, "Importar CSV", () -> {
            JFileChooser selector = new JFileChooser();
            if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) throw new AccionesUI.Cancelada();
            servicio.importarParticipantes(selector.getSelectedFile().toPath());
            mostrar(servicio.listarParticipantes());
        });
        mostrar(servicio.listarParticipantes());
        add(ComponentesUI.vista("Participantes", "El código y el DNI deben ser únicos; los nombres pueden coincidir.",
                ComponentesUI.formularioColumnas(4, "Código", codigo, "Nombre", nombre, "Apellido", apellido,
                        "DNI (8 dígitos)", dni, "Edad", edad, "Grado", grado,
                        "Teléfono (opcional)", telefono), botones, tabla));
    }

    private void mostrar(List<Participante> datos) {
        ComponentesUI.limpiar(modelo);
        for (Participante p : datos)
            modelo.addRow(new Object[]{p.codigo(), p.nombre(), p.apellido(), p.dni(), p.edad(), p.grado(), p.telefono()});
    }
}
