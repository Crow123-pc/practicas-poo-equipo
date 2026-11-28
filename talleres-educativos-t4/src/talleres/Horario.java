package talleres;

import java.time.LocalDateTime;

/** Parte sin identidad propia del taller: existe mientras exista ese taller. */
public record Horario(LocalDateTime inicio, LocalDateTime fin) {
    public Horario { Validador.horario(inicio, fin); }
}
