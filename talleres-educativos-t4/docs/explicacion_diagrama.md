# Diagrama de clases T4

El diagrama principal muestra **solo el modelo del problema**. Las ventanas Swing, `Main`, el servicio, la clase de CSV y los componentes gráficos pertenecen a la arquitectura técnica y se explican por separado. Esto evita confundir entidades del taller con herramientas de interfaz.

| Relación | Clases | Por qué corresponde |
| --- | --- | --- |
| Herencia | `Participante`, `Docente` y `Expositor` heredan de `Persona` | Los tres son personas con código, nombre, apellido y DNI; cada subtipo añade datos propios. El triángulo vacío apunta a `Persona`. |
| Composición | `Taller` contiene `Horario` | `Taller` crea su horario en el constructor y este no tiene código ni vida independiente dentro del sistema. El rombo lleno va junto a `Taller`. |
| Asociación | `Taller` con `Tema`, `Docente` y `Expositor` | El taller guarda sus códigos y el servicio comprueba que existan. Esos objetos pueden existir antes y después de un taller. |
| Asociación | `Inscripcion` con `Taller` y `Participante` | Una inscripción identifica exactamente un taller y un participante por sus códigos. Cada uno puede aparecer en muchas inscripciones. |

`Asistencia` se conserva como valor `PENDIENTE`, `PRESENTE` o `AUSENTE` **dentro de `Inscripcion`**, no como entidad principal independiente. Esto permite que la misma persona esté presente en un taller y ausente en otro. La nota también pertenece a esa inscripción; solo se registra si la asistencia es `PRESENTE` y está entre 0 y 20.

No se fuerza una agregación entre clases del dominio. Las relaciones con `Tema`, `Docente` y `Expositor` son asociaciones porque el taller no es dueño de su ciclo de vida. `ServicioTalleres` administra las colecciones, pero queda fuera del diagrama del dominio; en el código es la capa de reglas y casos de uso.

El término «MBC» mencionado de memoria por el estudiante no se adopta como nombre de un patrón sin una definición del docente. La separación implementada es observable: ventanas para interacción, `ServicioTalleres` para reglas, clases de dominio para datos y `RepositorioCsv` para persistencia.
