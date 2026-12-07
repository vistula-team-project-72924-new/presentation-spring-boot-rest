# Spring Boot REST application: task/category manager
Build, run and test: [examples/backend/README.md](examples/backend/README.md)

## Hosted demo

- [Task Manager](https://a11-task-manager-demo.onrender.com/)
- [Tasks REST endpoint](https://a11-task-manager-demo.onrender.com/api/tasks)

## Architecture
![Architecture](doc/architecture.png)
![Database](doc/database-schema.png)

## Code walkthrough: creating a task
1. `frontend/index.html` sends `POST /api/tasks`.
2. `TaskController` binds and validates `TaskRequest`.
3. `TaskService` opens a transaction and checks the category.
4. `TaskRepository` saves the entity; the service returns a `TaskResponse`.

Errors become ProblemDetail JSON in `ApiExceptionHandler`.

## API examples
More in `examples/backend/requests.http`.

| Request | Result |
|---|---|
| `POST /api/categories` `{"name":"School"}` | 201 `{"id":1,"name":"School"}` |
| `GET /api/tasks?done=false&q=demo` | 200, list of tasks |
| `POST /api/tasks` `{"title":""}` | 400 with an `errors` object |
| `GET /api/tasks/999999` | 404 `Task 999999 not found` |
| `DELETE /api/categories/1` (has tasks) | 409 `Category still has tasks` |
| `POST /api/categories/1/merge-into/2` | 204 |

## Auto-configuration and test boundaries
- Starters and properties let Boot configure MVC, the DataSource, JPA and Flyway.
- Tests use the real Spring context and PostgreSQL. MockMvc skips the real network and browser.
- The rollback test replaces one repository call with a forced failure.

## Design tradeoffs
- DTOs add code but keep entities out of the API.
- Flyway owns the schema; Hibernate only validates it.
- Deleting a used category is refused instead of cascading.
- No pagination or authentication, to keep the demo small.
- Frontend is packaged with the backend: one deployment and no CORS, but no separate releases.

## Screenshots
![Running](doc/application-running.png)
![API requests](doc/api-requests.png)
