package talleres;

/** Persona que puede inscribirse en talleres. */
public final class Participante extends Persona {
    private final int edad;
    private final String grado;
    private final String telefono;

    public Participante(String codigo, String nombre, String apellido, String dni, int edad, String grado) {
        this(codigo, nombre, apellido, dni, edad, grado, "");
    }

    public Participante(String codigo, String nombre, String apellido, String dni, int edad,
                        String grado, String telefono) {
        super(codigo, nombre, apellido, dni);
        this.edad = Validador.edad(edad);
        this.grado = Validador.texto(grado, "Grado", 60);
        this.telefono = Validador.telefono(telefono);
    }

    public int edad() { return edad; }
    public String grado() { return grado; }
    public String telefono() { return telefono; }
    @Override public String toString() { return codigo() + " | " + nombreCompleto() + " | " + grado; }
}
