package talleres;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Consumer;

/** Casos de uso y reglas de negocio. Ninguna ventana modifica directamente las colecciones. */
public final class ServicioTalleres {
    private final RepositorioJdbc repositorio;
    private EstadoDatos estado;

    public ServicioTalleres(Path archivo) throws IOException {
        repositorio = new RepositorioJdbc(archivo);
        estado = repositorio.cargar();
        try { validarEstado(estado); }
        catch (IllegalArgumentException error) {
            throw new IOException("Archivo de datos incoherente: " + error.getMessage(), error);
        }
    }

    /** Si la escritura falla, el estado en memoria conserva sus datos anteriores. */
    private void cambiar(Consumer<EstadoDatos> accion) throws IOException {
        EstadoDatos nuevo = estado.copia();
        accion.accept(nuevo);
        validarEstado(nuevo);
        repositorio.guardar(nuevo);
        estado = nuevo;
    }

    private static void validarDniDisponible(EstadoDatos e, Persona persona, String tipo) {
        for (Participante p : e.participantes.values())
            if (p.dni().equals(persona.dni()) && !(tipo.equals("P") && p.codigo().equals(persona.codigo())))
                throw new IllegalArgumentException("DNI ya registrado: " + persona.dni());
        for (Docente d : e.docentes.values())
            if (d.dni().equals(persona.dni()) && !(tipo.equals("D") && d.codigo().equals(persona.codigo())))
                throw new IllegalArgumentException("DNI ya registrado: " + persona.dni());
        for (Expositor x : e.expositores.values())
            if (x.dni().equals(persona.dni()) && !(tipo.equals("E") && x.codigo().equals(persona.codigo())))
                throw new IllegalArgumentException("DNI ya registrado: " + persona.dni());
    }

    private static boolean seCruzan(Horario a, Horario b) {
        return a.inicio().isBefore(b.fin()) && b.inicio().isBefore(a.fin());
    }

    private static void validarEstado(EstadoDatos e) {
        Set<String> documentos = new HashSet<>();
        for (Participante p : e.participantes.values())
            if (!documentos.add(p.dni())) throw new IllegalArgumentException("DNI duplicado: " + p.dni());
        for (Docente d : e.docentes.values())
            if (!documentos.add(d.dni())) throw new IllegalArgumentException("DNI duplicado: " + d.dni());
        for (Expositor x : e.expositores.values())
            if (!documentos.add(x.dni())) throw new IllegalArgumentException("DNI duplicado: " + x.dni());
        for (Taller t : e.talleres.values()) {
            if (!e.temas.containsKey(t.temaCodigo())) throw new IllegalArgumentException("Tema inexistente en " + t.codigo());
            if (!e.docentes.containsKey(t.docenteCodigo())) throw new IllegalArgumentException("Docente inexistente en " + t.codigo());
            if (!e.expositores.containsKey(t.expositorCodigo())) throw new IllegalArgumentException("Expositor inexistente en " + t.codigo());
            long inscritos = e.inscripciones.values().stream().filter(i -> i.tallerCodigo().equals(t.codigo())).count();
            if (inscritos > t.cupo()) throw new IllegalArgumentException("Cupo insuficiente en " + t.codigo());
            for (Taller otro : e.talleres.values())
                if (t.codigo().compareTo(otro.codigo()) < 0 && t.expositorCodigo().equals(otro.expositorCodigo())
                        && seCruzan(t.horario(), otro.horario()))
                    throw new IllegalArgumentException("El expositor tiene horarios cruzados: " + t.codigo() + " y " + otro.codigo());
        }
        for (Inscripcion i : e.inscripciones.values()) {
            if (!e.talleres.containsKey(i.tallerCodigo()) || !e.participantes.containsKey(i.participanteCodigo()))
                throw new IllegalArgumentException("Inscripción con referencia inexistente");
        }
        validarActividades(e);
    }

