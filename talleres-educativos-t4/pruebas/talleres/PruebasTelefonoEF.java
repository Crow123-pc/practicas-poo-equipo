package talleres;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Persistencia, validación e instalación sobre una base anterior sin teléfono. */
public final class PruebasTelefonoEF {
    private static int total;
    private static void si(boolean valor) {
        if (!valor) throw new AssertionError("Resultado inesperado en teléfono");
        total++;
    }
    private static void rechaza(Runnable accion) {
        try { accion.run(); throw new AssertionError("Se aceptó un teléfono inválido"); }
        catch (IllegalArgumentException esperado) { total++; }
    }
    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("telefono-ef-");
        Path base = carpeta.resolve("sistema");
        // Simula la tabla de una entrega anterior y un participante ya registrado.
        try (Connection c = new ConexionBD(base).abrir(); var sql = c.createStatement()) {
            sql.execute("CREATE TABLE persona (tipo CHAR(1) NOT NULL, codigo VARCHAR(20) NOT NULL,"
                    + "nombre VARCHAR(100) NOT NULL, apellido VARCHAR(100) NOT NULL, dni CHAR(8) NOT NULL UNIQUE,"
                    + "edad INT, grado VARCHAR(60), area VARCHAR(100), especialidad VARCHAR(100),"
                    + "PRIMARY KEY(tipo,codigo))");
            sql.execute("INSERT INTO persona VALUES('P','P1','Ana','Pérez','12345678',16,'5to',NULL,NULL)");
        }
        ServicioTalleres s = new ServicioTalleres(base);
        si(s.buscarParticipante("P1").telefono().isEmpty());
        si(s.buscarParticipante("P1").dni().equals("12345678"));
        s.actualizarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to", "+51 987-654-321");
        si(new ServicioTalleres(base).buscarParticipante("P1").telefono().equals("987654321"));
        s.actualizarParticipante("P1", "Ana María", "Pérez", "12345678", 16, "5to");
        si(new ServicioTalleres(base).buscarParticipante("P1").telefono().equals("987654321"));
        rechaza(() -> Validador.telefono("123"));
        rechaza(() -> Validador.telefono("98765432A"));
        rechaza(() -> Validador.telefono("9876543210"));
        s.actualizarParticipante("P1", "Ana", "Pérez", "12345678", 16, "5to", "");
        si(new ServicioTalleres(base).buscarParticipante("P1").telefono().isEmpty());
        Path csv = carpeta.resolve("participantes.csv");
        Files.write(csv, List.of("codigo;nombre;apellido;dni;edad;grado;telefono", "P2;Luis;Díaz;87654321;17;4to;+51 912345678"));
        si(s.importarParticipantes(csv) == 1 && new ServicioTalleres(base).buscarParticipante("P2").telefono().equals("912345678"));
        Files.write(csv, List.of("codigo;nombre;apellido;dni;edad;grado", "P3;Eva;Luna;11223344;16;5to"));
        si(s.importarParticipantes(csv) == 1 && s.buscarParticipante("P3").telefono().isEmpty());
        Files.write(csv, List.of("codigo;nombre;apellido;dni;edad;grado;telefono", "P4;Rosa;Ríos;44332211;17;5to;987654321", "P5;José;Ruiz;55667788;16;5to;abc"));
        try { s.importarParticipantes(csv); throw new AssertionError("Importación inválida aceptada"); }
        catch (IllegalArgumentException esperado) { si(new ServicioTalleres(base).listarParticipantes().size() == 3); }
        try (Connection c = new ConexionBD(base).abrir(); var sql = c.createStatement()) {
            try { sql.executeUpdate("UPDATE persona SET telefono='abc' WHERE codigo='P2'"); throw new AssertionError("CHECK no aplicado"); }
            catch (SQLException esperado) { si(esperado.getSQLState().startsWith("23")); }
        }
        Path respaldo = carpeta.resolve("respaldo.sql");
        new RepositorioJdbc(base).respaldo(respaldo, carpeta.resolve("respaldo.zip"));
        Path restaurada = carpeta.resolve("restaurada");
        GestionBaseDatos.main(new String[]{"restaurar", restaurada.toString(), respaldo.toString()});
        si(new ServicioTalleres(restaurada).buscarParticipante("P2").telefono().equals("912345678"));
        System.out.println("TELÉFONO EF: " + total + " comprobaciones conformes (migración, formato, persistencia, CSV, CHECK y respaldo).");
    }
}
