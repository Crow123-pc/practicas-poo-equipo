# Gestión de talleres educativos Evaluación Final

Proyecto Java 17 con Swing y base de datos H2 mediante SQL y JDBC. Administra participantes, talleres, docentes, expositores, temas, inscripciones, asistencia, notas y actividades educativas. La carpeta conserva su nombre `talleres-educativos-t4` para mantener el proyecto NetBeans; esta rama contiene la ampliación para la **Evaluación Final (EF)**.

Repositorio: https://github.com/Crow123-pc/practicas-poo-equipo/tree/codex/ef-proyecto-final/talleres-educativos-t4

## Abrir y ejecutar

1. Descomprimir el proyecto completo en una carpeta local con permiso de escritura.
2. Seleccionar JDK 17 o superior. Abrir esta carpeta en NetBeans: contiene `build.xml`, `nbproject`, `src` y `lib`.
3. Ejecutar **Limpiar y construir** y **Ejecutar proyecto**. La clase principal es `talleres.Main`.
4. Crear una contraseña propia de al menos ocho caracteres en el primer uso; no hay clave predefinida.
5. Registrar tema, docente y expositor; crear un taller; registrar e inscribir participantes. Usar datos ficticios para la demostración.

Desde terminal dentro de esta carpeta:

```sh
ant clean jar pruebas
java -jar dist/talleres-educativos-t4.jar
```

El controlador `lib/h2-2.3.232.jar` está incluido. El JAR requiere la carpeta vecina `dist/lib`. H2 es embebido: no exige instalar servidor SQL ni conexión a internet. La base se crea en `datos/sistema_ef.mv.db`; la configuración de acceso en `datos/acceso.txt`. Las rutas se resuelven desde el directorio de ejecución.

## Documentos y base de datos

- `docs/EF/`: informe Word, copia PDF, plantilla Excel y diagramas de la EF.
- `docs/EF_GUIA_Y_MANUALES.md`: instalación, ejecución, respaldo, uso y defensa técnica.
- `docs/EF_GUION_VIDEO.md`: guion para la grabación real de los cuatro integrantes, máximo diez minutos. Deben añadir su MP4.
- `base_datos/`: esquema, datos ficticios, respaldos e instrucciones de restauración.
- `lib/`: H2 y su información de origen y licencia.
- `pruebas/talleres/`: verificaciones de dominio, aceptación, formato, JDBC y respaldo.

Los documentos T4 conservados en `docs/` son antecedentes. Para esta evaluación se utiliza **docs/EF**. El ZIP organiza las copias en informe, historias, software, base de datos, diagramas, manuales, video y evidencias.

## Reglas y flujo

- Código y DNI identifican cada persona; el DNI usa ocho dígitos y es único. Se admiten nombres y apellidos iguales.
- El taller exige descripción, tema, docente, expositor, cupo e inicio y fin. El inicio debe ser anterior al fin; un expositor no puede tener horarios cruzados.
- La inscripción exige registros existentes y cupo; no se repite el mismo par.
- Asistencia y nota pertenecen a la inscripción. La nota admite enteros de 0 a 20 y requiere `PRESENTE`.
- Agenda, materiales y preguntas se abren desde Talleres. Respuestas, autoevaluación, satisfacción y constancias desde Inscripciones y resultados.
- CSV se conserva para intercambio; la persistencia normal es SQL mediante JDBC.
- La clave restringe la interfaz y no cifra los archivos. Uso previsto: una instancia local.

## Dónde está cada parte

| Parte | Archivo |
| --- | --- |
| Arranque | `Main.java` |
| Ventanas y pestañas | `AccesoSwing.java`, `VistaPrincipal.java` |
| Diseño de la portada y fotografía | `EstiloAcceso.java`, `PanelInstitucional.java`, `recursos/` |
| Campos, etiquetas y tablas | `ComponentesUI.java`, `Panel*.java` |
| Eventos, try/catch y mensajes | `AccionesUI.boton`, `AccesoSwing.ingresar` |
| Formatos y rangos | `Validador.java`, `ComponentesUI.fechaHora` |
| Casos de uso y reglas | `ServicioTalleres.java` |
| Conexión y SQL | `ConexionBD.java`, `RepositorioJdbc.java` |
| Herencia | `Persona`, `Participante`, `Docente`, `Expositor` |
| Composición | `Taller` crea su `Horario` |
| Actividades educativas | `Agenda`, `Material`, `PreguntaTaller`, `Respuesta`, `Satisfaccion` |

La portada usa la I. E. Toribio Casanova López, Cajamarca, como contexto de campo. Tiene un panel fotográfico, formulario de acceso y opción **Mostrar contraseña**. La foto está incluida en el JAR y se muestra sin conexión a Internet. La configuración inicial pide confirmar la clave; las aperturas posteriores solicitan solamente la contraseña.

La fotografía referencial fue publicada por [Agencia Andina en 2015](https://andina.pe/agencia/noticia-cajamarca-investigan-a-autoridades-deficiencias-construccion-colegio-549617.aspx). Su procedencia se registra en `src/talleres/recursos/FUENTES.txt`. “TC” es un emblema tipográfico del proyecto. El programa es un prototipo académico y no se afirma una instalación real en la institución.
