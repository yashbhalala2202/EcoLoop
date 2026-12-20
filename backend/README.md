# EcoLoop Backend

Spring Boot REST API using Java 17, Maven, Spring Data JPA, Spring Security, and MySQL.

## Run from IntelliJ IDEA

1. Open the repository root or `backend/pom.xml` in IntelliJ IDEA.
2. Set the Project SDK to Java 17 and import the Maven project. The local project SDK setting is set to Java 17; if IntelliJ does not have an SDK named `17`, select the installed Temurin JDK 17 in Project Structure.
3. Ensure MySQL is running and create/use the `ecoloop` database. The JDBC URL enables database creation for a local MySQL account that has permission.
4. Configure `DB_USERNAME` and `DB_PASSWORD` in the run configuration environment for your local MySQL account.
5. Run `com.ecoloop.backend.EcoLoopBackendApplication`.
6. Open `http://localhost:8080/api/v1/health` and `http://localhost:8080/swagger-ui.html`.

The committed `application.properties` contains local defaults and environment-variable overrides. `src/main/resources/application-local.properties` is ignored by Git and may contain developer-specific overrides; do not commit credentials.

## Build and test

From the repository root:

```shell
mvn -f backend/pom.xml verify
```

Tests use an in-memory H2 database and do not require a running MySQL server. The local application profile uses MySQL and requires `DB_USERNAME` and `DB_PASSWORD`.

## API security and CORS

The health endpoint and OpenAPI documentation are public so local setup can be checked. Other API paths require authentication and return 401 until JWT authentication is added in the authentication sprint. CORS allows the Vite development origin `http://localhost:5173`.