    private static void validarActividades(EstadoDatos e) {
        for (Agenda a : e.agendas.values())
            if (!e.talleres.containsKey(a.tallerCodigo())) throw new IllegalArgumentException("Agenda sin taller");
        for (Material m : e.materiales.values())
            if (!e.talleres.containsKey(m.tallerCodigo())) throw new IllegalArgumentException("Material sin taller");
        for (PreguntaTaller v : e.preguntasTaller.values())
            if (!e.talleres.containsKey(v.tallerCodigo()) || !e.preguntas.containsKey(v.preguntaCodigo()))
                throw new IllegalArgumentException("Asignación de pregunta con referencia inexistente");
        for (Respuesta r : e.respuestas.values()) {
            if (!e.inscripciones.containsKey(EstadoDatos.claveInscripcion(r.tallerCodigo(), r.participanteCodigo())))
                throw new IllegalArgumentException("Respuesta sin inscripción");
            if (!e.preguntasTaller.containsKey(EstadoDatos.clavePregunta(r.tallerCodigo(), r.preguntaCodigo())))
                throw new IllegalArgumentException("Respuesta sin pregunta asignada");
        }
        for (Satisfaccion v : e.satisfacciones.values()) {
            Inscripcion i = e.inscripciones.get(EstadoDatos.claveInscripcion(v.tallerCodigo(), v.participanteCodigo()));
            if (i == null || i.asistencia() != Inscripcion.Asistencia.PRESENTE)
                throw new IllegalArgumentException("La satisfacción requiere una inscripción PRESENTE");
        }
    }

    // Participantes: nombres iguales son válidos; código y DNI identifican a cada persona.
    public void registrarParticipante(String codigo, String nombre, String apellido, String dni,
                                     int edad, String grado) throws IOException {
        registrarParticipante(codigo, nombre, apellido, dni, edad, grado, "");
    }
    public void registrarParticipante(String codigo, String nombre, String apellido, String dni,
                                     int edad, String grado, String telefono) throws IOException {
        Participante p = new Participante(codigo, nombre, apellido, dni, edad, grado, telefono);
        cambiar(e -> {
            if (e.participantes.containsKey(p.codigo())) throw new IllegalArgumentException("Código de participante duplicado");
            validarDniDisponible(e, p, "P");
            e.participantes.put(p.codigo(), p);
        });
    }
    public List<Participante> listarParticipantes() { return List.copyOf(estado.participantes.values()); }
    public Participante buscarParticipante(String codigo) {
        Participante p = estado.participantes.get(Validador.codigo(codigo));
        if (p == null) throw new IllegalArgumentException("Participante no encontrado");
        return p;
    }
    public void actualizarParticipante(String codigo, String nombre, String apellido, String dni,
                                      int edad, String grado) throws IOException {
        actualizarParticipante(codigo, nombre, apellido, dni, edad, grado, buscarParticipante(codigo).telefono());
    }
    public void actualizarParticipante(String codigo, String nombre, String apellido, String dni,
                                      int edad, String grado, String telefono) throws IOException {
        Participante anterior = buscarParticipante(codigo);
        Participante p = new Participante(anterior.codigo(), nombre, apellido, dni, edad, grado, telefono);
        cambiar(e -> {
            validarDniDisponible(e, p, "P");
            e.participantes.put(p.codigo(), p);
        });
    }
    public void eliminarParticipante(String codigo) throws IOException {
        String id = buscarParticipante(codigo).codigo();
        cambiar(e -> {
            if (e.inscripciones.values().stream().anyMatch(i -> i.participanteCodigo().equals(id)))
                throw new IllegalArgumentException("Cancele sus inscripciones antes de eliminar");
            e.participantes.remove(id);
        });
    }
    public List<Participante> filtrarParticipantesPorGrado(String grado) throws IOException {
        String valor = Validador.texto(grado, "Grado", 60);
        return repositorio.participantesPorGrado(valor);
    }
    public List<Participante> participantesOrdenadosPorNombre() {
        Collator orden = Collator.getInstance(Locale.forLanguageTag("es-PE"));
        orden.setStrength(Collator.PRIMARY);
        return estado.participantes.values().stream().sorted((a, b) -> {
            int c = orden.compare(a.apellido(), b.apellido());
            if (c == 0) c = orden.compare(a.nombre(), b.nombre());
            return c == 0 ? a.codigo().compareTo(b.codigo()) : c;
        }).toList();
    }

