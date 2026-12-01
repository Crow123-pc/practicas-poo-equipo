# Manual de instalación ejecución uso y sustentación

Sistema de gestión de talleres educativos · Evaluación Final de Técnicas de Programación Orientada a Objetos · 2026 II

Este manual acompaña el código fuente y el respaldo de la base de datos de la EF. Sus instrucciones parten de la carpeta `talleres-educativos-t4`, que contiene `build.xml`, `nbproject`, `src`, `lib` y `base_datos`. Las rutas de terminal que aparecen a continuación se ejecutan **dentro de esa carpeta**. El sistema administra talleres de diferentes temas para un coordinador local y conserva los datos mediante SQL y JDBC en H2.

## 1 Contenido y requisitos

| Elemento | Propósito |
| --- | --- |
| Código fuente `src/talleres` | Modelo de dominio, reglas, interfaz y persistencia. |
| Proyecto `build.xml` y `nbproject` | Abrir, compilar y ejecutar con NetBeans o Ant. |
| `lib/h2-2.3.232.jar` | Controlador JDBC y motor H2 incorporados en la entrega. |
| `base_datos` | Scripts y respaldos para crear o recuperar la base de demostración. |
| `pruebas/talleres` | Comprobaciones reproducibles con datos ficticios. |
| `docs` | Informe, historias, diagramas, evidencias y guion del video. |

Se requiere un JDK 17 o superior y un escritorio gráfico para usar Swing. NetBeans permite abrir el proyecto y ejecutar sus tareas; para la alternativa de terminal se requiere Apache Ant. La base H2 funciona dentro del proceso Java y no exige instalar un servidor MySQL ni abrir un puerto de red. El controlador se incluye para ejecutar la entrega sin descargar dependencias durante la sustentación. El equipo debe permitir escritura en la carpeta del proyecto y en `datos`.

## 2 Instalación desde cero en otra computadora

1. Copie y descomprima el ZIP completo en una carpeta local con permiso de escritura. Evite ejecutarlo dentro del compresor o desde una ubicación temporal del correo.
2. Compruebe la instalación de Java con `java -version` y `javac -version`. Ambos deben indicar una versión 17 o superior. Si el comando no existe, seleccione el JDK instalado en NetBeans o configure `JAVA_HOME` y `PATH` antes de continuar.
3. En NetBeans use **Archivo > Abrir proyecto** y seleccione `talleres-educativos-t4`. Seleccione el proyecto que contiene `build.xml`, no una carpeta superior del ZIP.
4. En las propiedades del proyecto confirme el JDK y que la biblioteca `lib/h2-2.3.232.jar` sea una referencia relativa existente. El archivo ya viene incluido.
5. Use **Limpiar y construir**. Debe generarse `dist/talleres-educativos-t4.jar` y su controlador dentro de `dist/lib`.
6. Use **Ejecutar proyecto**. La clase de inicio es `talleres.Main`.
7. En la primera apertura cree una contraseña de ocho caracteres o más y repítala. Es una clave elegida por el usuario: no hay una contraseña universal predefinida.
8. Después del ingreso aparece la ventana con **Participantes**, **Talleres**, e **Inscripciones y resultados**. La base local se crea en `datos/sistema_ef.mv.db` al abrir el servicio con la ruta base `datos/sistema_ef`.

Para una instalación vacía no es obligatorio restaurar los datos ficticios. El esquema se prepara desde el programa. Si se desea repetir la demostración incluida, siga la sección de restauración en una ruta nueva y conserve intacto el respaldo entregado.

## 3 Compilación y ejecución por terminal

Con la terminal situada en la carpeta del proyecto:

```sh
ant clean jar pruebas
java -jar dist/talleres-educativos-t4.jar
```

La carpeta `dist/lib` debe permanecer junto al JAR. Al trasladar solamente el JAR se pierde el controlador JDBC. Para evitarlo, copie todo el proyecto o toda la carpeta `dist`. Al iniciar desde terminal, la ruta `datos` se resuelve respecto de la carpeta actual. Ejecute siempre desde la carpeta prevista para que la base no se cree en otra ubicación.

Si Ant no se reconoce, puede ejecutar las mismas tareas desde NetBeans. El comando de Java que aparece en la ventana de salida de NetBeans permite comprobar qué JDK está usando realmente el IDE.

## 4 Base de datos SQL y JDBC

