package talleres;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;

/** Evita que una exportación sustituya el archivo físico de la BD o la clave local. */
public final class PruebasSalidaEF {
    @FunctionalInterface interface Accion { void ejecutar() throws Exception; }
    static void rechaza(Accion a) throws Exception {
        try { a.ejecutar(); } catch (IllegalArgumentException esperado) { return; }
        throw new AssertionError("Se permitió reemplazar un archivo protegido");
    }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("ef-salida-");Path base=dir.resolve("sistema_ef");
        ServicioTalleres s=new ServicioTalleres(base);
        s.registrarParticipante("P1","Ana","Pérez","12345678",16,"5to");
        s.registrarTema("M1","Arte","Expresión");s.registrarDocente("D1","Rosa","Gómez","11223344","Arte");
        s.registrarExpositor("E1","Juan","Ruiz","44332211","Arte");
        LocalDateTime inicio=LocalDateTime.of(2026,12,15,9,0);
        s.crearTaller("T1","Arte","Demostración",inicio,inicio.plusHours(1),3,"M1","D1","E1");
        s.inscribir("T1","P1");s.registrarAsistencia("T1","P1",Inscripcion.Asistencia.PRESENTE);
        Path acceso=dir.resolve("acceso.txt");Files.writeString(acceso,"configuración de prueba");
        Path fisico=Path.of(base+".mv.db");byte[] original=Files.readAllBytes(fisico);
        rechaza(()->s.exportarReporte("T1",fisico));rechaza(()->s.generarConstancia("T1","P1",fisico));
        rechaza(()->s.exportarReporte("T1",acceso));rechaza(()->s.generarConstancia("T1","P1",acceso));
        if(!Arrays.equals(original,Files.readAllBytes(fisico)) || !Files.readString(acceso).equals("configuración de prueba"))
            throw new AssertionError("La exportación alteró archivos protegidos");
        System.out.println("RESULTADO: 4 rutas protegidas de exportación conformes.");
    }
}
