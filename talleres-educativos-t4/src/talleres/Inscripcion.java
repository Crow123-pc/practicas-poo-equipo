package talleres;

/** La asistencia es el estado de esta relación, no una persona ni un taller. */
public record Inscripcion(String tallerCodigo, String participanteCodigo, Asistencia asistencia, Integer nota) {
    public enum Asistencia { PENDIENTE, PRESENTE, AUSENTE }

    public Inscripcion {
        tallerCodigo = Validador.codigo(tallerCodigo);
        participanteCodigo = Validador.codigo(participanteCodigo);
        if (asistencia == null) throw new IllegalArgumentException("Asistencia obligatoria");
        if (nota != null) {
            nota = Validador.nota(nota);
            if (asistencia != Asistencia.PRESENTE)
                throw new IllegalArgumentException("La nota requiere asistencia PRESENTE");
        }
    }
}
