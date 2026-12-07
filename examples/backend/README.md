# Backend
Needs JDK 21 and Docker Desktop. Run commands in this folder (Windows).

    docker compose up -d
    .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
    .\mvnw.cmd test

App: http://localhost:8080. In IntelliJ, open `pom.xml` as a project and run `Application`.

Demo data (optional, after the first start; PowerShell):

    Get-Content ../database/demo-data.sql | docker compose exec -T db psql -U tasks -d tasks

## Configuration
| Variable | Default |
|---|---|
| DB_URL | jdbc:postgresql://localhost:5432/tasks |
| DB_USER / DB_PASSWORD | tasks / tasks |
| PORT | 8080 |
| SPRING_PROFILES_ACTIVE | none (`dev` logs SQL, `prod` limits the pool) |

## Hosting (Render + Supabase)
Create a Docker web service. Dockerfile path: `examples/backend/Dockerfile`; build context: `examples`.
Set the variables above and `SPRING_PROFILES_ACTIVE=prod`. For Supabase use the Session pooler:
`jdbc:postgresql://HOST:5432/postgres?sslmode=require`, with the pooler user name.
The production profile runs Flyway and JPA in the `a11_demo` schema. The configured database user must be able to create that schema on the first run.
