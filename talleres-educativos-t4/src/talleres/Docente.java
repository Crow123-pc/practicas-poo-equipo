package talleres;

/** Persona responsable de coordinar un taller. */
public final class Docente extends Persona {
    private final String area;

    public Docente(String codigo, String nombre, String apellido, String dni, String area) {
        super(codigo, nombre, apellido, dni);
        this.area = Validador.texto(area, "Área del docente", 100);
    }

    public String area() { return area; }
    @Override public String toString() { return codigo() + " | " + nombreCompleto() + " | " + area; }
}
