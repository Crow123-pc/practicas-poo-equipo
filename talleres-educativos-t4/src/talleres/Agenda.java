package talleres;

/** Un punto ordenado de las actividades de una edición de taller. */
public record Agenda(String tallerCodigo, int orden, String actividad) {
    public Agenda {
        tallerCodigo = Validador.codigo(tallerCodigo);
        if (orden < 1 || orden > 100) throw new IllegalArgumentException("Orden de agenda fuera de rango (1 a 100)");
        actividad = Validador.texto(actividad, "Actividad", 500);
    }
}