La aplicación conserva entidades y relaciones en tablas de H2. `ConexionBD` concentra la apertura JDBC; `RepositorioJdbc` prepara sentencias, carga registros y confirma cambios. Las entradas se pasan mediante parámetros de `PreparedStatement`, y los bloques `try-with-resources` cierran conexiones, sentencias y resultados. El cambio debe confirmarse mediante transacción; si la escritura falla, se revierte y no se anuncia una operación correcta.

El archivo físico de una base H2 tiene la terminación `.mv.db`, pero la ruta JDBC y los comandos reciben el nombre base **sin esa terminación**. Por ejemplo, se usa `datos/sistema_ef` para producir `datos/sistema_ef.mv.db`. La clave de la portada pertenece a `datos/acceso.txt`; es independiente del respaldo de tablas. Conservar un respaldo de base no reemplaza conservar la configuración de acceso del usuario.

Para explicar SQL en la sustentación, abra `RepositorioJdbc` y muestre la sentencia concreta que se ejecuta. Explique qué columna identifica el registro, cómo se enlazan las claves foráneas, dónde se aplica un filtro `WHERE` y qué devuelve una consulta con `JOIN`. Después ejecute en pantalla la operación correspondiente. La existencia de `java.sql` en los imports por sí sola no demuestra el acceso a datos.

## 5 Respaldo y restauración

Conserve el respaldo original de demostración dentro de la entrega. Para producir otro respaldo, cierre las ventanas que puedan modificar la misma base y ejecute la herramienta `GestionBaseDatos`.

En macOS y Linux:

```sh
java -cp "dist/talleres-educativos-t4.jar:lib/h2-2.3.232.jar" talleres.GestionBaseDatos crear datos/prueba_nueva
java -cp "dist/talleres-educativos-t4.jar:lib/h2-2.3.232.jar" talleres.GestionBaseDatos respaldo datos/sistema_ef reportes/respaldo_ef.sql reportes/respaldo_ef.zip
java -cp "dist/talleres-educativos-t4.jar:lib/h2-2.3.232.jar" talleres.GestionBaseDatos restaurar datos/restaurada reportes/respaldo_ef.sql
```

En Windows se cambia el separador del classpath a punto y coma:

```bat
java -cp "dist/talleres-educativos-t4.jar;lib/h2-2.3.232.jar" talleres.GestionBaseDatos respaldo datos/sistema_ef reportes/respaldo_ef.sql reportes/respaldo_ef.zip
java -cp "dist/talleres-educativos-t4.jar;lib/h2-2.3.232.jar" talleres.GestionBaseDatos restaurar datos/restaurada reportes/respaldo_ef.sql
```

La restauración se realiza en un **nombre de base nuevo** para revisar el resultado antes de adoptar esa copia. No se restaura encima de datos usados durante una demostración. El SQL permite inspeccionar esquema y datos; el ZIP es el respaldo nativo. Use la misma versión H2 incluida para repetir el procedimiento. Después de restaurar, compruebe cantidades de registros y una consulta de inscripciones relacionada con participantes y talleres.

## 6 Uso de la portada y del acceso

El nombre de la institución de referencia es I. E. Toribio Casanova López. La portada utiliza la fotografía y el logo proporcionados por el estudiante, incluidos en el JAR para funcionar sin Internet. Cree la contraseña inicial, repítala e ingrese. En las aperturas siguientes se solicita la misma contraseña. **Mostrar contraseña** permite revisar lo escrito. Una clave incorrecta conserva la pantalla de acceso y muestra un aviso. **Cerrar sesión** vuelve a la portada.

La ventana principal tiene un menú fijo a la izquierda: **Participantes**, **Talleres** e **Inscripciones y resultados**. Al seleccionar una opción, su formulario, acciones y tabla aparecen a la derecha. La opción activa se resalta. El cambio de sección conserva los campos que todavía no haya guardado. En secciones largas puede desplazarse verticalmente hasta las últimas acciones y la tabla; el menú lateral permanece disponible.

La contraseña limita el ingreso por la interfaz. No equivale a cifrar los archivos de la computadora. Para una práctica use datos ficticios y una contraseña de demostración que no coincida con claves personales. Mantenga fuera de Git los archivos `datos`, reportes locales y credenciales.

## 7 Registro de participantes

Complete código, nombre, apellido, DNI, edad y grado. Puede añadir **Teléfono**, que es opcional. El DNI usa exactamente ocho dígitos, incluidos ceros iniciales; por eso se almacena como texto. La edad admitida es de 1 a 120. Nombre y apellido aceptan letras y algunos signos propios de nombres; el grado es un texto requerido.

