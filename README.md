# A11 — Spring Boot: Building a Complete REST Application

Team Project – IT · Task and category manager · English presentation, 2 h 7 min 33 s

## Authors and contributions

| Author | Contribution | Related project history |
|---|---|---|
| Mykhailo Sivak · 72924 · [vistula-team-project-72924-new](https://github.com/vistula-team-project-72924-new) | Supplied the original project archive with the Spring Boot application and HTML/JS interface, the SQL migration and integration test suite, and the initial slides and architecture diagrams. | The archive was incorporated in the [initial project import](https://github.com/vistula-team-project-72924-new/presentation-spring-boot-rest/commit/443c3ef). |
| Damir Rymsha · 73597 · [vistula-team-project-73597](https://github.com/vistula-team-project-73597) | Prepared the project for a clean build and public deployment, verified the API and PostgreSQL behavior and captured the results, and produced the narrated recording, synchronized slides and documentation. | [Production database configuration](https://github.com/vistula-team-project-72924-new/presentation-spring-boot-rest/commit/68b1e96) · [Verification evidence](https://github.com/vistula-team-project-72924-new/presentation-spring-boot-rest/commit/0b8552c) · [Presentation history](https://github.com/vistula-team-project-72924-new/presentation-spring-boot-rest/commits/main/presentation.pptx) |

## Links

- [GitHub repository](https://github.com/vistula-team-project-72924-new/presentation-spring-boot-rest)
- [YouTube recording](https://www.youtube.com/watch?v=PC1LpDaHl74)
- [Editable PowerPoint with speaker notes](presentation.pptx)
- [Hosted application](https://a11-task-manager-demo.onrender.com/) · [Public tasks API](https://a11-task-manager-demo.onrender.com/api/tasks)

## Learning objectives

- Explain how starters, auto-configuration, profiles and constructor injection turn a Java entry point into a running web application.
- Trace a task from a browser form through a request DTO, controller, service and repository to a PostgreSQL row and back to JSON.
- Predict the status and response body for a successful write, invalid input, a missing resource and a conflicting delete.
- Verify that data survives a Java restart and that a failed two-step category merge rolls back.
- Explain what a MockMvc test with a real PostgreSQL container covers and what requires a browser or a deployed endpoint.

## Contents and timestamps

| Start | Topic |
|---|---|
| 00:00:00 | Team, application and learning objectives |
| 00:02:43 | Spring Boot, Java entry point, Maven dependencies and packaged resources |
| 00:08:43 | Constructor injection, auto-configuration and profiles |
| 00:13:50 | REST contract, persistence options and transactions |
| 00:18:46 | Architecture, schema, responsibilities and design tradeoffs |
| 00:26:13 | Source walkthrough from controller and DTO to task persistence and category merge |
| 00:33:20 | Browser form, editing, search, completion filters and deletion |
| 00:39:47 | Recorded HTTP requests and responses, task CRUD and filter combinations |
| 01:08:35 | Input validation, missing resources and conflicts |
| 01:21:48 | Request trace, merge outcomes and deletion checks |
| 01:28:24 | Reads before and after restart, SQL queries, constraints and Flyway history |
| 01:51:19 | Integration testing, rollback and test boundaries |
| 01:55:59 | Maven test run and results |
| 02:00:29 | Docker packaging, hosted application and public API |
| 02:04:07 | Conclusions, references and closing questions |

## Application overview

Each task has a title, completion flag, optional due date and one category. The browser sends JSON to Spring MVC. The controller validates the request DTO, the service applies the rules inside a transaction, and a Spring Data repository persists the entity. The response includes both the category ID for subsequent writes and its name for display.

![Request path from the browser through Spring Boot to PostgreSQL](doc/architecture.png)

The frontend ships in the same JAR as the API. DTO mapping takes extra code but keeps the HTTP contract independent of JPA entities. Flyway owns the schema and Hibernate validates it. The service rejects deletion of an occupied category so users can choose where to move its tasks. The public teaching demo has no authentication or pagination.

## Prerequisites and setup

Use JDK 21, Docker with Compose, and the included Maven 3.9.16 wrapper. The project uses Spring Boot 4.1.3 and PostgreSQL 17. From the repository root in PowerShell:

```powershell
cd examples/backend
docker compose up -d
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

After startup, open the [local application](http://localhost:8080/) or [local tasks API](http://localhost:8080/api/tasks). A fresh database returns an empty JSON array. To load the optional example category and task data, open a second terminal in `examples/backend` and run the following command once:

```powershell
Get-Content ../database/demo-data.sql | docker compose exec -T db psql -U tasks -d tasks
```

The local defaults are port `8080` for Java and `5432` for PostgreSQL, with database, user and development password all named `tasks`. The app reads `DB_URL`, `DB_USER`, `DB_PASSWORD`, `PORT` and `SPRING_PROFILES_ACTIVE`. The `dev` profile logs SQL. [Backend configuration and startup instructions](examples/backend/README.md)

## API and database

| Operation | Request | Expected result |
|---|---|---|
| List and filter | `GET /api/tasks?done=false&q=demo&categoryId=1` | `200` with a JSON array, possibly empty |
| Read one | `GET /api/tasks/{id}` | `200` or `404` for an absent ID |
| Create | `POST /api/tasks` | `201` with the generated ID |
| Replace | `PUT /api/tasks/{id}` | `200` with the saved task |
| Delete | `DELETE /api/tasks/{id}` | `204` with an empty body |
| Manage categories | GET and POST on `/api/categories`; GET, PUT and DELETE on `/api/categories/{id}` | Same CRUD status codes. Deleting a category with tasks returns `409`. |
| Merge categories | `POST /api/categories/{sourceId}/merge-into/{targetId}` | `204`. Tasks move to the target and the source is removed in one transaction. |

First send `POST /api/categories` with `{"name":"School"}`. Use the returned ID in the task request. This example assumes category ID 1:

```http
POST /api/tasks
Content-Type: application/json

{"title":"Prepare demo","categoryId":1}
```

Example response, HTTP `201`:

```json
{"id":7,"title":"Prepare demo","done":false,"dueDate":null,"categoryId":1,"categoryName":"School"}
```

Sending `{"title":""}` returns `400` with field errors for `title` and `categoryId`. Requesting an absent task returns `404` with a detail such as `Task 999999 not found`. [Runnable HTTP examples](examples/backend/requests.http) · [Recorded error responses](doc/api-errors.png)

![One category can have many tasks](doc/database-schema.png)

The foreign key `task.category_id` references `category.id`. This query reconstructs the category label that appears in the API response:

```sql
SELECT t.id, t.title, t.done, c.name AS category
FROM task t
JOIN category c ON c.id = t.category_id
ORDER BY t.id;
```

[Versioned schema](examples/database/migration/V1__init.sql) · [Recorded SQL results](doc/postgresql-data.png)

## Verification and deployment

With Docker running, execute `.\mvnw.cmd test` from `examples/backend`. The recorded run completed with **4 tests, 0 failures, 0 errors and 0 skipped**. MockMvc exercises the web layer inside the Spring process. Testcontainers provides a disposable PostgreSQL instance. The tests cover CRUD and filtering, validation and conflicts, a successful rename and merge, and a forced failure that must leave the task in its original category. [Integration test source](examples/backend/src/test/java/com/example/tasks/ApiIntegrationTest.java) · [Test output](doc/test-results.png)

The recording includes 61 local HTTP exchanges, 22 SQL queries, browser form actions, and reads of the same task before and after restarting Java. The hosted check returned HTTP `200` from `/api/tasks`. [Browser form](doc/application-running.png) · [API responses](doc/api-requests.png) · [Startup log](doc/startup-log.png) · [Request trace](doc/request-trace.png) · [Hosted API](doc/hosted-api.png)

For deployment, use the [Render blueprint](render.yaml) with Docker build context `examples` and Dockerfile `examples/backend/Dockerfile`. Set `SPRING_PROFILES_ACTIVE=prod` and supply the Supabase session-pooler JDBC URL, username and password in Render's environment settings. Use port `5432` and `sslmode=require` for the pooler. Flyway and Hibernate use the `a11_demo` schema. The configured database user needs permission to create it on first startup. Render checks `/api/categories` for service health. [Hosted demo](https://a11-task-manager-demo.onrender.com/)

## References

- [Spring Boot reference](https://docs.spring.io/spring-boot/reference/) · [Spring MVC reference](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/) · [PostgreSQL 17 tutorial](https://www.postgresql.org/docs/17/tutorial.html)
- [Flyway documentation](https://documentation.red-gate.com/flyway) · [Testcontainers PostgreSQL module](https://java.testcontainers.org/modules/databases/postgres/)
