package talleres;

import java.time.LocalDateTime;

/** Cada edición tiene código propio y crea su horario; el título puede repetirse. */
public final class Taller {
    private final String codigo;
    private final String titulo;
    private final String descripcion;
    private final Horario horario;
    private final int cupo;
    private final String temaCodigo;
    private final String docenteCodigo;
    private final String expositorCodigo;

    public Taller(String codigo, String titulo, String descripcion, LocalDateTime inicio,
                  LocalDateTime fin, int cupo, String temaCodigo, String docenteCodigo, String expositorCodigo) {
        this.codigo = Validador.codigo(codigo);
        this.titulo = Validador.texto(titulo, "Título", 150);
        this.descripcion = Validador.texto(descripcion, "Descripción del taller", 1000);
        this.horario = new Horario(inicio, fin);
        this.cupo = Validador.cupo(cupo);
        this.temaCodigo = Validador.codigo(temaCodigo);
        this.docenteCodigo = Validador.codigo(docenteCodigo);
        this.expositorCodigo = Validador.codigo(expositorCodigo);
    }

    public String codigo() { return codigo; }
    public String titulo() { return titulo; }
    public String descripcion() { return descripcion; }
    public Horario horario() { return horario; }
    public int cupo() { return cupo; }
    public String temaCodigo() { return temaCodigo; }
    public String docenteCodigo() { return docenteCodigo; }
    public String expositorCodigo() { return expositorCodigo; }
    @Override public String toString() { return codigo + " | " + titulo + " | " + horario.inicio(); }
}
