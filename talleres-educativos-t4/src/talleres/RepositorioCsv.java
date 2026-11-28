package talleres;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Traduce el modelo a CSV UTF-8. No contiene reglas de interfaz. */
public final class RepositorioCsv {
    private static final String CABECERA = "tipo;codigo;dato1;dato2;dato3;dato4;dato5;dato6;dato7;dato8";
    private final Path archivo;

    public RepositorioCsv(Path archivo) { this.archivo = archivo.toAbsolutePath().normalize(); }
    public Path archivo() { return archivo; }

    public EstadoDatos cargar() throws IOException {
        EstadoDatos estado = new EstadoDatos();
        if (!Files.exists(archivo)) return estado;
        List<String> filas = ArchivoCsv.leer(archivo);
        if (filas.isEmpty() || !CABECERA.equals(filas.get(0)))
            throw new IOException("Formato de datos incorrecto; se conserva el archivo original");
        for (int n = 1; n < filas.size(); n++) {
            try {
                List<String> c = ArchivoCsv.separar(filas.get(n));
                if (c.size() != 10) throw new IllegalArgumentException("Se esperaban 10 columnas");
                switch (c.get(0)) {
                    case "P" -> {
                        Participante v = new Participante(c.get(1), c.get(2), c.get(3), c.get(4),
                                Integer.parseInt(c.get(5)), c.get(6));
                        agregar(estado.participantes, v.codigo(), v);
                    }
                    case "D" -> {
                        Docente v = new Docente(c.get(1), c.get(2), c.get(3), c.get(4), c.get(5));
                        agregar(estado.docentes, v.codigo(), v);
                    }
                    case "E" -> {
                        Expositor v = new Expositor(c.get(1), c.get(2), c.get(3), c.get(4), c.get(5));
                        agregar(estado.expositores, v.codigo(), v);
                    }
                    case "M" -> {
                        Tema v = new Tema(c.get(1), c.get(2), c.get(3));
                        agregar(estado.temas, v.codigo(), v);
                    }
                    case "T" -> {
                        Taller v = new Taller(c.get(1), c.get(2), c.get(3), LocalDateTime.parse(c.get(4)),
                                LocalDateTime.parse(c.get(5)), Integer.parseInt(c.get(6)), c.get(7), c.get(8), c.get(9));
                        agregar(estado.talleres, v.codigo(), v);
                    }
                    case "I" -> {
                        Inscripcion v = new Inscripcion(c.get(2), c.get(3),
                                Inscripcion.Asistencia.valueOf(c.get(4)),
                                c.get(5).isEmpty() ? null : Integer.valueOf(c.get(5)));
                        String clave = EstadoDatos.claveInscripcion(v.tallerCodigo(), v.participanteCodigo());
                        if (!c.get(1).equals(clave)) throw new IllegalArgumentException("Clave de inscripción incorrecta");
                        agregar(estado.inscripciones, clave, v);
                    }
                    default -> throw new IllegalArgumentException("Tipo de registro desconocido");
                }
            } catch (RuntimeException | IOException error) {
                throw new IOException("Datos inválidos en la línea " + (n + 1) + ": " + error.getMessage(), error);
            }
        }
        return estado;
    }

    private static <T> void agregar(Map<String, T> mapa, String codigo, T valor) {
        if (mapa.putIfAbsent(codigo, valor) != null)
            throw new IllegalArgumentException("Código duplicado en el archivo: " + codigo);
    }

    public void guardar(EstadoDatos e) throws IOException {
        List<String> filas = new ArrayList<>();
        filas.add(CABECERA);
        e.participantes.values().forEach(p -> filas.add(ArchivoCsv.linea("P", p.codigo(), p.nombre(),
                p.apellido(), p.dni(), "" + p.edad(), p.grado(), "", "", "")));
        e.docentes.values().forEach(d -> filas.add(ArchivoCsv.linea("D", d.codigo(), d.nombre(),
                d.apellido(), d.dni(), d.area(), "", "", "", "")));
        e.expositores.values().forEach(x -> filas.add(ArchivoCsv.linea("E", x.codigo(), x.nombre(),
                x.apellido(), x.dni(), x.especialidad(), "", "", "", "")));
        e.temas.values().forEach(t -> filas.add(ArchivoCsv.linea("M", t.codigo(), t.nombre(),
                t.descripcion(), "", "", "", "", "", "")));
        e.talleres.values().forEach(t -> filas.add(ArchivoCsv.linea("T", t.codigo(), t.titulo(),
                t.descripcion(), t.horario().inicio().toString(), t.horario().fin().toString(),
                "" + t.cupo(), t.temaCodigo(), t.docenteCodigo(), t.expositorCodigo())));
        e.inscripciones.values().forEach(i -> filas.add(ArchivoCsv.linea("I",
                EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo()),
                i.tallerCodigo(), i.participanteCodigo(), i.asistencia().name(),
                i.nota() == null ? "" : "" + i.nota(), "", "", "", "")));
        ArchivoCsv.guardar(archivo, filas);
    }
}
