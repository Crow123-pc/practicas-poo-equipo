package talleres;

/** Persona que puede inscribirse en talleres. */
public final class Participante extends Persona {
    private final int edad;
    private final String grado;

    public Participante(String codigo, String nombre, String apellido, String dni, int edad, String grado) {
        super(codigo, nombre, apellido, dni);
        this.edad = Validador.edad(edad);
        this.grado = Validador.texto(grado, "Grado", 60);
    }

    public int edad() { return edad; }
    public String grado() { return grado; }
    @Override public String toString() { return codigo() + " | " + nombreCompleto() + " | " + grado; }
}
