package talleres;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/** Aceptación RF31–RF40 y coherencia de actividades complementarias. Datos ficticios. */
public final class PruebasExtensionEF {
    private static int total;
    @FunctionalInterface private interface Accion { void ejecutar() throws Exception; }
    private static void verificar(boolean cumple) { if (!cumple) throw new AssertionError("Resultado inesperado"); }
    private static void caso(String id, Accion accion) throws Exception {
        accion.ejecutar(); total++; System.out.println("OK " + id);
    }
    private static void rechazar(Accion accion) throws Exception {
        try { accion.ejecutar(); }
        catch (IllegalArgumentException esperado) { return; }
        throw new AssertionError("La operación inválida no fue rechazada");
    }
    private static ServicioTalleres base(Path archivo) throws Exception {
        ServicioTalleres s = new ServicioTalleres(archivo);
        s.registrarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to");
        s.registrarParticipante("P2", "Luis", "Díaz", "87654321", 17, "5to");
        s.registrarTema("M1", "Matemática", "Razonamiento");
        s.registrarDocente("D1", "Rosa", "Gómez", "11223344", "Ciencias");
        s.registrarExpositor("E1", "Juan", "Ruiz", "44332211", "Didáctica");
        s.crearTaller("T1", "Aprender juntos", "Actividad educativa", LocalDateTime.of(2026,12,1,9,0),
                LocalDateTime.of(2026,12,1,10,0), 3, "M1", "D1", "E1");
        return s;
    }
    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("extension-ef-");
        Path archivo = carpeta.resolve("sistema");
        ServicioTalleres s = base(archivo);
        caso("RF31-1", () -> { s.registrarAgenda("T1", List.of("Introducción", "Dinámica")); verificar(s.consultarAgenda("T1").size()==2 && s.consultarAgenda("T1").get(1).orden()==2); });
        caso("RF31-2", () -> { rechazar(() -> s.registrarAgenda("T1", List.of())); verificar(s.consultarAgenda("T1").size()==2); });
        caso("RF32-1", () -> { s.registrarMaterial("MAT1", "T1", "Guía de práctica", "guia.pdf"); verificar(s.consultarMateriales("T1").get(0).nombre().equals("Guía de práctica")); });
        caso("RF32-2", () -> { rechazar(() -> s.registrarMaterial("MAT2", "T1", "", "guia.pdf")); verificar(s.consultarMateriales("T1").size()==1); });
        caso("RF33-1", () -> verificar(s.consultarMateriales("T1").get(0).recurso().equals("guia.pdf")));
        caso("RF33-2", () -> { s.crearTaller("T2", "Otra edición", "Actividad", LocalDateTime.of(2026,12,2,9,0), LocalDateTime.of(2026,12,2,10,0), 2,"M1","D1","E1"); verificar(s.consultarMateriales("T2").isEmpty()); });
        caso("RF34-1", () -> { s.crearPregunta("Q1", "¿Cuánto es dos más dos?", "Cuatro", "Cinco", "Seis", 1); verificar(s.buscarPregunta("Q1").correcta()==1); });
        caso("RF34-2", () -> { rechazar(() -> s.crearPregunta("Q2", "", "A", "B", "C", 1)); verificar(s.listarPreguntas().size()==1); });
        caso("RF35-1", () -> { s.editarPregunta("Q1", "¿Cuánto es 2 + 2?", "4", "5", "6", 1); verificar(s.buscarPregunta("Q1").opcionA().equals("4")); });
        caso("RF35-2", () -> rechazar(() -> s.editarPregunta("Q0", "Texto", "A", "B", "C", 1)));
        caso("RF36-1", () -> { s.asociarPregunta("T1", "Q1"); verificar(s.preguntasDelTaller("T1").size()==1); });
        caso("RF36-2", () -> { rechazar(() -> s.asociarPregunta("T1", "Q0")); verificar(s.preguntasDelTaller("T1").size()==1); });
        caso("RF37-1", () -> { s.inscribir("T1","P1"); s.registrarRespuesta("T1","P1","Q1",1); verificar(s.consultarRespuestas("T1","P1").get(0).alternativa()==1); });
        caso("RF37-2", () -> rechazar(() -> s.registrarRespuesta("T1","P2","Q1",1)));
        caso("RF38-1", () -> { var r=s.calcularAutoevaluacion("T1","P1"); verificar(r.aciertos()==1 && r.total()==1 && r.nota()==20); });
        caso("RF38-2", () -> { s.crearPregunta("Q2", "¿Cuánto es 1 + 2?", "3", "4", "5", 1); s.asociarPregunta("T1","Q2"); rechazar(() -> s.calcularAutoevaluacion("T1","P1")); });
        caso("RF39-1", () -> { s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE); s.registrarSatisfaccion("T1","P1",5,"Buena práctica"); var r=s.consultarSatisfaccion("T1"); verificar(r.respuestas()==1 && r.promedio()==5); });
        caso("RF39-2", () -> rechazar(() -> s.consultarSatisfaccion("T2")));
        caso("RF40-1", () -> { Path p=s.generarConstancia("T1","P1",carpeta.resolve("constancia.txt")); String t=Files.readString(p); verificar(t.contains("Ana Pérez") && t.contains("Aprender juntos") && t.contains("Fecha de emisión") && t.contains("prototipo académico")); });
        caso("RF40-2", () -> { s.inscribir("T1","P2"); rechazar(() -> s.generarConstancia("T1","P2",carpeta.resolve("rechazada.txt"))); verificar(!Files.exists(carpeta.resolve("rechazada.txt"))); });
        caso("EXT01 Alternativas válidas", () -> { rechazar(() -> s.crearPregunta("Q3","Texto","A","A","C",1)); rechazar(() -> s.registrarRespuesta("T1","P1","Q1",4)); });
        caso("EXT02 Pregunta no asignada", () -> { s.crearPregunta("Q3","Otra pregunta","A","B","C",2); rechazar(() -> s.registrarRespuesta("T1","P1","Q3",1)); });
        caso("EXT03 Evitar duplicados", () -> { rechazar(() -> s.asociarPregunta("T1","Q1")); rechazar(() -> s.registrarMaterial("MAT1","T1","Otro","otro.pdf")); });
        caso("EXT04 Promedio sin mezclar pendientes", () -> { s.registrarRespuesta("T1","P1","Q2",2); var r=s.calcularAutoevaluacion("T1","P1"); verificar(r.aciertos()==1 && r.total()==2 && r.nota()==10); });
        caso("EXT05 Pregunta respondida no editable", () -> rechazar(() -> s.editarPregunta("Q1","Cambio","A","B","C",2)));
        caso("EXT06 Escala de satisfacción", () -> rechazar(() -> s.registrarSatisfaccion("T1","P1",6,"Fuera de rango")));
        caso("EXT07 Quitar nota para corregir asistencia", () -> { s.registrarAsistencia("T1","P2",Inscripcion.Asistencia.PRESENTE); s.registrarEvaluacion("T1","P2",15); rechazar(() -> s.registrarAsistencia("T1","P2",Inscripcion.Asistencia.AUSENTE)); s.quitarEvaluacion("T1","P2"); s.registrarAsistencia("T1","P2",Inscripcion.Asistencia.AUSENTE); verificar(s.listarInscritos("T1").stream().filter(i->i.participanteCodigo().equals("P2")).findFirst().orElseThrow().nota()==null); });
        caso("EXT08 Recuperar actividades de base de datos", () -> { ServicioTalleres r=new ServicioTalleres(archivo); verificar(r.consultarAgenda("T1").size()==2 && r.consultarMateriales("T1").size()==1 && r.preguntasDelTaller("T1").size()==2 && r.consultarRespuestas("T1","P1").size()==2 && r.consultarSatisfaccion("T1").promedio()==5); });
        caso("EXT09 Quitar valoración permite corregir asistencia", () -> { s.quitarSatisfaccion("T1","P1"); s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.AUSENTE); verificar(s.consultarRespuestas("T1","P1").size()==2); s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE); s.registrarSatisfaccion("T1","P1",5,"Revisado"); });
        caso("EXT10 Cancelar limpia respuestas y satisfacción", () -> { s.cancelarInscripcion("T1","P1"); s.inscribir("T1","P1"); verificar(s.consultarRespuestas("T1","P1").isEmpty()); rechazar(() -> s.consultarSatisfaccion("T1")); });
        caso("EXT11 Eliminar taller limpia recursos", () -> { s.registrarAgenda("T2",List.of("Actividad")); s.registrarMaterial("MAT3","T2","Recurso","ref.pdf"); s.asociarPregunta("T2","Q3"); s.eliminarTaller("T2"); verificar(s.listarTalleres().size()==1 && s.buscarPregunta("Q3")!=null); });
        System.out.println("RESULTADO: " + total + " escenarios de extensión conformes (RF31-RF40 y reglas relacionadas).");
    }
}
