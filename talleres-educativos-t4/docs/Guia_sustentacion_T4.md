# Guía breve para explicar el proyecto T4

## Idea principal

El sistema administra talleres educativos de cualquier tema. Guarda participantes, docentes, expositores, temas, horarios, inscripciones, asistencia y notas. El profesor puede abrir el proyecto `talleres-educativos-t4` en NetBeans y ejecutar `talleres.Main`.

La T3 gestionaba talleres sobre bienestar digital. La T4 amplía el alcance, corrige el modelo de clases, separa nombre y apellido, añade DNI, descripción y horario, e incorpora acceso local con contraseña. Los códigos RF se mantienen en la documentación para trazar requisitos; la interfaz usa nombres normales de acciones.

## Explicación en un minuto

«Primero registro los catálogos: tema, docente y expositor. Después creo una edición de taller con descripción, horario y cupos. Registro participantes con código y DNI únicos; pueden tener el mismo nombre y apellido. La inscripción vincula un participante con un taller y allí guardo su asistencia y, si está presente, una nota entre 0 y 20. El sistema rechaza fechas invertidas, duplicados, cupos agotados y horarios cruzados del expositor. Los cambios quedan en un CSV local. La pantalla inicial solicita una contraseña, pero el CSV no está cifrado.»

## Demostración segura con datos ficticios

1. Cree una contraseña de ocho caracteres o más en la primera ejecución. Ingrese de nuevo para comprobarla.
2. En **Talleres**, registre `M1` como tema, `D1` como docente y `E1` como expositor. Use DNI ficticios distintos de ocho dígitos.
3. Cree `T1` con título, descripción, cupo `2`, e inicio `2026-12-01 09:00` y fin `2026-12-01 10:00`.
4. Intente invertir esas fechas. Aparecerá «El inicio debe ser anterior al fin del taller».
5. En **Participantes**, registre `P1` y `P2` con nombres iguales pero DNI diferentes. Intente repetir un DNI: se rechazará.
6. En **Inscripciones y resultados**, inscriba `P1` en `T1`. Una segunda inscripción idéntica se rechaza. Marque `PRESENTE`, guarde nota `20` e intente `21`: esta última se rechaza.
7. Cierre y vuelva a abrir la aplicación para mostrar que el CSV conserva los registros.

Los datos del ejemplo son ficticios. Si los códigos ya existen en el archivo local, use otros códigos y DNI de prueba.

## Dónde está cada respuesta

| Pregunta | Ubicación | Qué decir |
| --- | --- | --- |
| ¿Dónde inicia? | `src/talleres/Main.java` | Solo construye la ruta y abre Swing en el hilo de eventos. |
| ¿Dónde se crea la ventana? | `AccesoSwing.java`, `VistaPrincipal.java` | La primera gestiona el ingreso y la segunda crea las tres pestañas. |
| ¿Dónde están cajas y etiquetas? | `ComponentesUI.java` y los tres `Panel*.java` | `JTextField`, `JLabel`, `JTable` y `JButton` forman la interfaz. |
| ¿Dónde aparece el error? | `AccionesUI.boton` | El `catch` usa `error.getMessage()` en la barra de estado y en `JOptionPane`. |
| ¿Dónde valida DNI, edad, nota y horario? | `Validador.java` | Los métodos `dni`, `edad`, `nota` y `horario` lanzan `IllegalArgumentException` si falla una regla. |
| ¿Dónde evita duplicados y cupos excedidos? | `ServicioTalleres.java` | Revisa mapas, DNI, relaciones y cupo antes de guardar. |
| ¿Dónde maneja archivos? | `RepositorioCsv.java`, `ArchivoCsv.java` | Convierte objetos a filas, lee UTF 8 y escribe con archivo temporal. |
| ¿Dónde están las pruebas? | `pruebas/talleres/` | `PruebasAceptacionT4` ejecuta 60 escenarios y `PruebasT4` ejecuta 25 controles adicionales. |

## Relaciones del diagrama

- **Herencia:** `Participante`, `Docente` y `Expositor` extienden `Persona`. El triángulo vacío apunta a `Persona`. La identidad común se declara una sola vez.
- **Composición:** `Taller` crea y contiene su `Horario`. El rombo negro queda junto a `Taller`. Cada edición tiene su propio intervalo.
- **Asociación:** `Taller` referencia un `Tema`, un `Docente` y un `Expositor` existentes; estos continúan existiendo si se elimina el taller. `Inscripcion` referencia un `Taller` y un `Participante` por códigos verificados.
- **Asistencia:** `PENDIENTE`, `PRESENTE` o `AUSENTE` es un atributo de `Inscripcion`. Una persona puede estar presente en un taller y ausente en otro. No se modela como entidad independiente.

El diagrama muestra el **dominio**, no las ventanas, el servicio o el lector CSV. Esta es la razón de que esas clases técnicas no aparezcan en la figura principal. El término «MBC» recordado de la corrección no se asume como patrón; si el profesor se refería a MVC, la separación observable es interfaz, reglas y persistencia.

## Estado real de los requerimientos

`docs/Historias_de_usuario_T4.xlsx` contiene 40 historias y 80 criterios. RF01 a RF30 tienen código y pruebas de aceptación. RF31 a RF40 están **planificados**, de modo que no deben demostrarse como terminados. La compilación y las 85 pruebas automáticas están documentadas en `docs/ejecucion_pruebas_t4.txt`. Las pruebas de acceso comprueban la verificación de credenciales; el aspecto de la ventana se revisa al ejecutarla en un entorno gráfico.

## Preguntas difíciles

**¿Por qué el nombre puede repetirse?** Porque no identifica unívocamente a una persona. El sistema usa código y DNI; ambos deben ser distintos.

**¿Por qué el título del taller puede repetirse?** Porque puede haber otra edición del mismo tema. Cada edición se distingue por código y horario.

**¿Por qué la nota depende de la asistencia?** Para evitar calificar como evaluado a alguien que no fue marcado presente. La nota pertenece a esa inscripción concreta.

**¿Por qué un CSV?** Cumple el trabajo de manejo de archivos y funciona sin servidor. Se valida al cargar y se escribe primero un temporal. El proyecto está diseñado para una sola instancia; no resuelve edición simultánea.

**¿La contraseña protege todos los datos?** Restringe la entrada a la interfaz, pero no cifra el archivo CSV. Por ello los datos locales requieren permisos apropiados del sistema operativo y no se publican en Git.
