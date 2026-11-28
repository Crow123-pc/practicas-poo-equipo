package talleres;

/** Identidad común para participantes, docentes y expositores. */
public abstract class Persona {
    private final String codigo;
    private final String nombre;
    private final String apellido;
    private final String dni;

    protected Persona(String codigo, String nombre, String apellido, String dni) {
        this.codigo = Validador.codigo(codigo);
        this.nombre = Validador.nombre(nombre, "Nombre");
        this.apellido = Validador.nombre(apellido, "Apellido");
        this.dni = Validador.dni(dni);
    }

    public final String codigo() { return codigo; }
    public final String nombre() { return nombre; }
    public final String apellido() { return apellido; }
    public final String dni() { return dni; }
    public final String nombreCompleto() { return nombre + " " + apellido; }
}
