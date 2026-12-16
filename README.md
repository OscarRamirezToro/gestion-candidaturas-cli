# JobTrack v4.0 — Gestor Integral de Candidaturas y Entrevistas con Asistente IA Local

Aplicación de escritorio desarrollada en **Java 17** y **JavaFX 21** para la gestión completa de procesos de selección laboral (empresas, ofertas de empleo, entrevistas técnicas, notas de seguimiento, contactos y estadísticas), con capa de persistencia ORM mediante **Hibernate 6** sobre **MySQL 8** e integración de un **Asistente de Inteligencia Artificial local** mediante **Ollama (`llama3.2`)** y **`ollama4j`**.

---

## Autores

* **Óscar Ramírez Toro**
* **Juan Antonio Moreno Hevilla**

---

## Evolución y Arquitectura del Proyecto

El proyecto sigue una arquitectura por capas desacoplada y orientada a los principios **SOLID**:

* `com.dam.jobtrack.App`: Punto de entrada de la aplicación (`Launcher` y `App`).
* `com.dam.jobtrack.model`: Entidades JPA/Hibernate (`Empresa`, `Oferta`, `Entrevista`, `Nota`, `Contacto`) y DTOs de proyección (`EntrevistaResumen`, `EstadisticaDTO`).
* `com.dam.jobtrack.repository`: Capa de acceso a datos mediante `EntityManager` y consultas **HQL** parametrizadas (`EmpresaRepositoryJpa`, `OfertaRepositoryJpa`, `EntrevistaRepositoryJpa`, `NotaRepositoryJpa`, `ContactoRepositoryJpa`).
* `com.dam.jobtrack.service`: Lógica de negocio e integración con IA local (`OfertaService`, `AsistenteIaPort`, `OllamaService`).
* `com.dam.jobtrack.controller`: Controladores JavaFX con carga dinámica de vistas FXML, *Property Bindings* y ejecución asíncrona en segundo plano (`javafx.concurrent.Task`).
* `com.dam.jobtrack.exception`: Excepciones controladas de dominio (`DatabaseException`, `IaException`).
* `com.dam.jobtrack.config`: Gestión centralizada del `EntityManagerFactory` (`HibernateUtil`).

---

## Funcionalidades Principales (v4.0)

1. **Persistencia ORM con Hibernate 6 y MySQL:**
    * Mapeo relacional completo (`@OneToMany`, `@ManyToOne`, `CascadeType.ALL`, `orphanRemoval = true`).
    * Consultas HQL dinámicas con filtros combinados por texto, estado y empresa, además de consultas de agregación (`GROUP BY`, `COUNT`, `AVG`) para el panel de estadísticas.
2. **Interfaz Gráfica JavaFX Enriquecida:**
    * Vista principal con tablas reactivas (`ObservableList`), insignias de estado y barra de búsqueda en tiempo real.
    * Vista de detalle de candidatura (`DetalleOferta.fxml`) con pestañas independientes para el historial de entrevistas y el CRUD completo de notas de seguimiento (`@OneToMany`).
    * Panel de estadísticas y gestión integral de empresas, entrevistas y contactos.
3. **Asistente de IA Local con Ollama (NUI / LLM):**
    * Botón **Asistente IA** integrado en el detalle de cada oferta para redactar automáticamente una carta de presentación personalizada a partir del puesto, empresa, salario y descripción de la candidatura.
    * Ejecución asíncrona mediante `javafx.concurrent.Task` para mantener la interfaz fluida sin bloquear el hilo gráfico.
    * Diálogo modal con editor de texto y botón **Copiar al portapapeles**.
    * Tolerancia a fallos: verificación previa de disponibilidad del servidor local (`http://localhost:11434`) y notificación clara al usuario si el servicio de Ollama no está activo.

---

## Requisitos del Entorno y Despliegue con Docker

Para ejecutar la aplicación en local es necesario disponer de **JDK 17+**, **Maven 3.8+** y **Docker Desktop** con los contenedores de **MySQL** y **Ollama** activos.

### 1. Base de Datos MySQL en Docker

```
docker run -d --name mysql-jobtrack -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=jobtrack -p 3306:3306 mysql:8.0
```

La configuración de conexión se encuentra en `src/main/resources/hibernate.cfg.xml` (con `hibernate.hbm2ddl.auto=update` y `createDatabaseIfNotExist=true` para generar el esquema automáticamente).

### 2. Servidor de IA Local (Ollama) en Docker

```
docker run -d -v ollama_data:/root/.ollama -p 11434:11434 --name ollama-jobtrack ollama/ollama
docker exec -it ollama-jobtrack ollama pull llama3.2
```

El servicio escucha en `http://localhost:11434` utilizando por defecto el modelo `llama3.2`.

---

## Ejecución y Empaquetado (Maven)

### Ejecutar en desarrollo
Desde IntelliJ IDEA ejecutar la clase principal `com.dam.jobtrack.App.Launcher`, o mediante Maven:

```
mvn clean javafx:run
```

### Generar paquete ejecutables (JAR)

```
mvn clean package
```

El artefacto empaquetado (`gestion-candidaturas-cli-4.0-SNAPSHOT.jar`) se genera dentro del directorio `target/`.