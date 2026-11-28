package talleres;

/** Persona que presenta el contenido de un taller. */
public final class Expositor extends Persona {
    private final String especialidad;

    public Expositor(String codigo, String nombre, String apellido, String dni, String especialidad) {
        super(codigo, nombre, apellido, dni);
        this.especialidad = Validador.texto(especialidad, "Especialidad", 100);
    }

    public String especialidad() { return especialidad; }
    @Override public String toString() { return codigo() + " | " + nombreCompleto() + " | " + especialidad; }
}
