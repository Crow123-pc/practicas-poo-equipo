# Guion de grabación del proyecto final

Duración propuesta: 9 minutos y 30 segundos. Límite oficial: 10 minutos. Este archivo prepara una grabación; no es el video entregable. Se requiere que los cuatro integrantes participen con su voz real y que el archivo final pueda reproducirse completo.

## Preparación

1. Graben la pantalla con texto legible, resolución 1920 × 1080 o equivalente, audio comprensible y sin notificaciones.
2. Usen datos ficticios y una base de demostración. Tengan anotados los códigos, la contraseña de prueba y el horario que van a mostrar.
3. Descompriman la entrega, construyan el proyecto y ensayen el flujo antes de grabar. Mantengan lista una copia de respaldo de los datos de prueba.
4. Cada integrante debe decir su nombre al comenzar su intervención. Pueden aparecer en cámara o mediante una presentación breve con su voz y su nombre; confirmen si el docente exige cámara.
5. Exporten el resultado a MP4 o a otro formato que Blackboard acepte. Reproduzcan el archivo final en otra computadora y comprueben duración, voz e imagen antes de subirlo.

## Distribución sugerida

Esta distribución organiza el video. No atribuye retrospectivamente autoría o porcentajes de trabajo a sus integrantes.

| Tiempo | Participante | Acción visible | Contenido que debe explicar |
| --- | --- | --- | --- |
| 00:00 a 00:35 | Mario Antonio Saucedo Guerrero | Portada del proyecto y nombres del equipo. | Nombre, curso, problema de organización de talleres y propósito de la solución. |
| 00:35 a 01:20 | Mario | Abrir el proyecto y ejecutar el JAR o NetBeans. | Java 17, controlador H2 incluido, ruta del proyecto y funcionamiento local. |
| 01:20 a 02:20 | Aldo Smith Huaman Orbegozo | Acceso, menú lateral y sección Participantes. | Código y DNI únicos, homónimos permitidos, teléfono opcional, registro y actualización. |
| 02:20 a 03:30 | Diego Gustavo Marin Martos | Catálogos y creación de taller. | Tema, docente, expositor, descripción, cupo y horario; rechazo de fechas invertidas. |
| 03:30 a 04:45 | Ronaldo Edwin Tanta Luicho | Inscripción y resultados. | Inscripción única, cupos, asistencia por taller y nota válida; intento con nota 21. |
| 04:45 a 05:35 | Diego | Agenda, recurso y pregunta de evaluación. | Cómo se relaciona el contenido complementario con la edición de taller. |
| 05:35 a 06:20 | Ronaldo | Respuesta, resultado, satisfacción o constancia. | Reglas de evaluación, persistencia del resultado y condición de asistencia para constancia. |
| 06:20 a 07:25 | Aldo | Código de `RepositorioJdbc`, consulta y base. | `PreparedStatement`, filtro/`JOIN`, claves, transacción y manejo de errores; relación con la acción mostrada. |
| 07:25 a 08:10 | Mario | Diagrama del dominio y archivos Java. | Herencia desde `Persona`, composición `Taller`–`Horario` y asociaciones de `Inscripcion`; separación de interfaz, servicio y repositorio. |
| 08:10 a 08:40 | Mario | Carpeta de respaldo y comando probado. | Qué se guarda, cómo restaurar una copia en otra ruta y cómo se entrega el sistema. |
| 08:40 a 09:30 | Los cuatro | Cierre con una reflexión breve de cada uno. | Aprendizajes de Git, POO, Swing, SQL/JDBC y pruebas; una limitación real y una mejora futura. |

## Texto de apoyo

Adapten estas ideas a su forma de hablar y a lo que comprendan. Durante la sustentación deben poder explicarlas sin leer el guion.

**Presentación de Mario.** «Somos el equipo del proyecto Sistema de gestión de talleres educativos. La aplicación permite preparar actividades, registrar participantes, controlar cupos e inscripciones y conservar resultados. La versión final amplía el proyecto anterior y usa una base SQL H2 a través de JDBC. Vamos a mostrar un recorrido completo y algunas validaciones».

**Participantes por Aldo.** «Cada participante tiene código, nombre, apellido, DNI, edad y grado. Nombre y apellido pueden coincidir entre personas; la identidad se distingue por DNI y código. Cuando intento repetir un DNI, el servicio rechaza el registro y conserva lo anterior. La interfaz captura ese error y muestra el mensaje».

**Talleres por Diego.** «Antes de programar una edición registro el tema y sus responsables. El taller incluye descripción, cupo y horario de inicio y fin. Puedo reutilizar un título en otra edición con un código propio. El sistema comprueba que el inicio sea anterior al fin y que un expositor no tenga horarios superpuestos».

**Inscripciones por Ronaldo.** «La inscripción relaciona una persona con un taller. Aquí se guarda su asistencia y su nota porque una misma persona puede tener resultados distintos en cada actividad. Se evita repetir el par y superar los cupos. La nota es un entero de cero a veinte y requiere asistencia presente».

**Persistencia por Aldo.** «El evento llama al servicio. El servicio valida la propuesta y solicita guardarla al repositorio JDBC. Los valores se pasan como parámetros; la conexión y los resultados se cierran al terminar. Las tablas usan claves y restricciones para conservar las relaciones. Cuando una operación falla se revierte la transacción y la interfaz comunica la causa».

**Diseño por Mario.** «Participante, Docente y Expositor heredan la identidad común de Persona. Taller crea y contiene un Horario. Inscripcion vincula participante y taller, y su asistencia es un estado de esa relación. Las ventanas se encargan de interactuar con el usuario; el servicio reúne los casos de uso y el repositorio se encarga de SQL».

## Reflexión final de los cuatro

- Mario puede explicar qué aprendió al organizar el proyecto y corregir el modelo de clases, usando un ejemplo que pueda demostrar.
- Aldo puede comentar la diferencia entre guardar datos y asegurar integridad con SQL, parámetros y transacciones.
- Diego puede explicar cómo una validación de fecha o de catálogo evita un registro incoherente y mejora la interfaz.
- Ronaldo puede comentar cómo los casos válidos y de error permitieron revisar los resultados y qué ampliaría después.

Las intervenciones anteriores son sugerencias para preparar la exposición, no declaraciones de trabajo ya realizado. Cada persona debe usar una reflexión propia y comprender cualquier módulo porque el docente puede preguntar sobre todo el proyecto.

## Comprobación antes de subir

| Comprobación | Qué revisar |
| --- | --- |
| Duración | La reproducción completa no supera 10:00. |
| Participación | Se identifica y se escucha a los cuatro integrantes. |
| Presentación | Se entiende el problema, objetivo y alcance del sistema. |
| Funcionamiento | Se observan operaciones reales y al menos una validación. |
| Explicación técnica | Se relacionan interfaz, reglas, modelo y SQL/JDBC. |
| Reflexión | Todos aportan un aprendizaje concreto. |
| Integridad del archivo | Abre en otra PC, audio claro, texto visible y exportación completa. |
| Entrega | El MP4 real queda en la carpeta de video o se adjunta a Blackboard según el límite de la plataforma. |

Estado de este entregable al preparar el paquete: **guion disponible; video pendiente de grabación por el equipo**. No se debe cambiar ese estado a completado hasta disponer del archivo real y revisarlo.
