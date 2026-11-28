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

    EstadoDatos copia() {
        EstadoDatos nuevo = new EstadoDatos();
        nuevo.participantes.putAll(participantes);
        nuevo.docentes.putAll(docentes);
        nuevo.expositores.putAll(expositores);
        nuevo.temas.putAll(temas);
        nuevo.talleres.putAll(talleres);
        nuevo.inscripciones.putAll(inscripciones);
        return nuevo;
    }

    static String claveInscripcion(String taller, String participante) {
        return taller + ":" + participante;
    }
}