    // Catálogos: cada taller referencia un tema, un docente y un expositor existentes.
    public void registrarTema(String codigo, String nombre, String descripcion) throws IOException {
        Tema t = new Tema(codigo, nombre, descripcion);
        cambiar(e -> {
            if (e.temas.containsKey(t.codigo())) throw new IllegalArgumentException("Código de tema duplicado");
            if (e.temas.values().stream().anyMatch(x -> x.nombre().equalsIgnoreCase(t.nombre())))
                throw new IllegalArgumentException("Nombre de tema ya registrado");
            e.temas.put(t.codigo(), t);
        });
    }
    public List<Tema> listarTemas() { return List.copyOf(estado.temas.values()); }
    public void registrarDocente(String codigo, String nombre, String apellido, String dni, String area) throws IOException {
        Docente d = new Docente(codigo, nombre, apellido, dni, area);
        cambiar(e -> {
            if (e.docentes.containsKey(d.codigo())) throw new IllegalArgumentException("Código de docente duplicado");
            validarDniDisponible(e, d, "D");
            e.docentes.put(d.codigo(), d);
        });
    }
    public List<Docente> listarDocentes() { return List.copyOf(estado.docentes.values()); }
    public void registrarExpositor(String codigo, String nombre, String apellido, String dni, String especialidad) throws IOException {
        Expositor x = new Expositor(codigo, nombre, apellido, dni, especialidad);
        cambiar(e -> {
            if (e.expositores.containsKey(x.codigo())) throw new IllegalArgumentException("Código de expositor duplicado");
            validarDniDisponible(e, x, "E");
            e.expositores.put(x.codigo(), x);
        });
    }
    public List<Expositor> listarExpositores() { return List.copyOf(estado.expositores.values()); }

