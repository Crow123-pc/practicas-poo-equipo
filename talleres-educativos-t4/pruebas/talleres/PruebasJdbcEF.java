package talleres;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.List;

/** Integración contra una base H2 real en carpeta temporal; no usa datos personales. */
public final class PruebasJdbcEF {
    private static int total;
    private static void si(boolean valor) { if(!valor) throw new AssertionError("Resultado JDBC inesperado"); total++; }
    public static void main(String[] args) throws Exception {
        Path carpeta=Files.createTempDirectory("jdbc-ef-"); Path base=carpeta.resolve("sistema");
        RepositorioJdbc r=new RepositorioJdbc(base); EstadoDatos e=GestionBaseDatos.demostracion(); r.guardar(e);
        EstadoDatos recuperado=new RepositorioJdbc(base).cargar();
        si(recuperado.participantes.size()==2 && recuperado.talleres.size()==1);
        si(recuperado.agendas.size()==1 && recuperado.materiales.size()==1 && recuperado.respuestas.size()==1 && recuperado.satisfacciones.size()==1);
        si(r.participantesPorGrado("5TO").size()==2);
        si(r.participantesPorGrado("5to' OR 1=1 --").isEmpty());
        List<RepositorioJdbc.ResultadoTaller> filas=r.resultadosTaller("T1");
        si(filas.size()==2 && filas.stream().anyMatch(x->x.nombreCompleto().equals("Ana Pérez") && x.nota()==18));
        e.participantes.put("P2",new Participante("P2","Luis Alberto","Díaz","10000002",17,"4to"));
        e.talleres.put("T1",new Taller("T1","Título actualizado","Descripción actualizada",e.talleres.get("T1").horario().inicio(),e.talleres.get("T1").horario().fin(),25,"M1","D1","E1"));
        r.guardar(e); EstadoDatos actualizado=r.cargar();
        si(actualizado.participantes.get("P2").nombre().equals("Luis Alberto") && actualizado.talleres.get("T1").cupo()==25);
        EstadoDatos invalido=e.copia(); invalido.temas.put("M2",new Tema("M2","Aprendizaje digital","Duplicado SQL"));
        try { r.guardar(invalido); throw new AssertionError("No rechazó UNIQUE"); } catch(java.io.IOException esperado) { si(r.cargar().temas.size()==1); }
        try(Connection c=new ConexionBD(base).abrir(); PreparedStatement p=c.prepareStatement("INSERT INTO inscripcion(taller_codigo,participante_codigo,asistencia) VALUES(?,?,?)")) {
            p.setString(1,"T0");p.setString(2,"P1");p.setString(3,"PRESENTE");
            try { p.executeUpdate();throw new AssertionError("No rechazó FK"); } catch(SQLException esperado) { si(esperado.getSQLState().startsWith("23")); }
        }
        Path sql=carpeta.resolve("respaldo.sql"),zip=carpeta.resolve("respaldo.zip");r.respaldo(sql,zip);
        si(Files.size(sql)>0 && Files.size(zip)>0);
        Path restaurada=carpeta.resolve("nueva"); GestionBaseDatos.main(new String[]{"restaurar",restaurada.toString(),sql.toString()});
        EstadoDatos copia=new RepositorioJdbc(restaurada).cargar();
        si(copia.participantes.get("P2").nombre().equals("Luis Alberto") && copia.respuestas.size()==1);
        e.inscripciones.remove("T1:P2");e.participantes.remove("P2");r.guardar(e); si(r.cargar().participantes.size()==1);
        e.respuestas.clear();e.satisfacciones.clear();e.inscripciones.clear();e.agendas.clear();e.materiales.clear();e.preguntasTaller.clear();e.talleres.clear();r.guardar(e);si(r.cargar().talleres.isEmpty());
        System.out.println("RESULTADO JDBC EF: "+total+" comprobaciones conformes (CRUD, JOIN, filtro, parámetros, rollback, FK y restauración).");
    }
}
