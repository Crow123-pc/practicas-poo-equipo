package talleres;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDateTime;
import org.h2.tools.RunScript;

/** Utilidad explícita para instalar, crear datos ficticios, respaldar y restaurar. */
public final class GestionBaseDatos {
    private GestionBaseDatos() { }
    public static void main(String[] args) throws Exception {
        if (args.length < 2) throw new IllegalArgumentException("Uso: crear|demo base; respaldo base salida.sql salida.zip; restaurar base_nueva entrada.sql");
        Path base=Path.of(args[1]);
        switch(args[0]) {
            case "crear" -> { new RepositorioJdbc(base).cargar(); System.out.println("Base creada: "+base.toAbsolutePath()+".mv.db"); }
            case "demo" -> { RepositorioJdbc r=new RepositorioJdbc(base); if(!r.cargar().participantes.isEmpty() || !r.cargar().talleres.isEmpty()) throw new IOException("La demostración requiere una base vacía"); r.guardar(demostracion()); System.out.println("Datos ficticios de demostración creados"); }
            case "respaldo" -> { if(args.length!=4) throw new IllegalArgumentException("respaldo base salida.sql salida.zip"); new RepositorioJdbc(base).respaldo(Path.of(args[2]),Path.of(args[3])); System.out.println("Respaldo SQL y ZIP completos"); }
            case "restaurar" -> {
                if(args.length!=3) throw new IllegalArgumentException("restaurar base_nueva entrada.sql");
                if(Files.exists(Path.of(base.toAbsolutePath()+".mv.db"))) throw new IOException("La restauración exige una base nueva; no sobrescribe datos existentes");
                try(Connection c=new ConexionBD(base).abrir(); Reader lector=Files.newBufferedReader(Path.of(args[2]),StandardCharsets.UTF_8)) { RunScript.execute(c,lector); }
                new RepositorioJdbc(base).cargar(); System.out.println("Respaldo restaurado y leído correctamente");
            }
            default -> throw new IllegalArgumentException("Comando desconocido");
        }
    }
    static EstadoDatos demostracion() {
        EstadoDatos e=new EstadoDatos();
        e.participantes.put("P1",new Participante("P1","Ana","Pérez","10000001",16,"5to","987654321"));
        e.participantes.put("P2",new Participante("P2","Luis","Díaz","10000002",17,"5to"));
        e.docentes.put("D1",new Docente("D1","Rosa","López","20000001","Ciencias"));
        e.expositores.put("E1",new Expositor("E1","Juan","Ruiz","30000001","Educación"));
        e.temas.put("M1",new Tema("M1","Aprendizaje digital","Uso educativo de herramientas"));
        e.talleres.put("T1",new Taller("T1","Aprender con tecnología","Taller de demostración con datos ficticios",LocalDateTime.of(2026,12,1,9,0),LocalDateTime.of(2026,12,1,10,0),20,"M1","D1","E1"));
        e.inscripciones.put("T1:P1",new Inscripcion("T1","P1",Inscripcion.Asistencia.PRESENTE,18));
        e.inscripciones.put("T1:P2",new Inscripcion("T1","P2",Inscripcion.Asistencia.PENDIENTE,null));
        e.agendas.put("T1:1",new Agenda("T1",1,"Introducción y dinámica"));
        e.materiales.put("MAT1",new Material("MAT1","T1","Guía del taller","https://example.org/guia"));
        e.preguntas.put("Q1",new Pregunta("Q1","¿Qué identifica de forma única una inscripción?","El nombre","El par taller y participante","La edad",2));
        e.preguntasTaller.put("T1:Q1",new PreguntaTaller("T1","Q1"));
        e.respuestas.put("T1:P1:Q1",new Respuesta("T1","P1","Q1",2));
        e.satisfacciones.put("T1:P1",new Satisfaccion("T1","P1",5,"Actividad de demostración"));
        return e;
    }
}
