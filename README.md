# site backend

App written in Java for smart home stuff, dashboard and management of md documents. By default, this project needs Postgres and Keycloak instances.

### Setup

    $ cp .env.dist .env

For Keycloak setup in the `.env` file, set `ISSUER_URI` and `JWK_SET_URI` as links to your Keycloak instance.
In the [site](https://github.com/SamuelSlavka/site) repo set as following (`site` is the name of the realm):

    ISSUER_URI=http://localhost:8080/realms/site
    JWK_SET_URI=http://localhost:8080/realms/site/protocol/openid-connect/certs

Also set `POSTGRES_USER` and `POSTGRES_PASSWORD` to match your preferred DB credentials.

### Running with Docker Compose (recommended)

Docker Compose builds the application and starts both the backend and Postgres:

    $ docker compose up --build

The API will be available at `http://localhost:8090`.
Swagger UI is at `http://localhost:8090/api/v1/docs`.

To run in the background:

    $ docker compose up --build -d

To stop:

    $ docker compose down

### Running locally

Requires a running Postgres instance. Start only the database via Compose:

    $ docker compose up postgres -d

#### Requirements

- Java 21
- Maven (or use the included Maven Wrapper)

#### Install and run:

    $ ./mvnw clean install
    $ ./mvnw spring-boot:run

For in-memory H2 development (no Postgres needed — recursive section queries won't work):

    $ PROFILE=test ./mvnw spring-boot:run

### CI/CD

The GitHub Actions workflow (`.github/workflows/blank.yml`) runs on every push and pull request to `main`:

1. **test** — builds and runs tests via Maven (runs on all pushes and PRs)
2. **build-push** — builds the Docker image and pushes to Docker Hub (main branch only)
3. **deploy** — pulls the new image and restarts the container on the remote server (main branch only)

The following repository secrets must be configured under **Settings → Secrets and variables → Actions**:

| Secret | Description |
|---|---|
| `DOCKER_HUB_USERNAME` | Docker Hub username |
| `DOCKER_HUB_ACCESS_TOKEN` | Docker Hub access token (not your password) |
| `HOST` | SSH host of the deployment server |
| `USERNAME` | SSH username on the deployment server |
| `KEY` | SSH private key for the deployment server |
| `SERVER_ENV_PROD` | Full contents of the production `.env` file |

### Modular architecture

Code is being modernized into a modular monolith under `com.backend.api.modules` with module slices:

- `wiki`
- `smart`
- `scheduled`
- `game`

Each module follows layered packages:

- `api`
- `application`
- `domain`
- `infrastructure`

Dependency direction rules:

- `api -> application -> domain`
- `infrastructure -> application/domain`
- controllers should not depend on repositories directly
