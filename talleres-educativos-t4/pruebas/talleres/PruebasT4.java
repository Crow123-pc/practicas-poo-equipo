package talleres;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/** Escenarios de aceptación reproducibles, sin tocar los datos de uso normal. */
public final class PruebasT4 {
    private static int conformes;
    @FunctionalInterface private interface Caso { void ejecutar() throws Exception; }

    private static void probar(String nombre, Caso caso) throws Exception {
        caso.ejecutar();
        conformes++;
        System.out.println("OK " + nombre);
    }
    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
    private static void rechaza(Caso caso) throws Exception {
        try { caso.ejecutar(); }
        catch (IllegalArgumentException esperado) { return; }
        throw new AssertionError("La operación inválida fue aceptada");
    }

    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("pruebas-talleres-t4-");
        Path datos = carpeta.resolve("sistema.csv");
        ServicioTalleres s = new ServicioTalleres(datos);
        LocalDateTime nueve = LocalDateTime.of(2026, 11, 30, 9, 0);
        LocalDateTime diez = nueve.plusHours(1);

        probar("identidad y datos válidos", () -> {
            s.registrarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to");
            s.registrarParticipante("P2", "Ana", "Pérez", "87654321", 17, "4to");
            comprobar(s.listarParticipantes().size() == 2, "Se permiten nombres iguales con DNI distintos");
        });
        probar("DNI duplicado", () -> rechaza(() -> s.registrarParticipante(
                "P3", "Otra", "Persona", "12345678", 16, "5to")));
        probar("código duplicado", () -> rechaza(() -> s.registrarParticipante(
                "P1", "Otra", "Persona", "11111111", 16, "5to")));
        probar("DNI de ocho cifras", () -> rechaza(() -> s.registrarParticipante(
                "P3", "Otra", "Persona", "1234", 16, "5to")));
        probar("edad fuera de rango", () -> rechaza(() -> s.registrarParticipante(
                "P3", "Otra", "Persona", "11111111", 0, "5to")));
        probar("actualización sin perder código", () -> {
            s.actualizarParticipante("P1", "Ana María", "Pérez", "12345678", 16, "5to");
            comprobar(s.buscarParticipante("P1").nombre().equals("Ana María"), "Actualización incorrecta");
        });
        probar("catálogos con herencia de Persona", () -> {
            s.registrarTema("M1", "Matemática", "Razonamiento y problemas");
            s.registrarDocente("D1", "Luisa", "Gómez", "11223344", "Matemática");
            s.registrarExpositor("E1", "Carlos", "Ruiz", "44332211", "Didáctica");
            comprobar(s.listarTemas().size() == 1 && s.listarDocentes().size() == 1
                    && s.listarExpositores().size() == 1, "Catálogos incompletos");
            comprobar(s.listarDocentes().get(0) instanceof Persona, "Docente debe ser Persona");
        });
        probar("DNI único entre roles", () -> rechaza(() -> s.registrarExpositor(
                "E2", "Lucía", "Ramos", "11223344", "Lectura")));
        probar("fecha final anterior al inicio", () -> rechaza(() -> s.crearTaller(
                "T0", "Matemática", "Sesión", diez, nueve, 1, "M1", "D1", "E1")));
        probar("referencia a tema inexistente", () -> rechaza(() -> s.crearTaller(
                "T0", "Matemática", "Sesión", nueve, diez, 1, "M0", "D1", "E1")));
        probar("taller válido", () -> {
            s.crearTaller("T1", "Matemática", "Primera edición", nueve, diez, 1, "M1", "D1", "E1");
            comprobar(s.listarTalleres().size() == 1, "No se guardó el taller");
        });
        probar("mismo título en otra hora", () -> {
            s.crearTaller("T2", "Matemática", "Segunda edición", diez, diez.plusHours(1),
                    2, "M1", "D1", "E1");
            comprobar(s.listarTalleres().size() == 2, "Un título puede repetirse");
        });
        probar("horario cruzado del expositor", () -> rechaza(() -> s.crearTaller(
                "T3", "Lectura", "Sesión", nueve.plusMinutes(30), diez.plusMinutes(30),
                2, "M1", "D1", "E1")));
        probar("inscripción y cupo", () -> {
            s.inscribir("T1", "P1");
            comprobar(s.cuposDisponibles("T1") == 0, "Cupo incorrecto");
            rechaza(() -> s.inscribir("T1", "P2"));
        });
        probar("inscripción duplicada", () -> rechaza(() -> s.inscribir("T1", "P1")));
        probar("nota requiere presencia", () -> rechaza(() -> s.registrarEvaluacion("T1", "P1", 18)));
        probar("nota fuera de 0 a 20", () -> {
            s.registrarAsistencia("T1", "P1", Inscripcion.Asistencia.PRESENTE);
            rechaza(() -> s.registrarEvaluacion("T1", "P1", 21));
            rechaza(() -> s.registrarEvaluacion("T1", "P1", -1));
        });
        probar("nota válida y promedio", () -> {
            s.registrarEvaluacion("T1", "P1", 20);
            comprobar(s.promedioEvaluacion("T1").orElseThrow() == 20, "Promedio incorrecto");
            comprobar(s.resumenAsistencia("T1").presentes() == 1, "Resumen incorrecto");
        });
        probar("no cambiar a ausente con nota", () -> rechaza(() ->
                s.registrarAsistencia("T1", "P1", Inscripcion.Asistencia.AUSENTE)));
        probar("integridad al eliminar", () -> {
            rechaza(() -> s.eliminarParticipante("P1"));
            rechaza(() -> s.eliminarTaller("T1"));
        });
        probar("persistencia después de reiniciar", () -> {
            ServicioTalleres reabierto = new ServicioTalleres(datos);
            comprobar(reabierto.listarParticipantes().size() == 2, "Participantes no recuperados");
            comprobar(reabierto.listarInscritos("T1").get(0).nota() == 20, "Nota no recuperada");
        });
        probar("reporte CSV y ruta protegida", () -> {
            Path reporte = carpeta.resolve("reporte.csv");
            s.exportarReporte("T1", reporte);
            comprobar(Files.readString(reporte).contains("Ana María"), "Reporte incompleto");
            rechaza(() -> s.exportarReporte("T1", datos));
        });
        probar("importación atómica con error", () -> {
            Path importacion = carpeta.resolve("importar.csv");
            Files.write(importacion, List.of("codigo;nombre;apellido;dni;edad;grado",
                    "P3;Marta;León;55667788;16;5to", "P4;Rosa;Díaz;12345678;17;4to"), StandardCharsets.UTF_8);
            rechaza(() -> s.importarParticipantes(importacion));
            comprobar(s.listarParticipantes().size() == 2, "Hubo importación parcial");
        });
        probar("importación válida", () -> {
            Path importacion = carpeta.resolve("importar.csv");
            Files.write(importacion, List.of("codigo;nombre;apellido;dni;edad;grado",
                    "P3;Marta;León;55667788;16;5to"), StandardCharsets.UTF_8);
            comprobar(s.importarParticipantes(importacion) == 1, "Cantidad importada incorrecta");
        });
        probar("acceso local sin contraseña en texto", () -> {
            Path acceso = carpeta.resolve("acceso.txt");
            Credenciales c = new Credenciales(acceso);
            c.crear("ClaveSegura2026".toCharArray(), "ClaveSegura2026".toCharArray());
            comprobar(c.verificar("ClaveSegura2026".toCharArray()), "Acceso correcto rechazado");
            comprobar(!c.verificar("OtraClave".toCharArray()), "Acceso incorrecto aceptado");
            comprobar(!Files.readString(acceso).contains("ClaveSegura2026"), "Contraseña expuesta");
        });
        System.out.println("RESULTADO: " + conformes + " escenarios conformes. Archivos temporales: " + carpeta);
    }
}