El teléfono admite nueve dígitos; al ingresar puede incluir el prefijo +51, espacios y guiones, que se normalizan antes de guardar. Si no dispone del número, deje el campo vacío. Las letras y las longitudes incorrectas producen un aviso y no se guarda la operación. El teléfono no es único: varios participantes pueden compartir un contacto. Puede modificarlo o quitarlo mediante **Actualizar**. Al abrir una base de una entrega anterior, el esquema añade automáticamente la columna vacía sin borrar los registros existentes.

Pulse **Registrar** para guardar. **Listar** recupera los registros; **Buscar** usa el código; **Actualizar** conserva el código y cambia los demás datos. Al seleccionar una fila se recuperan sus campos en el formulario. **Eliminar** retira un participante sin inscripciones. Antes de eliminar una persona inscrita, cancele sus relaciones.

Dos personas pueden compartir nombre y apellido. Lo que identifica cada registro es el código y el DNI; los duplicados se rechazan. **Filtrar por grado** emplea el grado del formulario y **Ordenar por apellido** compara apellido, nombre y código. **Importar CSV** acepta el encabezado `codigo;nombre;apellido;dni;edad;grado` o el mismo encabezado con `telefono` como séptima columna final. Si una fila es inválida, se rechaza todo el lote.

## 8 Preparación y programación de talleres

Antes de crear un taller registre un tema, un docente y un expositor con **Nuevo tema**, **Nuevo docente** y **Nuevo expositor**. **Ver catálogos** permite consultar sus códigos. Cada taller exige título, descripción, inicio, fin, cupo, código de tema, código de docente y código de expositor.

Use fechas y horas con formato `AAAA-MM-DD HH:mm`, por ejemplo `2026-12-15 09:00`. El inicio debe ser anterior al fin; el cupo es un entero de 1 a 10000. El código de taller distingue cada edición. Un título puede repetirse para otra edición, y el sistema comprueba que un expositor no quede asignado a intervalos superpuestos.

Las acciones de creación, lista, búsqueda, actualización y eliminación funcionan sobre la edición identificada por código. No reduzca el cupo por debajo de los inscritos. **Filtrar fechas** consulta el intervalo de inicio definido en el formulario; **Ver cupos** calcula capacidad menos inscritos. Un taller con relaciones debe conservarse hasta resolver esas relaciones antes de intentar su eliminación.

## 9 Inscripción asistencia y evaluación

Ingrese un código de taller y un código de participante existentes. **Inscribir** crea una sola relación con asistencia `PENDIENTE` y nota sin registrar. El sistema rechaza repetir el mismo par o exceder el cupo. **Listar inscritos** muestra las relaciones del taller y **Cancelar inscripción** libera el cupo.

Seleccione `PENDIENTE`, `PRESENTE` o `AUSENTE` para **Registrar asistencia**. La asistencia pertenece a la inscripción: una persona puede estar presente en una actividad y ausente en otra. Después de marcar `PRESENTE`, introduzca una nota entera de 0 a 20 y pulse **Registrar nota**. Una nota cero es distinta de una nota pendiente.

Si necesita corregir `PRESENTE` a otro estado y ya existe una nota, use primero **Quitar nota** y confirme. Si registró satisfacción, quite también esa valoración desde **Satisfacción > Quitar valoración**. Así el cambio de asistencia conserva resultados coherentes. **Cancelar inscripción** solicita confirmación e informa que se retirarán también su asistencia, nota, respuestas y valoración de esa participación.

**Historial** consulta las actividades del participante. **Resumen asistencia** cuenta los tres estados; **Promedio de notas** calcula únicamente valores registrados y avisa si no hay notas. **Exportar reporte CSV** genera un archivo separado de la base principal y permite elegir su destino.

## 10 Agenda materiales preguntas y resultados complementarios

En **Talleres**, ingrese el código de la edición y pulse **Agenda y materiales**. El cuadro ofrece **Guardar agenda**, **Ver agenda**, **Registrar material** y **Ver materiales**. Prepare al menos un punto de agenda y complete los datos solicitados del material. La información pertenece a esa edición, de modo que puede consultarse después por su código.

El botón **Banco de preguntas** ofrece **Crear pregunta**, **Editar pregunta**, **Asignar al taller** y **Ver preguntas del taller**. Una pregunta incluye enunciado, tres alternativas y el número de la respuesta correcta de 1 a 3. Registre primero la pregunta y luego asóciela a un taller existente. Los errores del cuadro llegan al mismo manejador de avisos de las demás acciones.

