package talleres;

/** Pregunta de tres alternativas; la correcta se expresa como 1, 2 o 3. */
public record Pregunta(String codigo, String enunciado, String opcionA, String opcionB,
                       String opcionC, int correcta) {
    public Pregunta {
        codigo = Validador.codigo(codigo);
        enunciado = Validador.texto(enunciado, "Enunciado", 500);
        opcionA = Validador.texto(opcionA, "Alternativa A", 200);
        opcionB = Validador.texto(opcionB, "Alternativa B", 200);
        opcionC = Validador.texto(opcionC, "Alternativa C", 200);
        if (opcionA.equalsIgnoreCase(opcionB) || opcionA.equalsIgnoreCase(opcionC) || opcionB.equalsIgnoreCase(opcionC))
            throw new IllegalArgumentException("Las alternativas deben ser distintas");
        if (correcta < 1 || correcta > 3) throw new IllegalArgumentException("Alternativa correcta: use 1, 2 o 3");
    }
}
