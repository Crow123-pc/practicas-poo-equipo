package talleres;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/** Dos escenarios verificables por cada uno de los 30 requisitos implementados. */
public final class PruebasAceptacionT4 {
    private static int total;
    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 1, 9, 0);
    private static final LocalDateTime FIN = INICIO.plusHours(1);
    @FunctionalInterface private interface Escenario { void ejecutar(Fixture f) throws Exception; }
    @FunctionalInterface private interface Accion { void ejecutar() throws Exception; }

    private static final class Fixture {
        final Path carpeta = crearCarpeta();
        final Path datos = carpeta.resolve("sistema.csv");
        final ServicioTalleres s = crearServicio(datos);

        Fixture base() throws Exception {
            s.registrarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to");
            s.registrarParticipante("P2", "Luis", "Díaz", "87654321", 17, "4to");
            s.registrarTema("M1", "Matemática", "Razonamiento");
            s.registrarDocente("D1", "Rosa", "Gómez", "11223344", "Ciencias");
            s.registrarExpositor("E1", "Juan", "Ruiz", "44332211", "Didáctica");
            return this;
        }
        Fixture taller() throws Exception {
            base();
            s.crearTaller("T1", "Aprender juntos", "Primera sesión", INICIO, FIN, 2, "M1", "D1", "E1");
            return this;
        }
        Fixture inscrito() throws Exception { taller(); s.inscribir("T1", "P1"); return this; }
        Fixture presente() throws Exception {
            inscrito(); s.registrarAsistencia("T1", "P1", Inscripcion.Asistencia.PRESENTE); return this;
        }
    }

    private static Path crearCarpeta() {
        try { return Files.createTempDirectory("aceptacion-t4-"); }
        catch (Exception error) { throw new RuntimeException(error); }
    }
    private static ServicioTalleres crearServicio(Path ruta) {
        try { return new ServicioTalleres(ruta); }
        catch (Exception error) { throw new RuntimeException(error); }
    }
    private static void caso(String id, Escenario escenario) throws Exception {
        escenario.ejecutar(new Fixture());
        total++;
        System.out.println("OK " + id);
    }
    private static void si(boolean condicion) { if (!condicion) throw new AssertionError("Resultado inesperado"); }
    private static void rechaza(Accion accion) throws Exception {
        try { accion.ejecutar(); }
        catch (IllegalArgumentException esperado) { return; }
        throw new AssertionError("No se rechazó la entrada inválida");
    }
    private static Path csv(Fixture f, String... filas) throws Exception {
        Path ruta = f.carpeta.resolve("entrada.csv");
        Files.write(ruta, List.of(filas), StandardCharsets.UTF_8);
        return ruta;
    }

    public static void main(String[] args) throws Exception {
        caso("RF01-1", f -> { f.s.registrarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to"); Participante p = f.s.listarParticipantes().get(0); si(p.codigo().equals("P1") && p.nombre().equals("Ana") && p.apellido().equals("Pérez") && p.dni().equals("12345678") && p.edad() == 16 && p.grado().equals("5to")); });
        caso("RF01-2", f -> { f.base(); rechaza(() -> f.s.registrarParticipante("P1", "Ana", "Pérez", "99999999", 17, "4to")); rechaza(() -> f.s.registrarParticipante("P3", "Ana", "Pérez", "12345678", 17, "4to")); f.s.registrarParticipante("P3", "Ana", "Pérez", "99999999", 17, "4to"); si(f.s.listarParticipantes().size() == 3); });
        caso("RF02-1", f -> { Participante p=f.base().s.listarParticipantes().get(0); si(p.codigo().equals("P1") && p.nombre().equals("Ana") && p.apellido().equals("Pérez") && p.dni().equals("12345678") && p.edad()==16 && p.grado().equals("5to")); });
        caso("RF02-2", f -> si(f.s.listarParticipantes().isEmpty()));
        caso("RF03-1", f -> si(f.base().s.buscarParticipante("p1").codigo().equals("P1")));
        caso("RF03-2", f -> rechaza(() -> f.s.buscarParticipante("P0")));
        caso("RF04-1", f -> { f.base(); f.s.actualizarParticipante("P1", "Ana María", "López", "99999999", 18, "6to"); Participante p=f.s.buscarParticipante("P1"); si(p.codigo().equals("P1") && p.nombre().equals("Ana María") && p.apellido().equals("López") && p.dni().equals("99999999") && p.edad()==18 && p.grado().equals("6to")); });
        caso("RF04-2", f -> { f.base(); rechaza(() -> f.s.actualizarParticipante("P1", "Ana", "Pérez", "87654321", 16, "5to")); si(f.s.buscarParticipante("P1").dni().equals("12345678")); });
        caso("RF05-1", f -> { f.base(); f.s.eliminarParticipante("P1"); si(f.s.listarParticipantes().size() == 1); });
        caso("RF05-2", f -> { f.inscrito(); rechaza(() -> f.s.eliminarParticipante("P1")); si(f.s.listarParticipantes().size() == 2); });
        caso("RF06-1", f -> { f.base(); f.s.crearTaller("T1", "Taller", "Descripción", INICIO, FIN, 2, "M1", "D1", "E1"); Taller t=f.s.listarTalleres().get(0); si(t.codigo().equals("T1") && t.titulo().equals("Taller") && t.descripcion().equals("Descripción") && t.temaCodigo().equals("M1") && t.docenteCodigo().equals("D1") && t.expositorCodigo().equals("E1") && t.horario().inicio().equals(INICIO) && t.horario().fin().equals(FIN) && t.cupo()==2); });
        caso("RF06-2", f -> { f.base(); rechaza(() -> f.s.crearTaller("T1", "Taller", "Descripción", FIN, INICIO, 2, "M1", "D1", "E1")); si(f.s.listarTalleres().isEmpty()); });
        caso("RF07-1", f -> { Taller t=f.taller().s.listarTalleres().get(0); si(t.codigo().equals("T1") && t.titulo().equals("Aprender juntos") && t.descripcion().equals("Primera sesión") && t.temaCodigo().equals("M1") && t.horario().inicio().equals(INICIO) && t.horario().fin().equals(FIN) && t.cupo()==2 && t.docenteCodigo().equals("D1") && t.expositorCodigo().equals("E1")); });
        caso("RF07-2", f -> si(f.s.listarTalleres().isEmpty()));
        caso("RF08-1", f -> si(f.taller().s.buscarTaller("t1").codigo().equals("T1")));
        caso("RF08-2", f -> rechaza(() -> f.s.buscarTaller("T0")));
        caso("RF09-1", f -> { f.taller(); f.s.actualizarTaller("T1", "Nuevo título", "Nueva descripción", INICIO.plusHours(1), FIN.plusHours(1), 3, "M1", "D1", "E1"); Taller t=f.s.buscarTaller("T1"); si(t.codigo().equals("T1") && t.titulo().equals("Nuevo título") && t.descripcion().equals("Nueva descripción") && t.horario().inicio().equals(INICIO.plusHours(1)) && t.cupo()==3); });
        caso("RF09-2", f -> { f.taller(); f.s.inscribir("T1", "P1"); f.s.inscribir("T1", "P2"); rechaza(() -> f.s.actualizarTaller("T1", "Otro", "Cambio", INICIO, FIN, 1, "M1", "D1", "E1")); si(f.s.buscarTaller("T1").cupo() == 2); });
        caso("RF10-1", f -> { f.taller(); f.s.inscribir("T1", "P1"); Inscripcion i=f.s.listarInscritos("T1").get(0); si(f.s.listarInscritos("T1").size()==1 && i.participanteCodigo().equals("P1") && i.tallerCodigo().equals("T1") && i.asistencia()==Inscripcion.Asistencia.PENDIENTE && i.nota()==null); });
        caso("RF10-2", f -> { f.inscrito(); rechaza(() -> f.s.inscribir("T1", "P1")); si(f.s.listarInscritos("T1").size() == 1); });
        caso("RF11-1", f -> { Inscripcion i=f.inscrito().s.listarInscritos("T1").get(0); si(i.participanteCodigo().equals("P1") && i.asistencia()==Inscripcion.Asistencia.PENDIENTE && i.nota()==null); });
        caso("RF11-2", f -> si(f.taller().s.listarInscritos("T1").isEmpty()));
        caso("RF12-1", f -> { f.inscrito(); f.s.cancelarInscripcion("T1", "P1"); si(f.s.cuposDisponibles("T1") == 2); });
        caso("RF12-2", f -> { f.taller(); rechaza(() -> f.s.cancelarInscripcion("T1", "P1")); });
        caso("RF13-1", f -> { f.inscrito(); f.s.crearTaller("T2", "Otra edición", "Segunda sesión", FIN, FIN.plusHours(1), 2, "M1", "D1", "E1"); f.s.inscribir("T2", "P1"); f.s.registrarAsistencia("T1", "P1", Inscripcion.Asistencia.PRESENTE); si(f.s.listarInscritos("T1").get(0).asistencia()==Inscripcion.Asistencia.PRESENTE && f.s.listarInscritos("T2").get(0).asistencia()==Inscripcion.Asistencia.PENDIENTE); });
        caso("RF13-2", f -> { f.taller(); rechaza(() -> f.s.registrarAsistencia("T1", "P1", Inscripcion.Asistencia.PRESENTE)); });
        caso("RF14-1", f -> { f.presente(); f.s.registrarEvaluacion("T1", "P1", 20); si(f.s.listarInscritos("T1").get(0).nota() == 20); });
        caso("RF14-2", f -> { f.presente(); rechaza(() -> f.s.registrarEvaluacion("T1", "P1", 21)); si(f.s.listarInscritos("T1").get(0).nota() == null); });
        caso("RF15-1", f -> { f.inscrito(); Path p = f.carpeta.resolve("reporte.csv"); f.s.exportarReporte("T1", p); List<String> lineas=Files.readAllLines(p,StandardCharsets.UTF_8); si(lineas.size()==2 && lineas.get(0).contains("taller") && lineas.get(1).contains("T1") && lineas.get(1).contains("P1") && lineas.get(1).contains("PENDIENTE") && lineas.get(1).contains("Ana")); });
        caso("RF15-2", f -> { f.taller(); rechaza(() -> f.s.exportarReporte("T1", f.datos)); });
        caso("RF16-1", f -> { f.taller(); f.s.eliminarTaller("T1"); si(f.s.listarTalleres().isEmpty()); });
        caso("RF16-2", f -> { f.inscrito(); rechaza(() -> f.s.eliminarTaller("T1")); si(f.s.listarTalleres().size() == 1); });
        caso("RF17-1", f -> { f.presente(); f.s.registrarEvaluacion("T1","P1",18); f.s.crearTaller("T2","Otra edición","Segunda sesión",FIN,FIN.plusHours(1),2,"M1","D1","E1"); f.s.inscribir("T2","P1"); f.s.registrarAsistencia("T2","P1",Inscripcion.Asistencia.AUSENTE); List<ServicioTalleres.Historial> h=f.s.historialParticipante("P1"); si(h.size()==2 && h.get(0).taller().codigo().equals("T1") && h.get(0).asistencia()==Inscripcion.Asistencia.PRESENTE && h.get(0).nota()==18 && h.get(1).taller().codigo().equals("T2") && h.get(1).asistencia()==Inscripcion.Asistencia.AUSENTE && h.get(1).nota()==null); });
        caso("RF17-2", f -> si(f.base().s.historialParticipante("P1").isEmpty()));
        caso("RF18-1", f -> si(f.base().s.filtrarParticipantesPorGrado("5to").size() == 1));
        caso("RF18-2", f -> si(f.base().s.filtrarParticipantesPorGrado("6to").isEmpty()));
        caso("RF19-1", f -> si(f.taller().s.filtrarTalleresPorFechas(INICIO, FIN).size() == 1));
        caso("RF19-2", f -> rechaza(() -> f.s.filtrarTalleresPorFechas(FIN, INICIO)));
        caso("RF20-1", f -> { f.inscrito(); si(f.s.cuposDisponibles("T1") == 1); });
        caso("RF20-2", f -> { f.taller(); f.s.inscribir("T1", "P1"); f.s.inscribir("T1", "P2"); si(f.s.cuposDisponibles("T1") == 0); });
        caso("RF21-1", f -> { f.taller(); f.s.registrarParticipante("P3","Eva","Luna","55667788",16,"5to"); f.s.actualizarTaller("T1","Aprender juntos","Primera sesión",INICIO,FIN,3,"M1","D1","E1"); for(String p:List.of("P1","P2","P3")) f.s.inscribir("T1",p); f.s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE); f.s.registrarAsistencia("T1","P2",Inscripcion.Asistencia.AUSENTE); ServicioTalleres.ResumenAsistencia r=f.s.resumenAsistencia("T1"); si(r.presentes()==1 && r.ausentes()==1 && r.pendientes()==1 && r.presentes()+r.ausentes()+r.pendientes()==3); });
        caso("RF21-2", f -> { ServicioTalleres.ResumenAsistencia r=f.taller().s.resumenAsistencia("T1"); si(r.presentes()==0 && r.ausentes()==0 && r.pendientes()==0); });
        caso("RF22-1", f -> { f.taller(); f.s.registrarParticipante("P3","Eva","Luna","55667788",16,"5to"); f.s.actualizarTaller("T1","Aprender juntos","Primera sesión",INICIO,FIN,3,"M1","D1","E1"); for(String p:List.of("P1","P2","P3")) f.s.inscribir("T1",p); f.s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE); f.s.registrarAsistencia("T1","P2",Inscripcion.Asistencia.PRESENTE); f.s.registrarEvaluacion("T1","P1",10); f.s.registrarEvaluacion("T1","P2",20); si(f.s.promedioEvaluacion("T1").orElseThrow()==15 && f.s.listarInscritos("T1").get(2).nota()==null); });
        caso("RF22-2", f -> si(f.taller().s.promedioEvaluacion("T1").isEmpty()));
        caso("RF23-1", f -> si(f.base().s.participantesOrdenadosPorNombre().get(0).codigo().equals("P2")));
        caso("RF23-2", f -> { f.base(); f.s.actualizarParticipante("P2", "Ana", "Pérez", "87654321", 17, "4to"); si(f.s.participantesOrdenadosPorNombre().get(0).codigo().equals("P1")); });
        caso("RF24-1", f -> { Path p = csv(f, "codigo;nombre;apellido;dni;edad;grado", "P1;Ana;Pérez;12345678;16;5to", "P2;Luis;Díaz;87654321;17;4to"); si(f.s.importarParticipantes(p)==2 && f.s.listarParticipantes().size()==2); });
        caso("RF24-2", f -> { Path p = csv(f, "codigo;nombre;apellido;dni;edad;grado", "P1;Ana;Pérez;12345678;16;5to", "P2;Luis;Díaz;12345678;17;4to"); rechaza(() -> f.s.importarParticipantes(p)); si(f.s.listarParticipantes().isEmpty()); });
        caso("RF25-1", f -> { f.taller(); f.s.registrarExpositor("E2", "Eva", "Luna", "55667788", "Arte"); f.s.asignarExpositor("T1", "E2"); si(f.s.buscarTaller("T1").expositorCodigo().equals("E2")); });
        caso("RF25-2", f -> { f.taller(); rechaza(() -> f.s.asignarExpositor("T1", "E0")); si(f.s.buscarTaller("T1").expositorCodigo().equals("E1")); });
        caso("RF26-1", f -> { f.s.registrarTema("M1", "Matemática", "Razonamiento"); si(f.s.listarTemas().size() == 1); });
        caso("RF26-2", f -> { f.base(); rechaza(() -> f.s.registrarTema("M2", "Matemática", "Otro")); si(f.s.listarTemas().size() == 1); });
        caso("RF27-1", f -> { f.s.registrarDocente("D1", "Rosa", "Gómez", "11223344", "Ciencias"); si(f.s.listarDocentes().size() == 1); });
        caso("RF27-2", f -> { f.base(); rechaza(() -> f.s.registrarDocente("D2", "Otra", "Persona", "11223344", "Letras")); si(f.s.listarDocentes().size() == 1); });
        caso("RF28-1", f -> { f.s.registrarExpositor("E1", "Juan", "Ruiz", "44332211", "Didáctica"); si(f.s.listarExpositores().size() == 1); });
        caso("RF28-2", f -> { f.base(); rechaza(() -> f.s.registrarExpositor("E2", "Otro", "Expositor", "44332211", "Arte")); si(f.s.listarExpositores().size() == 1); });
        caso("RF29-1", f -> { Credenciales c = new Credenciales(f.carpeta.resolve("acceso.txt")); c.crear("ClaveSegura".toCharArray(), "ClaveSegura".toCharArray()); si(c.configuradas() && !Files.readString(f.carpeta.resolve("acceso.txt")).contains("ClaveSegura")); });
        caso("RF29-2", f -> { Credenciales c = new Credenciales(f.carpeta.resolve("acceso.txt")); rechaza(() -> c.crear("corta".toCharArray(), "corta".toCharArray())); si(!c.configuradas()); });
        caso("RF30-1", f -> { Credenciales c = new Credenciales(f.carpeta.resolve("acceso.txt")); c.crear("ClaveSegura".toCharArray(), "ClaveSegura".toCharArray()); si(c.verificar("ClaveSegura".toCharArray())); });
        caso("RF30-2", f -> { Credenciales c = new Credenciales(f.carpeta.resolve("acceso.txt")); c.crear("ClaveSegura".toCharArray(), "ClaveSegura".toCharArray()); si(!c.verificar("OtraClave".toCharArray())); });
        System.out.println("RESULTADO: " + total + " escenarios de aceptación conformes (RF01-RF30).");
    }
}