En **Inscripciones y resultados**, complete taller y participante y pulse **Responder evaluación**. El cuadro muestra el enunciado y sus tres alternativas; seleccione 1, 2 o 3 y confirme. **Calcular autoevaluación** consulta los aciertos y calcula un resultado de 0 a 20 cuando están las respuestas necesarias. Este resultado automático se consulta por separado de la nota manual del formulario: no la reemplaza silenciosamente. Las respuestas solo se registran para participantes inscritos y preguntas asignadas.

El botón **Satisfacción** permite **Registrar valoración**, **Ver resumen** y **Quitar valoración**. El resumen necesita datos registrados; quitar una valoración solicita confirmación. **Generar constancia** crea un archivo TXT para una inscripción con asistencia `PRESENTE` y muestra taller, participante y fecha. Es una constancia académica del prototipo; no incorpora firmas institucionales. Ejecute primero este recorrido con los datos ficticios del respaldo.

## 11 Recorrido completo de demostración

1. Ingresar y presentar las tres secciones del menú lateral y sus formularios a la derecha.
2. Registrar un participante y mostrar lectura, actualización y eliminación de un registro de prueba.
3. Crear tema, docente y expositor; programar un taller con descripción y horario.
4. Intentar un horario invertido y mostrar el mensaje de rechazo.
5. Inscribir; repetir la inscripción y mostrar que el sistema conserva una sola relación.
6. Registrar asistencia y nota válida; intentar nota 21 y explicar el validador.
7. Preparar un recurso o pregunta, registrar respuesta y consultar el resultado correspondiente.
8. Mostrar la consulta SQL con filtro o `JOIN` en el código y su resultado.
9. Generar un reporte o constancia y demostrar lectura de datos después de reiniciar.
10. Explicar el respaldo y su restauración en una base nueva.

Para que el flujo resulte reproducible, prepare antes los códigos ficticios y anote la contraseña elegida. Si restaura la misma base de ejemplo, no vuelva a registrar sus códigos como si estuvieran vacíos: use códigos nuevos o demuestre lectura y actualización de los existentes.

## 12 Pruebas manuales en el equipo del aula

Esta lista es un protocolo para completar durante la instalación y ensayo en otra computadora. Los resultados esperados no equivalen a ejecuciones ya observadas. Registre después fecha, equipo, JDK, responsable y resultado real.

| Caso | Acción | Resultado esperado | Estado de ensayo en aula |
| --- | --- | --- | --- |
| M01 | Descomprimir y compilar sin conexión | El proyecto encuentra el controlador local y construye el JAR. | Pendiente de ejecutar en aula. |
| M02 | Ejecutar en un usuario nuevo | Aparece la portada y permite configurar acceso. | Pendiente de ejecutar en aula. |
| M03 | Ingresar contraseña incorrecta | Avisa el error y mantiene el acceso cerrado. | Pendiente de ejecutar en aula. |
| M04 | Registrar persona con DNI repetido | Rechaza el segundo registro y mantiene el primero. | Pendiente de ejecutar en aula. |
| M05 | Registrar homónimos con DNI distintos | Conserva a ambas personas con sus códigos. | Pendiente de ejecutar en aula. |
| M06 | Invertir inicio y fin de taller | No guarda; explica que inicio debe ser anterior. | Pendiente de ejecutar en aula. |
| M07 | Cruzar un expositor en dos talleres | Rechaza el segundo horario incompatible. | Pendiente de ejecutar en aula. |
| M08 | Inscribir cuando no queda cupo | Rechaza la inscripción adicional. | Pendiente de ejecutar en aula. |
| M09 | Registrar nota 21 o texto | Rechaza la entrada con mensaje claro. | Pendiente de ejecutar en aula. |
| M10 | Registrar una nota con asistencia ausente | Rechaza la evaluación incoherente. | Pendiente de ejecutar en aula. |
| M11 | Seleccionar una fila luego de ordenar | Se cargan los datos de la persona seleccionada. | Pendiente de ejecutar en aula. |
| M12 | Importar CSV con una fila inválida | No incorpora parcialmente el lote. | Pendiente de ejecutar en aula. |
| M13 | Completar pregunta y respuesta | Conserva el vínculo y calcula el resultado solicitado. | Pendiente de ejecutar en aula. |
| M14 | Generar constancia de ausente | Rechaza la constancia y mantiene sus datos. | Pendiente de ejecutar en aula. |
| M15 | Cerrar y abrir el programa | Los cambios confirmados continúan en la base SQL. | Pendiente de ejecutar en aula. |
| M16 | Restaurar respaldo en una base nueva | Recupera registros y relaciones verificables. | Pendiente de ejecutar en aula. |
| M17 | Ejecutar el JAR con `dist/lib` | Abre la interfaz usando el controlador incluido. | Pendiente de ejecutar en aula. |
| M18 | Ejecutar sin controlador en una copia de prueba | Se diagnostica la dependencia; se corrige reponiendo el archivo. | Pendiente de ejecutar en aula. |

