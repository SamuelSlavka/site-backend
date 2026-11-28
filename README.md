# site backend

REST API for [samsla.org](https://samsla.org): a markdown wiki, a smart-home dashboard (devices and measurements), and scheduled weather data.

Java 25 · Spring Boot 4.2 · PostgreSQL · Flyway · Keycloak (OAuth2 resource server)

## Running locally

The simplest way is `./dev.sh` in the [site](https://github.com/SamuelSlavka/site) repo, which starts Postgres, Keycloak, this backend and the frontend together.

To run the backend on its own (with the `site` dev containers running):

    $ cp .env.dist .env       # first time only; defaults match the site dev stack
    $ ./mvnw spring-boot:run

The API listens on http://localhost:8090. Swagger UI is at `/api/v1/docs` and requires a bearer token. With devtools, the app restarts when compiled classes change, for example when your IDE builds.

### Configuration

Values are read from environment variables or from `.env` in the working directory:

| Variable | Description |
| --- | --- |
| `PROFILE` | `psql` (default): Postgres at `localhost:5435/site`. `test`: Postgres at `localhost:5435/test`, schema recreated on each start. `dev`: in-memory H2, no database needed; recursive section queries do not work there. |
| `POSTGRES_USER`, `POSTGRES_PASSWORD` | Database credentials |
| `ISSUER_URI`, `JWK_SET_URI` | Keycloak realm used to validate tokens, e.g. `http://localhost:8080/realms/site` |
| `API_KEY` | Key that devices send in the `Api-Key` header when posting measurements |
| `OPEN_WEATHER_API` | OpenWeather API key; if empty, weather imports fail with a warning in the log |

## Build and test

    $ ./mvnw verify

Tests need Docker: repository and scheduler tests start a throwaway Postgres 17 with Testcontainers. They do not need `.env`, a local database, or network access to external APIs.

## Project layout

Packages under `com.backend.api`:

| Package | Contents |
| --- | --- |
| `wiki` | Articles, sections, revisions, categories (`/api/v1/articles`, `/api/v1/sections`) |
| `smart` | Devices and measurements (`/api/v1/devices`, `/api/v1/measurements`) |
| `scheduled` | OpenWeather import every 30 minutes (`/api/v1/scheduled`) |
| `security` | JWT resource-server config, Keycloak role mapping, CORS, URL access rules |
| `core` | Shared entities (soft delete, ownership), exceptions and the API error handler |

Database migrations live in `src/main/resources/db/migration` and run with Flyway on startup.

## Access rules

| Who | May |
| --- | --- |
| Anyone | Read public articles and sections, devices, measurements, weather; `GET /actuator/health` |
| Devices (`Api-Key` header) | `POST /api/v1/measurements` for a registered device |
| Signed-in users | Create articles; edit and delete their own content; add sections to publicly editable articles |
| `ADMIN` realm role | Everything above for all content; create and delete devices |

Wiki ownership rules live in `wiki/service/WikiPermissions`; URL rules in `security/config/WebSecurityConfig`. Only the `health` actuator endpoint is exposed.

Errors are returned as `{"status": "...", "message": "..."}`, e.g. `title: must not be blank` for invalid request bodies.

## Deployment

Pushing to `main` deploys to production. The GitHub Actions workflow builds and tests with `./mvnw`, pushes the `samsla/site-backend:latest` image to Docker Hub, and restarts the container on the server (`--network host`, port 8090, behind the nginx in the `site` repo).
