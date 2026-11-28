package talleres;

/** Asociación entre el banco de preguntas y una edición de taller. */
public record PreguntaTaller(String tallerCodigo, String preguntaCodigo) {
    public PreguntaTaller {
        tallerCodigo = Validador.codigo(tallerCodigo);
        preguntaCodigo = Validador.codigo(preguntaCodigo);
    }
}
