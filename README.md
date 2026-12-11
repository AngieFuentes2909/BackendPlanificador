# Guía Sprint 4 · Backend Spring Boot + PostgreSQL 💜

## 1. Crear la base de datos `tasks_db`

**Opción A – psql** (abre "SQL Shell (psql)" o una terminal):

```sql
-- conectarse:  psql -U postgres
CREATE DATABASE tasks_db;
\l          -- listar bases de datos (debe aparecer tasks_db)
\c tasks_db -- conectarse a la base
```

**Opción B – pgAdmin:** clic derecho en *Databases* → *Create* → *Database…* → Nombre: `tasks_db` → *Save*.

> La tabla `tasks` NO se crea a mano: Hibernate la genera al arrancar gracias a `spring.jpa.hibernate.ddl-auto=update`.

## 2. Credenciales locales

En [`src/main/resources/application.properties`](src/main/resources/application.properties) las credenciales se leen de variables de entorno, para no subir tu contraseña a GitHub:

```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:TU_CONTRASEÑA_LOCAL}
```

Define tu contraseña antes de arrancar (PowerShell):

```powershell
$env:DB_PASSWORD="tu_contraseña"
mvn spring-boot:run
```

En IntelliJ: *Run → Edit Configurations → Environment variables* → `DB_PASSWORD=tu_contraseña`.

Si tu PostgreSQL usa otro puerto distinto de 5432, cámbialo en `spring.datasource.url`.
Si abres el frontend desde otro origen, agrégalo a `app.cors.allowed-origins`.

## 3. Ejecutar el backend

Requisitos: **JDK 17+** y Maven (o abre la carpeta `backend` en IntelliJ / VS Code y ejecuta `PlanificadorTareasApplication`).

```bash
cd backend
mvn spring-boot:run
```

Debe aparecer `Tomcat started on port 8080`.

## 4. Pruebas

### 4.1 Endpoints con cURL / Postman

```bash
# GET - listar
curl http://localhost:8080/api/tasks

# POST - crear
curl -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" -d "{\"name\":\"Probar API\",\"description\":\"Desde cURL\",\"dueDate\":\"2026-12-20\",\"status\":\"PORHACER\",\"priority\":\"Alta\"}"

# POST inválido - debe responder 400 con los mensajes de validación
curl -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" -d "{\"name\":\"\",\"status\":\"PORHACER\"}"

# PUT - marcar como DONE (usa el id devuelto por el POST)
curl -X PUT http://localhost:8080/api/tasks/1 -H "Content-Type: application/json" -d "{\"name\":\"Probar API\",\"description\":\"Desde cURL\",\"dueDate\":\"2026-12-20\",\"status\":\"DONE\",\"priority\":\"Alta\"}"

# DELETE - eliminar (responde 204)
curl -X DELETE http://localhost:8080/api/tasks/1
```

En **Postman**: mismo método y URL; en *Body* → *raw* → *JSON* pega el JSON.

Verifica en **pgAdmin** (Query Tool sobre `tasks_db`) después de cada paso:

```sql
SELECT * FROM tasks ORDER BY id;
```

### 4.2 Desde la interfaz web

1. Abre `index.html` con **Live Server** (http://127.0.0.1:5500).
2. Crea una tarea con el formulario → aparece en la lista y en `SELECT * FROM tasks`.
3. Pulsa **Completar** o el checkbox → el `status` cambia a `DONE` / `PORHACER` en la BD.
4. Pulsa **Eliminar** → desaparece de la lista y de la tabla.
5. Si el backend está apagado, la lista muestra un aviso claro de conexión.

### 4.3 Persistencia

1. Detén Spring Boot (`Ctrl + C`) y vuelve a ejecutar `mvn spring-boot:run`.
2. Recarga la página → las tareas siguen ahí, porque se leen desde PostgreSQL (ya no se usa `localStorage`).
