# Desarrollo de JobTrack v3.0

Juan Antonio Moreno Hevilla y Óscar Ramírez Toro · Acceso a Datos y Desarrollo de Interfaces

La versión parte de los cambios publicados de la v2 y de la configuración y las entidades JPA de Óscar. Hibernate reutiliza la conexión a MySQL del proyecto. Las pantallas JavaFX conservan el menú lateral y usan la paleta y los estilos de foco del manual de la v1.

## Aportaciones y puntos de integración

| Integrante | Tareas |
| --- | --- |
| Juan Antonio Moreno Hevilla | Completar el modelo de contactos y su CRUD. Migrar las notas de texto de la v2 y añadir el CRUD por oferta. Consultar estadísticas con HQL. Añadir las pantallas de Contactos y Estadísticas, integrarlas en el menú y comprobar los servicios. |
| Óscar Ramírez Toro | Preparar la configuración común de Hibernate y las entidades iniciales. Migrar los repositorios de Empresa, Oferta y Entrevista e integrar el panel de notas y el asistente de Ollama4j en el detalle. |

`NotasService` recibe el ID de la oferta en todas sus operaciones. Devuelve los datos de las notas después de cerrar la transacción, para que el panel de Óscar pueda mostrarlos. El campo de texto de Oferta se conserva como compatibilidad transitoria para las pantallas y repositorios de la v2 durante su migración. La colección `listaNotas` contiene las notas persistidas por Hibernate.

## Instrucciones utilizadas en el desarrollo asistido

Se usó Codex para implementar y comprobar el bloque de Juan Antonio. Primero se pidió revisar el enunciado antes de cambiar el código. A continuación se acotó el trabajo a su bloque con «pues haz los míos». Las instrucciones de implementación fueron «sus repositorios/servicios CRUD con EntityManager y el servicio de Estadísticas con consultas HQL» y «Pantalla de gestión de Contactos (listado + formulario), panel de Estadísticas (BarChart / tablas resumen), refinar la navegación principal (TabPane/menú) y aplicar el CSS del manual de estilo v1.0 + accesibilidad».

La planificación se organizó en cinco cambios funcionales. Se ejecutaron las pruebas de CRUD, transacciones y estadísticas sobre H2, y se comprobó la actualización del esquema de la v2 en una instancia MySQL de prueba.