    // Talleres: el título puede repetirse en ediciones con código y horario propios.
    public void crearTaller(String codigo, String titulo, String descripcion, LocalDateTime inicio,
                            LocalDateTime fin, int cupo, String tema, String docente, String expositor) throws IOException {
        Taller t = new Taller(codigo, titulo, descripcion, inicio, fin, cupo, tema, docente, expositor);
        cambiar(e -> {
            if (e.talleres.containsKey(t.codigo())) throw new IllegalArgumentException("Código de taller duplicado");
            e.talleres.put(t.codigo(), t);
        });
    }
    public List<Taller> listarTalleres() { return List.copyOf(estado.talleres.values()); }
    public Taller buscarTaller(String codigo) {
        Taller t = estado.talleres.get(Validador.codigo(codigo));
        if (t == null) throw new IllegalArgumentException("Taller no encontrado");
        return t;
    }
    public void actualizarTaller(String codigo, String titulo, String descripcion, LocalDateTime inicio,
                                 LocalDateTime fin, int cupo, String tema, String docente, String expositor) throws IOException {
        String id = buscarTaller(codigo).codigo();
        Taller t = new Taller(id, titulo, descripcion, inicio, fin, cupo, tema, docente, expositor);
        cambiar(e -> e.talleres.put(id, t));
    }
    public void eliminarTaller(String codigo) throws IOException {
        String id = buscarTaller(codigo).codigo();
        cambiar(e -> {
            if (e.inscripciones.values().stream().anyMatch(i -> i.tallerCodigo().equals(id)))
                throw new IllegalArgumentException("Cancele las inscripciones antes de eliminar el taller");
            e.agendas.values().removeIf(a -> a.tallerCodigo().equals(id));
            e.materiales.values().removeIf(m -> m.tallerCodigo().equals(id));
            e.preguntasTaller.values().removeIf(v -> v.tallerCodigo().equals(id));
            e.talleres.remove(id);
        });
    }
    public void asignarExpositor(String taller, String expositor) throws IOException {
        Taller t = buscarTaller(taller);
        actualizarTaller(t.codigo(), t.titulo(), t.descripcion(), t.horario().inicio(), t.horario().fin(),
                t.cupo(), t.temaCodigo(), t.docenteCodigo(), expositor);
    }
    public List<Taller> filtrarTalleresPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        Validador.horario(desde, hasta);
        return estado.talleres.values().stream().filter(t ->
                !t.horario().inicio().isBefore(desde) && !t.horario().inicio().isAfter(hasta)).toList();
    }
    public int cuposDisponibles(String codigo) {
        Taller t = buscarTaller(codigo);
        return t.cupo() - listarInscritos(t.codigo()).size();
    }

    // Inscripción: la asistencia y la nota pertenecen a cada participación en un taller.
    public void inscribir(String taller, String participante) throws IOException {
        String t = buscarTaller(taller).codigo(), p = buscarParticipante(participante).codigo();
        cambiar(e -> {
            String clave = EstadoDatos.claveInscripcion(t, p);
            if (e.inscripciones.containsKey(clave)) throw new IllegalArgumentException("Inscripción duplicada");
            if (cuposDisponibles(t) == 0) throw new IllegalArgumentException("Taller sin cupos disponibles");
            e.inscripciones.put(clave, new Inscripcion(t, p, Inscripcion.Asistencia.PENDIENTE, null));
        });
    }
    public List<Inscripcion> listarInscritos(String taller) {
        String id = buscarTaller(taller).codigo();
        return estado.inscripciones.values().stream().filter(i -> i.tallerCodigo().equals(id)).toList();
    }
    /** Consulta relacional usada por el botón Consultar con SQL de la interfaz. */
    public List<RepositorioJdbc.ResultadoTaller> consultarResultadosSql(String taller) throws IOException {
        return repositorio.resultadosTaller(buscarTaller(taller).codigo());
    }
    private Inscripcion buscarInscripcion(String taller, String participante) {
        String clave = EstadoDatos.claveInscripcion(Validador.codigo(taller), Validador.codigo(participante));
        Inscripcion i = estado.inscripciones.get(clave);
        if (i == null) throw new IllegalArgumentException("Inscripción no encontrada");
        return i;
    }
    public void cancelarInscripcion(String taller, String participante) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        cambiar(e -> {
            String clave = EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo());
            e.respuestas.values().removeIf(r -> r.tallerCodigo().equals(i.tallerCodigo()) && r.participanteCodigo().equals(i.participanteCodigo()));
            e.satisfacciones.remove(clave);
            e.inscripciones.remove(clave);
        });
    }
    public void registrarAsistencia(String taller, String participante, Inscripcion.Asistencia asistencia) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        Inscripcion cambio = new Inscripcion(i.tallerCodigo(), i.participanteCodigo(), asistencia, i.nota());
        cambiar(e -> e.inscripciones.put(EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo()), cambio));
    }
    public void registrarEvaluacion(String taller, String participante, int nota) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        Inscripcion cambio = new Inscripcion(i.tallerCodigo(), i.participanteCodigo(), i.asistencia(), nota);
        cambiar(e -> e.inscripciones.put(EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo()), cambio));
    }
    public void quitarEvaluacion(String taller, String participante) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        Inscripcion sinNota = new Inscripcion(i.tallerCodigo(), i.participanteCodigo(), i.asistencia(), null);
        cambiar(e -> e.inscripciones.put(EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo()), sinNota));
    }
    public record Historial(Taller taller, Inscripcion.Asistencia asistencia, Integer nota) { }
    public List<Historial> historialParticipante(String codigo) {
        String id = buscarParticipante(codigo).codigo();
        return estado.inscripciones.values().stream().filter(i -> i.participanteCodigo().equals(id))
                .map(i -> new Historial(estado.talleres.get(i.tallerCodigo()), i.asistencia(), i.nota())).toList();
    }
    public record ResumenAsistencia(int presentes, int ausentes, int pendientes) { }
    public ResumenAsistencia resumenAsistencia(String codigo) {
        int presentes = 0, ausentes = 0, pendientes = 0;
        for (Inscripcion i : listarInscritos(codigo)) {
            switch (i.asistencia()) {
                case PRESENTE -> presentes++;
                case AUSENTE -> ausentes++;
                case PENDIENTE -> pendientes++;
            }
        }
        return new ResumenAsistencia(presentes, ausentes, pendientes);
    }
    public OptionalDouble promedioEvaluacion(String codigo) {
        return listarInscritos(codigo).stream().filter(i -> i.nota() != null).mapToInt(Inscripcion::nota).average();
    }

    // Actividades: agenda y materiales pertenecen a una edición de taller.
    public void registrarAgenda(String taller, List<String> actividades) throws IOException {
        String id = buscarTaller(taller).codigo();
        if (actividades == null || actividades.isEmpty()) throw new IllegalArgumentException("Ingrese al menos un punto de agenda");
        List<Agenda> puntos = new ArrayList<>();
        for (int n = 0; n < actividades.size(); n++) puntos.add(new Agenda(id, n + 1, actividades.get(n)));
        cambiar(e -> {
            e.agendas.values().removeIf(a -> a.tallerCodigo().equals(id));
            for (Agenda a : puntos) e.agendas.put(id + ":" + a.orden(), a);
        });
    }
    public List<Agenda> consultarAgenda(String taller) {
        String id = buscarTaller(taller).codigo();
        return estado.agendas.values().stream().filter(a -> a.tallerCodigo().equals(id))
                .sorted(java.util.Comparator.comparingInt(Agenda::orden)).toList();
    }
    public void registrarMaterial(String codigo, String taller, String nombre, String recurso) throws IOException {
        Material m = new Material(codigo, buscarTaller(taller).codigo(), nombre, recurso);
        cambiar(e -> {
            if (e.materiales.containsKey(m.codigo())) throw new IllegalArgumentException("Código de material duplicado");
            e.materiales.put(m.codigo(), m);
        });
    }
    public List<Material> consultarMateriales(String taller) {
        String id = buscarTaller(taller).codigo();
        return estado.materiales.values().stream().filter(m -> m.tallerCodigo().equals(id)).toList();
    }
    public void crearPregunta(String codigo, String enunciado, String a, String b, String c, int correcta) throws IOException {
        Pregunta p = new Pregunta(codigo, enunciado, a, b, c, correcta);
        cambiar(e -> {
            if (e.preguntas.containsKey(p.codigo())) throw new IllegalArgumentException("Código de pregunta duplicado");
            e.preguntas.put(p.codigo(), p);
        });
    }
    public Pregunta buscarPregunta(String codigo) {
        Pregunta p = estado.preguntas.get(Validador.codigo(codigo));
        if (p == null) throw new IllegalArgumentException("Pregunta no encontrada");
        return p;
    }
    public List<Pregunta> listarPreguntas() { return List.copyOf(estado.preguntas.values()); }
    public void editarPregunta(String codigo, String enunciado, String a, String b, String c, int correcta) throws IOException {
        String id = buscarPregunta(codigo).codigo();
        Pregunta p = new Pregunta(id, enunciado, a, b, c, correcta);
        cambiar(e -> {
            if (e.respuestas.values().stream().anyMatch(r -> r.preguntaCodigo().equals(id)))
                throw new IllegalArgumentException("No se puede editar una pregunta que ya tiene respuestas");
            e.preguntas.put(id, p);
        });
    }
    public void asociarPregunta(String taller, String pregunta) throws IOException {
        PreguntaTaller v = new PreguntaTaller(buscarTaller(taller).codigo(), buscarPregunta(pregunta).codigo());
        cambiar(e -> {
            String clave = EstadoDatos.clavePregunta(v.tallerCodigo(), v.preguntaCodigo());
            if (e.preguntasTaller.containsKey(clave)) throw new IllegalArgumentException("Pregunta ya asignada al taller");
            e.preguntasTaller.put(clave, v);
        });
    }
    public List<Pregunta> preguntasDelTaller(String taller) {
        String id = buscarTaller(taller).codigo();
        return estado.preguntasTaller.values().stream().filter(v -> v.tallerCodigo().equals(id))
                .map(v -> estado.preguntas.get(v.preguntaCodigo())).toList();
    }
    public void registrarRespuesta(String taller, String participante, String pregunta, int alternativa) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        Pregunta p = buscarPregunta(pregunta);
        Respuesta r = new Respuesta(i.tallerCodigo(), i.participanteCodigo(), p.codigo(), alternativa);
        cambiar(e -> {
            if (!e.preguntasTaller.containsKey(EstadoDatos.clavePregunta(r.tallerCodigo(), r.preguntaCodigo())))
                throw new IllegalArgumentException("La pregunta no está asignada al taller");
            e.respuestas.put(EstadoDatos.claveRespuesta(r.tallerCodigo(), r.participanteCodigo(), r.preguntaCodigo()), r);
        });
    }
    public List<Respuesta> consultarRespuestas(String taller, String participante) {
        Inscripcion i = buscarInscripcion(taller, participante);
        return estado.respuestas.values().stream().filter(r -> r.tallerCodigo().equals(i.tallerCodigo())
                && r.participanteCodigo().equals(i.participanteCodigo())).toList();
    }
    public record Autoevaluacion(int aciertos, int total, double nota) { }
    public Autoevaluacion calcularAutoevaluacion(String taller, String participante) {
        Inscripcion i = buscarInscripcion(taller, participante);
        List<Pregunta> preguntas = preguntasDelTaller(i.tallerCodigo());
        if (preguntas.isEmpty()) throw new IllegalArgumentException("El taller no tiene preguntas asignadas");
        int aciertos = 0;
        List<String> faltantes = new ArrayList<>();
        for (Pregunta p : preguntas) {
            Respuesta r = estado.respuestas.get(EstadoDatos.claveRespuesta(i.tallerCodigo(), i.participanteCodigo(), p.codigo()));
            if (r == null) faltantes.add(p.codigo());
            else if (r.alternativa() == p.correcta()) aciertos++;
        }
        if (!faltantes.isEmpty()) throw new IllegalArgumentException("Faltan respuestas: " + String.join(", ", faltantes));
        return new Autoevaluacion(aciertos, preguntas.size(), Math.round(2000.0 * aciertos / preguntas.size()) / 100.0);
    }
    public void registrarSatisfaccion(String taller, String participante, int puntuacion, String comentario) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        if (i.asistencia() != Inscripcion.Asistencia.PRESENTE)
            throw new IllegalArgumentException("La satisfacción requiere asistencia PRESENTE");
        Satisfaccion v = new Satisfaccion(i.tallerCodigo(), i.participanteCodigo(), puntuacion, comentario);
        cambiar(e -> e.satisfacciones.put(EstadoDatos.claveInscripcion(v.tallerCodigo(), v.participanteCodigo()), v));
    }
    public void quitarSatisfaccion(String taller, String participante) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        String clave = EstadoDatos.claveInscripcion(i.tallerCodigo(), i.participanteCodigo());
        if (!estado.satisfacciones.containsKey(clave)) throw new IllegalArgumentException("No hay valoración registrada para esta inscripción");
        cambiar(e -> e.satisfacciones.remove(clave));
    }
    public record ResumenSatisfaccion(int respuestas, double promedio) { }
    public ResumenSatisfaccion consultarSatisfaccion(String taller) {
        String id = buscarTaller(taller).codigo();
        List<Satisfaccion> datos = estado.satisfacciones.values().stream().filter(v -> v.tallerCodigo().equals(id)).toList();
        if (datos.isEmpty()) throw new IllegalArgumentException("Sin respuestas de satisfacción");
        return new ResumenSatisfaccion(datos.size(), datos.stream().mapToInt(Satisfaccion::puntuacion).average().orElseThrow());
    }
    public Path generarConstancia(String taller, String participante, Path destino) throws IOException {
        Inscripcion i = buscarInscripcion(taller, participante);
        if (i.asistencia() != Inscripcion.Asistencia.PRESENTE)
            throw new IllegalArgumentException("La constancia requiere asistencia PRESENTE");
        Taller t = buscarTaller(i.tallerCodigo());
        Participante p = buscarParticipante(i.participanteCodigo());
        Path salida = destinoDocumento(destino);
        ArchivoCsv.guardar(salida, List.of("CONSTANCIA DE PARTICIPACIÓN", "Documento generado por un prototipo académico",
                "Participante: " + p.nombreCompleto(), "Código: " + p.codigo(),
                "Taller: " + t.titulo() + " (" + t.codigo() + ")", "Descripción: " + t.descripcion(),
                "Inicio: " + t.horario().inicio(), "Fin: " + t.horario().fin(),
                "Estado registrado: PRESENTE", "Fecha de emisión: " + java.time.LocalDate.now()));
        return salida;
    }

    // Archivos: importación completa o ninguna; exportación a una ruta distinta de los datos.
    public int importarParticipantes(Path ruta) throws IOException {
        List<String> filas = ArchivoCsv.leer(ruta);
        if (filas.isEmpty()) throw new IllegalArgumentException("Archivo de importación vacío");
        List<String> cabecera = ArchivoCsv.separar(filas.get(0));
        boolean conTelefono = cabecera.equals(List.of("codigo", "nombre", "apellido", "dni", "edad", "grado", "telefono"));
        if (!conTelefono && !cabecera.equals(List.of("codigo", "nombre", "apellido", "dni", "edad", "grado")))
            throw new IllegalArgumentException("Cabecera esperada: codigo;nombre;apellido;dni;edad;grado, con telefono como última columna opcional");
        if (filas.size() == 1) throw new IllegalArgumentException("Archivo de importación vacío");
        EstadoDatos nuevo = estado.copia();
        for (int n = 1; n < filas.size(); n++) {
            try {
                List<String> c = ArchivoCsv.separar(filas.get(n));
                if (c.size() != cabecera.size()) throw new IllegalArgumentException("El número de columnas no coincide con la cabecera");
                Participante p = new Participante(c.get(0), c.get(1), c.get(2), c.get(3),
                        Integer.parseInt(c.get(4)), c.get(5), conTelefono ? c.get(6) : "");
                if (nuevo.participantes.containsKey(p.codigo())) throw new IllegalArgumentException("Código duplicado");
                validarDniDisponible(nuevo, p, "P");
                nuevo.participantes.put(p.codigo(), p);
            } catch (RuntimeException | IOException error) {
                throw new IllegalArgumentException("Línea " + (n + 1) + ": " + error.getMessage(), error);
            }
        }
        validarEstado(nuevo);
        repositorio.guardar(nuevo);
        estado = nuevo;
        return filas.size() - 1;
    }
    public Path exportarReporte(String codigo, Path destino) throws IOException {
        Taller t = buscarTaller(codigo);
        Path salida = destinoDocumento(destino);
        List<String> filas = new ArrayList<>();
        filas.add(ArchivoCsv.linea("taller", "titulo", "tema", "inicio", "fin", "codigo_participante",
                "nombre", "apellido", "asistencia", "nota"));
        Tema tema = estado.temas.get(t.temaCodigo());
        for (Inscripcion i : listarInscritos(t.codigo())) {
            Participante p = buscarParticipante(i.participanteCodigo());
            filas.add(ArchivoCsv.linea(t.codigo(), seguro(t.titulo()), seguro(tema.nombre()),
                    t.horario().inicio().toString(), t.horario().fin().toString(), p.codigo(),
                    seguro(p.nombre()), seguro(p.apellido()), i.asistencia().name(),
                    i.nota() == null ? "" : "" + i.nota()));
        }
        ArchivoCsv.guardar(salida, filas);
        return salida;
    }
    private static String seguro(String valor) {
        return "=+-@".indexOf(valor.charAt(0)) >= 0 ? "'" + valor : valor;
    }

    /** Un documento exportado nunca debe reemplazar la base ni su configuración de acceso. */
    private Path destinoDocumento(Path destino) throws IOException {
        if (destino == null) throw new IllegalArgumentException("Seleccione una ruta de destino");
        Path salida = destino.toAbsolutePath().normalize();
        Path base = repositorio.archivo().toAbsolutePath().normalize();
        List<Path> protegidos = List.of(base, Path.of(base + ".mv.db"), Path.of(base + ".trace.db"),
                Path.of(base + ".lock.db"), Path.of(base + ".temp.db"), base.resolveSibling("acceso.txt"));
        for (Path protegido : protegidos) {
            if (salida.equals(protegido) || Files.exists(salida) && Files.exists(protegido)
                    && Files.isSameFile(salida, protegido))
                throw new IllegalArgumentException("El documento debe guardarse fuera de los archivos del sistema");
        }
        return salida;
    }
}
