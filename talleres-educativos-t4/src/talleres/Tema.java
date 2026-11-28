package talleres;

/** Tema reutilizable en distintos talleres. */
public record Tema(String codigo, String nombre, String descripcion) {
    public Tema {
        codigo = Validador.codigo(codigo);
        nombre = Validador.texto(nombre, "Nombre del tema", 100);
        descripcion = Validador.texto(descripcion, "Descripción del tema", 500);
    }
    @Override public String toString() { return codigo + " | " + nombre; }
}
