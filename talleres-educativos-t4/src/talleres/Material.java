package talleres;

/** Recurso de consulta; se guarda su referencia, no se ejecuta ni descarga. */
public record Material(String codigo, String tallerCodigo, String nombre, String recurso) {
    public Material {
        codigo = Validador.codigo(codigo);
        tallerCodigo = Validador.codigo(tallerCodigo);
        nombre = Validador.texto(nombre, "Nombre del material", 150);
        recurso = Validador.texto(recurso, "Referencia del recurso", 500);
    }
}
