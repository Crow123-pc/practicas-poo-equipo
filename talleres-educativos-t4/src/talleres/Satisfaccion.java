package talleres;

/** Valoración de una inscripción presente, en escala de 1 a 5. */
public record Satisfaccion(String tallerCodigo, String participanteCodigo, int puntuacion, String comentario) {
    public Satisfaccion {
        tallerCodigo = Validador.codigo(tallerCodigo);
        participanteCodigo = Validador.codigo(participanteCodigo);
        if (puntuacion < 1 || puntuacion > 5) throw new IllegalArgumentException("Satisfacción fuera de rango (1 a 5)");
        comentario = comentario == null || comentario.isBlank() ? "Sin comentario" : Validador.texto(comentario, "Comentario", 500);
    }
}