## 13 Mapa para explicar el código

| Pregunta posible | Archivo o método para mostrar | Explicación que debe comprenderse |
| --- | --- | --- |
| ¿Dónde inicia el programa? | `Main.main` | Organiza el arranque Swing; las reglas están en clases especializadas. |
| ¿Dónde se crea la ventana? | `AccesoSwing` y `VistaPrincipal` | Son `JFrame`; la segunda usa `CardLayout` para mostrar la sección elegida en el menú lateral. |
| ¿Dónde se cambia de sección? | `VistaPrincipal.opcion` | El evento del botón llama a `CardLayout.show` y conserva los formularios creados. |
| ¿Dónde se valida y guarda el teléfono? | `Validador.telefono`, `Participante`, `RepositorioJdbc` | Se normaliza y valida antes de persistir; el esquema protege el formato y migra la base anterior. |
| ¿Dónde están etiquetas y cajas? | `ComponentesUI` y `PanelParticipantes` | `JLabel` etiqueta y `JTextField` recoge texto. |
| ¿Dónde se escucha el botón? | `AccionesUI.boton` | `addActionListener` asocia el evento a una operación. |
| ¿Dónde aparece un error? | `AccionesUI.boton` | El `catch` toma `getMessage()` y lo muestra en estado y `JOptionPane`. |
| ¿Dónde se comprueba el DNI? | `Validador.dni` | Exige ocho dígitos; el servicio comprueba que no se repita. |
| ¿Dónde se controla nota y fechas? | `Validador.nota`, `Validador.horario`, `Inscripcion` | Formato, rango y coherencia de los resultados. |
| ¿Dónde se cambia un dato? | `ServicioTalleres.cambiar` | Construye la propuesta, valida, guarda y luego confirma el estado. |
| ¿Dónde está la herencia? | `Persona` y sus tres subclases | Identidad común; cada subtipo añade atributos propios. |
| ¿Dónde está la composición? | Constructor de `Taller` | Crea y contiene su objeto `Horario`. |
| ¿Dónde están las relaciones? | `Inscripcion`, códigos de `Taller` y reglas del servicio | Las referencias deben existir y son comprobadas antes de confirmar. |
| ¿Dónde está JDBC? | `ConexionBD` y `RepositorioJdbc` | Abren conexión, parametrizan SQL y procesan resultados. |
| ¿Qué evita una escritura parcial? | Bloque transaccional de `RepositorioJdbc` | `commit` confirma; ante error se ejecuta `rollback`. |
| ¿Cómo se recupera la base? | `GestionBaseDatos` y scripts de `base_datos` | Respaldo y restauración en una base nueva. |

Un estudiante debe poder seguir el recorrido **evento de interfaz → servicio → validación/modelo → repositorio → SQL → resultado**. Estudie el flujo y pruebe cambios pequeños en una copia; memorizar únicamente nombres de clases no permite justificar la implementación.

## 14 Relación con la rúbrica y límites

| Criterio EF | Máximo | Evidencia que se debe mostrar |
| --- | --- | --- |
| Funcionalidad integral | 6 | Flujo de taller desde catálogos hasta inscripción, resultados y recuperación; alternativas de error sin pérdida de datos. |
| SQL JDBC y CRUD | 4 | CRUD de participantes y talleres, conexión, transacciones, filtros, `JOIN`, excepciones y respaldo/restauración. |
| Programación visual | 3 | Interfaz consistente, eventos, validadores y mensajes visibles. |
| Diseño OO | 3 | Capas, clases y responsabilidades, herencia y relaciones coherentes; pruebas manuales documentadas. |
| Documentación y entregables | 2 | Word solicitado, Excel solicitado, código, backup, README, manual, SQL, video y evidencia del repositorio. |
| Sustentación | 2 | Cada integrante explica código y decisiones, demuestra el flujo y reflexiona sobre límites y mejoras. |

Alcance de esta versión: aplicación local de una sola instancia, con contraseña de acceso y sin administración de múltiples perfiles.
