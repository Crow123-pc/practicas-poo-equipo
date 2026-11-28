# Gestión de talleres educativos T4

Versión nueva del proyecto de POO. La entrega T3 sigue en `bienestar-digital/`; este proyecto amplía el alcance a talleres educativos de distintos temas. La interfaz muestra la I. E. Toribio Casanova, institución de la actividad de campo. Las iniciales «TC» son un emblema neutro, no el logo oficial.

Rama de entrega: https://github.com/Crow123-pc/practicas-poo-equipo/tree/codex/t4-proyecto-final/talleres-educativos-t4

## Archivos para la entrega

- `docs/Informe_Proyecto_Final_T4.pdf`: informe listo para lectura. El `.docx` del mismo nombre es editable.
- `docs/Historias_de_usuario_T4.xlsx`: plantilla del curso con 40 HU y 80 criterios. RF01 a RF30 están implementados; RF31 a RF40 están planificados.
- `docs/Diagrama_de_clases_T4.pdf`: modelo del dominio. También se incluye el SVG editable y una explicación de sus relaciones.
- `docs/Ishikawa_T4.png`: causas de diseño del problema.
- `docs/Guia_sustentacion_T4.md`: recorrido y ubicación de cada parte del código.
- `docs/ejecucion_pruebas_t4.txt`: compilación y resultado de 85 escenarios automáticos, incluidos 60 de aceptación.

## Abrir y ejecutar en NetBeans

1. Instalar o seleccionar JDK 17 o superior.
2. Abrir la carpeta `talleres-educativos-t4` como proyecto de NetBeans. Debe contener `build.xml`, `nbproject` y `src`.
3. Ejecutar el proyecto. La única clase de arranque es `talleres.Main`.
4. En el primer uso, crear una contraseña de al menos ocho caracteres. En los usos siguientes, ingresar esa contraseña.
5. Registrar al menos un tema, un docente y un expositor desde la pestaña **Talleres**; luego crear un taller. Los datos de demostración deben ser ficticios.
6. Registrar participantes, inscribirlos y marcar asistencia `PRESENTE` antes de registrar notas.

Desde terminal, dentro de la carpeta del proyecto:

```sh
ant clean jar pruebas
java -jar dist/talleres-educativos-t4.jar
```

Los datos se guardan en `datos/sistema_t4.csv` y la derivación de la contraseña en `datos/acceso.txt`. Esos archivos están excluidos de Git. La versión T4 usa otro formato de CSV y no modifica el archivo de la T3. El programa está pensado para una sola instancia local; la pantalla de acceso no cifra el archivo de datos ni reemplaza la seguridad del sistema operativo.

## Reglas principales

- Código y DNI son únicos. Dos personas pueden tener el mismo nombre y apellido.
- El DNI se introduce con ocho dígitos. No se solicita teléfono ni correo.
- Un taller tiene tema, docente, expositor, descripción, cupo e inicio y fin. El inicio debe ser anterior al fin.
- El título puede repetirse para otra edición con código y horario diferentes. Un expositor no puede aparecer en talleres con horarios que se cruzan.
- Cada inscripción identifica un participante y un taller. El cupo limita las inscripciones. Su asistencia puede ser `PENDIENTE`, `PRESENTE` o `AUSENTE`.
- La nota es de 0 a 20 y requiere asistencia `PRESENTE`.
- Cada cambio válido se guarda en CSV antes de actualizar el estado en memoria. Una importación con una fila inválida no confirma ninguna fila.

## Dónde está cada cosa

| Pregunta | Archivo |
| --- | --- |
| ¿Dónde inicia el programa? | `src/talleres/Main.java` |
| ¿Dónde se crea la pantalla de acceso? | `src/talleres/AccesoSwing.java` |
| ¿Dónde se crean las tres pestañas? | `src/talleres/VistaPrincipal.java` |
| ¿Dónde están las cajas de texto y botones? | `PanelParticipantes.java`, `PanelTalleres.java`, `PanelInscripciones.java` |
| ¿Dónde se ve el mensaje de error y el `try/catch` de los botones? | `src/talleres/AccionesUI.java` |
| ¿Dónde se validan DNI, edad, cupo, nota y horario? | `src/talleres/Validador.java` |
| ¿Dónde se rechazan duplicados, falta de cupo y cruces de horarios? | `src/talleres/ServicioTalleres.java` |
| ¿Dónde se leen y escriben los archivos? | `src/talleres/RepositorioCsv.java`, `ArchivoCsv.java` |
| ¿Dónde está la herencia? | `Persona.java` y sus subclases `Participante.java`, `Docente.java`, `Expositor.java` |
| ¿Dónde está la composición? | `Taller.java` crea y contiene `Horario.java` |

El diagrama del modelo está en `docs/diagrama_clases_t4.svg`; su explicación está en `docs/explicacion_diagrama.md`. Las pruebas reproducibles están en `pruebas/talleres/PruebasT4.java` y `PruebasAceptacionT4.java` y se ejecutan con `ant pruebas`.
