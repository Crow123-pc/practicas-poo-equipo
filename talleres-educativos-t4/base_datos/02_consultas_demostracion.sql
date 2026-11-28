-- Consultas que se pueden explicar durante la sustentación con H2 Shell.
-- El filtro parametrizado equivalente está en RepositorioJdbc.participantesPorGrado.
SELECT codigo,nombre,apellido,dni,grado FROM persona WHERE tipo='P' AND LOWER(grado)=LOWER('5to') ORDER BY codigo;
-- JOIN de inscripción, taller y participante. La aplicación usa parámetros ?, no concatena entradas.
SELECT t.codigo,t.titulo,p.codigo AS participante,p.nombre,p.apellido,i.asistencia,i.nota
FROM inscripcion i JOIN taller t ON t.codigo=i.taller_codigo
JOIN persona p ON p.codigo=i.participante_codigo AND p.tipo='P'
WHERE t.codigo='T1' ORDER BY p.apellido,p.nombre;
-- Conteo real de cupos ocupados por taller.
SELECT t.codigo,t.titulo,t.cupo,COUNT(i.participante_codigo) AS inscritos,t.cupo-COUNT(i.participante_codigo) AS disponibles
FROM taller t LEFT JOIN inscripcion i ON i.taller_codigo=t.codigo GROUP BY t.codigo,t.titulo,t.cupo;
