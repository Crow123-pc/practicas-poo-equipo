package talleres;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import org.h2.tools.RunScript;

/** Acceso SQL real: conexiones cerradas, parámetros, claves foráneas y transacción. */
public final class RepositorioJdbc {
    private final ConexionBD conexiones;
    public RepositorioJdbc(Path archivo) throws IOException {
        conexiones = new ConexionBD(archivo);
        try (Connection c = conexiones.abrir(); var entrada = RepositorioJdbc.class.getResourceAsStream("esquema.sql")) {
            if (entrada == null) throw new IOException("No se encuentra el esquema SQL en la aplicación");
            RunScript.execute(c, new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (SQLException e) { throw fallo(e); }
    }
    public Path archivo() { return conexiones.archivo(); }
    private static IOException fallo(SQLException e) {
        return new IOException("No se pudo completar la operación en la base de datos. "
                + "Revise el archivo, sus permisos y las relaciones de los datos (código " + e.getSQLState() + ").", e);
    }
    private static String clave(Object... valores) { return String.join(":", Arrays.stream(valores).map(String::valueOf).toList()); }
    private static Integer nota(ResultSet r, String columna) throws SQLException { int n=r.getInt(columna); return r.wasNull() ? null : n; }
    private static Participante participante(ResultSet r) throws SQLException { return new Participante(r.getString("codigo"),r.getString("nombre"),r.getString("apellido"),r.getString("dni"),r.getInt("edad"),r.getString("grado"),r.getString("telefono")); }

    public EstadoDatos cargar() throws IOException {
        EstadoDatos e=new EstadoDatos();
        try (Connection c=conexiones.abrir(); Statement s=c.createStatement()) {
            try(ResultSet r=s.executeQuery("SELECT * FROM persona ORDER BY tipo,codigo")) { while(r.next()) {
                String id=r.getString("codigo");
                switch(r.getString("tipo")) {
                    case "P" -> e.participantes.put(id,participante(r));
                    case "D" -> e.docentes.put(id,new Docente(id,r.getString("nombre"),r.getString("apellido"),r.getString("dni"),r.getString("area")));
                    case "E" -> e.expositores.put(id,new Expositor(id,r.getString("nombre"),r.getString("apellido"),r.getString("dni"),r.getString("especialidad")));
                    default -> throw new IOException("Tipo de persona desconocido");
                }
            }}
            try(ResultSet r=s.executeQuery("SELECT * FROM tema ORDER BY codigo")) { while(r.next()) { Tema v=new Tema(r.getString("codigo"),r.getString("nombre"),r.getString("descripcion")); e.temas.put(v.codigo(),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM taller ORDER BY codigo")) { while(r.next()) { Taller v=new Taller(r.getString("codigo"),r.getString("titulo"),r.getString("descripcion"),r.getTimestamp("inicio").toLocalDateTime(),r.getTimestamp("fin").toLocalDateTime(),r.getInt("cupo"),r.getString("tema_codigo"),r.getString("docente_codigo"),r.getString("expositor_codigo")); e.talleres.put(v.codigo(),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM inscripcion ORDER BY taller_codigo,participante_codigo")) { while(r.next()) { Inscripcion v=new Inscripcion(r.getString("taller_codigo"),r.getString("participante_codigo"),Inscripcion.Asistencia.valueOf(r.getString("asistencia")),nota(r,"nota")); e.inscripciones.put(clave(v.tallerCodigo(),v.participanteCodigo()),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM agenda ORDER BY taller_codigo,orden")) { while(r.next()) { Agenda v=new Agenda(r.getString("taller_codigo"),r.getInt("orden"),r.getString("actividad")); e.agendas.put(clave(v.tallerCodigo(),v.orden()),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM material ORDER BY codigo")) { while(r.next()) { Material v=new Material(r.getString("codigo"),r.getString("taller_codigo"),r.getString("nombre"),r.getString("recurso")); e.materiales.put(v.codigo(),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM pregunta ORDER BY codigo")) { while(r.next()) { Pregunta v=new Pregunta(r.getString("codigo"),r.getString("enunciado"),r.getString("opcion_a"),r.getString("opcion_b"),r.getString("opcion_c"),r.getInt("correcta")); e.preguntas.put(v.codigo(),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM pregunta_taller ORDER BY taller_codigo,pregunta_codigo")) { while(r.next()) { PreguntaTaller v=new PreguntaTaller(r.getString("taller_codigo"),r.getString("pregunta_codigo")); e.preguntasTaller.put(clave(v.tallerCodigo(),v.preguntaCodigo()),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM respuesta ORDER BY taller_codigo,participante_codigo,pregunta_codigo")) { while(r.next()) { Respuesta v=new Respuesta(r.getString("taller_codigo"),r.getString("participante_codigo"),r.getString("pregunta_codigo"),r.getInt("alternativa")); e.respuestas.put(clave(v.tallerCodigo(),v.participanteCodigo(),v.preguntaCodigo()),v); }}
            try(ResultSet r=s.executeQuery("SELECT * FROM satisfaccion ORDER BY taller_codigo,participante_codigo")) { while(r.next()) { Satisfaccion v=new Satisfaccion(r.getString("taller_codigo"),r.getString("participante_codigo"),r.getInt("puntuacion"),r.getString("comentario")); e.satisfacciones.put(clave(v.tallerCodigo(),v.participanteCodigo()),v); }}
            return e;
        } catch(SQLException ex) { throw fallo(ex); }
        catch(IllegalArgumentException ex) { throw new IOException("Datos SQL inválidos: " + ex.getMessage(),ex); }
    }

    /** Tabla de escritura: primeros n campos forman su clave primaria. */
    private record Tabla(String nombre, String[] columnas,int claves,List<Object[]> filas) { }
    private static List<Tabla> tablas(EstadoDatos e) {
        List<Tabla> t=new ArrayList<>(); List<Object[]> p=new ArrayList<>();
        e.participantes.values().forEach(v->p.add(new Object[]{"P",v.codigo(),v.nombre(),v.apellido(),v.dni(),v.edad(),v.grado(),null,null,v.telefono()}));
        e.docentes.values().forEach(v->p.add(new Object[]{"D",v.codigo(),v.nombre(),v.apellido(),v.dni(),null,null,v.area(),null,""}));
        e.expositores.values().forEach(v->p.add(new Object[]{"E",v.codigo(),v.nombre(),v.apellido(),v.dni(),null,null,null,v.especialidad(),""}));
        t.add(new Tabla("persona","tipo,codigo,nombre,apellido,dni,edad,grado,area,especialidad,telefono".split(","),2,p));
        t.add(new Tabla("tema","codigo,nombre,descripcion".split(","),1,e.temas.values().stream().map(v->new Object[]{v.codigo(),v.nombre(),v.descripcion()}).toList()));
        t.add(new Tabla("taller","codigo,titulo,descripcion,inicio,fin,cupo,tema_codigo,docente_codigo,expositor_codigo".split(","),1,e.talleres.values().stream().map(v->new Object[]{v.codigo(),v.titulo(),v.descripcion(),Timestamp.valueOf(v.horario().inicio()),Timestamp.valueOf(v.horario().fin()),v.cupo(),v.temaCodigo(),v.docenteCodigo(),v.expositorCodigo()}).toList()));
        t.add(new Tabla("inscripcion","taller_codigo,participante_codigo,asistencia,nota".split(","),2,e.inscripciones.values().stream().map(v->new Object[]{v.tallerCodigo(),v.participanteCodigo(),v.asistencia().name(),v.nota()}).toList()));
        t.add(new Tabla("agenda","taller_codigo,orden,actividad".split(","),2,e.agendas.values().stream().map(v->new Object[]{v.tallerCodigo(),v.orden(),v.actividad()}).toList()));
        t.add(new Tabla("material","codigo,taller_codigo,nombre,recurso".split(","),1,e.materiales.values().stream().map(v->new Object[]{v.codigo(),v.tallerCodigo(),v.nombre(),v.recurso()}).toList()));
        t.add(new Tabla("pregunta","codigo,enunciado,opcion_a,opcion_b,opcion_c,correcta".split(","),1,e.preguntas.values().stream().map(v->new Object[]{v.codigo(),v.enunciado(),v.opcionA(),v.opcionB(),v.opcionC(),v.correcta()}).toList()));
        t.add(new Tabla("pregunta_taller","taller_codigo,pregunta_codigo".split(","),2,e.preguntasTaller.values().stream().map(v->new Object[]{v.tallerCodigo(),v.preguntaCodigo()}).toList()));
        t.add(new Tabla("respuesta","taller_codigo,participante_codigo,pregunta_codigo,alternativa".split(","),3,e.respuestas.values().stream().map(v->new Object[]{v.tallerCodigo(),v.participanteCodigo(),v.preguntaCodigo(),v.alternativa()}).toList()));
        t.add(new Tabla("satisfaccion","taller_codigo,participante_codigo,puntuacion,comentario".split(","),2,e.satisfacciones.values().stream().map(v->new Object[]{v.tallerCodigo(),v.participanteCodigo(),v.puntuacion(),v.comentario()}).toList()));
        return t;
    }
    private static String donde(Tabla t) { return String.join(" AND ",Arrays.stream(t.columnas()).limit(t.claves()).map(x->x+"=?").toList()); }
    private static void parametros(PreparedStatement p,Object[] fila,int inicio,int fin,int desde) throws SQLException { for(int i=inicio;i<fin;i++) p.setObject(desde+i-inicio,fila[i]); }
    private static Map<String,Object[]> claves(Connection c,Tabla t) throws SQLException {
        Map<String,Object[]> resultado=new LinkedHashMap<>();
        try(Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT "+String.join(",",Arrays.copyOf(t.columnas(),t.claves()))+" FROM "+t.nombre())) {
            while(r.next()) { Object[] a=new Object[t.claves()]; for(int i=0;i<a.length;i++) a[i]=r.getObject(i+1); resultado.put(clave(a),a); }
        } return resultado;
    }
    public void guardar(EstadoDatos e) throws IOException {
        List<Tabla> tablas=tablas(e);
        try(Connection c=conexiones.abrir()) {
            c.setAutoCommit(false);
            try {
                // Primero retirar relaciones eliminadas para respetar las claves foráneas.
                List<Tabla> inversas=new ArrayList<>(tablas); Collections.reverse(inversas);
                for(Tabla t:inversas) {
                    Set<String> conservar=new HashSet<>(); for(Object[] a:t.filas()) conservar.add(clave(Arrays.copyOf(a,t.claves())));
                    try(PreparedStatement borrar=c.prepareStatement("DELETE FROM "+t.nombre()+" WHERE "+donde(t))) {
                        for(var par:claves(c,t).entrySet()) if(!conservar.contains(par.getKey())) { parametros(borrar,par.getValue(),0,t.claves(),1); borrar.executeUpdate(); }
                    }
                }
                // Crear y actualizar las entidades en orden padre a hijo. Los valores siempre son parámetros.
                for(Tabla t:tablas) {
                    Set<String> existentes=claves(c,t).keySet();
                    String insertar="INSERT INTO "+t.nombre()+" ("+String.join(",",t.columnas())+") VALUES ("+String.join(",",Collections.nCopies(t.columnas().length,"?"))+")";
                    String asignaciones=String.join(",",Arrays.stream(t.columnas()).skip(t.claves()).map(x->x+"=?").toList());
                    try(PreparedStatement alta=c.prepareStatement(insertar); PreparedStatement cambio=asignaciones.isEmpty()?null:c.prepareStatement("UPDATE "+t.nombre()+" SET "+asignaciones+" WHERE "+donde(t))) {
                        for(Object[] a:t.filas()) {
                            if(existentes.contains(clave(Arrays.copyOf(a,t.claves())))) {
                                if(cambio!=null) { parametros(cambio,a,t.claves(),a.length,1); parametros(cambio,a,0,t.claves(),a.length-t.claves()+1); cambio.executeUpdate(); }
                            } else { parametros(alta,a,0,a.length,1); alta.executeUpdate(); }
                        }
                    }
                }
                c.commit();
            } catch(SQLException ex) { c.rollback(); throw ex; }
        } catch(SQLException ex) { throw fallo(ex); }
    }

    /** Filtro ejecutado en SQL desde la sección Participantes. */
    public List<Participante> participantesPorGrado(String grado) throws IOException {
        List<Participante> lista=new ArrayList<>();
        try(Connection c=conexiones.abrir(); PreparedStatement p=c.prepareStatement("SELECT * FROM persona WHERE tipo='P' AND LOWER(grado)=LOWER(?) ORDER BY codigo")) {
            p.setString(1,grado); try(ResultSet r=p.executeQuery()) { while(r.next()) lista.add(participante(r)); } return lista;
        } catch(SQLException ex) { throw fallo(ex); }
    }
    public record ResultadoTaller(String tallerCodigo,String titulo,String participanteCodigo,String nombreCompleto,Inscripcion.Asistencia asistencia,Integer nota) { }
    /** JOIN entre tres tablas reales para el reporte de inscritos. */
    public List<ResultadoTaller> resultadosTaller(String codigo) throws IOException {
        List<ResultadoTaller> lista=new ArrayList<>();
        String sql="SELECT t.codigo AS taller,t.titulo,p.codigo AS participante,p.nombre,p.apellido,i.asistencia,i.nota FROM inscripcion i JOIN taller t ON t.codigo=i.taller_codigo JOIN persona p ON p.codigo=i.participante_codigo AND p.tipo='P' WHERE t.codigo=? ORDER BY p.apellido,p.nombre,p.codigo";
        try(Connection c=conexiones.abrir(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,codigo); try(ResultSet r=p.executeQuery()) { while(r.next()) lista.add(new ResultadoTaller(r.getString("taller"),r.getString("titulo"),r.getString("participante"),r.getString("nombre")+" "+r.getString("apellido"),Inscripcion.Asistencia.valueOf(r.getString("asistencia")),nota(r,"nota"))); } return lista;
        } catch(SQLException ex) { throw fallo(ex); }
    }
    public void respaldo(Path sql,Path zip) throws IOException {
        try(Connection c=conexiones.abrir(); Statement s=c.createStatement()) {
            java.nio.file.Files.createDirectories(sql.toAbsolutePath().getParent()); java.nio.file.Files.createDirectories(zip.toAbsolutePath().getParent());
            s.execute("SCRIPT TO '"+sql.toAbsolutePath().toString().replace("'","''")+"'");
            s.execute("BACKUP TO '"+zip.toAbsolutePath().toString().replace("'","''")+"'");
        } catch(SQLException ex) { throw fallo(ex); }
    }
}
