package talleres;

import java.util.LinkedHashMap;
import java.util.Map;

/** Estado temporal: se guarda completo antes de sustituir el estado activo. */
final class EstadoDatos {
    final Map<String, Participante> participantes = new LinkedHashMap<>();
    final Map<String, Docente> docentes = new LinkedHashMap<>();
    final Map<String, Expositor> expositores = new LinkedHashMap<>();
    final Map<String, Tema> temas = new LinkedHashMap<>();
    final Map<String, Taller> talleres = new LinkedHashMap<>();
    final Map<String, Inscripcion> inscripciones = new LinkedHashMap<>();

    final Map<String, Agenda> agendas = new LinkedHashMap<>();
    final Map<String, Material> materiales = new LinkedHashMap<>();
    final Map<String, Pregunta> preguntas = new LinkedHashMap<>();
    final Map<String, PreguntaTaller> preguntasTaller = new LinkedHashMap<>();
    final Map<String, Respuesta> respuestas = new LinkedHashMap<>();
    final Map<String, Satisfaccion> satisfacciones = new LinkedHashMap<>();

    EstadoDatos copia() {
        EstadoDatos nuevo = new EstadoDatos();
        nuevo.participantes.putAll(participantes);
        nuevo.docentes.putAll(docentes);
        nuevo.expositores.putAll(expositores);
        nuevo.temas.putAll(temas);
        nuevo.talleres.putAll(talleres);
        nuevo.inscripciones.putAll(inscripciones);
        nuevo.agendas.putAll(agendas);
        nuevo.materiales.putAll(materiales);
        nuevo.preguntas.putAll(preguntas);
        nuevo.preguntasTaller.putAll(preguntasTaller);
        nuevo.respuestas.putAll(respuestas);
        nuevo.satisfacciones.putAll(satisfacciones);
        return nuevo;
    }

    static String clavePregunta(String taller, String pregunta) { return taller + ":" + pregunta; }
    static String claveRespuesta(String taller, String participante, String pregunta) {
        return taller + ":" + participante + ":" + pregunta;
    }

    static String claveInscripcion(String taller, String participante) {
        return taller + ":" + participante;
    }
}
