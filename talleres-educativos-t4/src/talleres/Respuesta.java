package talleres;

/** Respuesta de una inscripción a una pregunta asignada al taller. */
public record Respuesta(String tallerCodigo, String participanteCodigo, String preguntaCodigo, int alternativa) {
    public Respuesta {
        tallerCodigo = Validador.codigo(tallerCodigo);
        participanteCodigo = Validador.codigo(participanteCodigo);
        preguntaCodigo = Validador.codigo(preguntaCodigo);
        if (alternativa < 1 || alternativa > 3) throw new IllegalArgumentException("Respuesta: use 1, 2 o 3");
    }
}
