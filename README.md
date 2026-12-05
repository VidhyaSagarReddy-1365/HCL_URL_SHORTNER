# LinkVault

LinkVault is a Spring Boot URL shortener backed by PostgreSQL.

## Run with Docker Compose

Requirements: Docker with the Compose plugin.

```bash
docker compose up --build
```

The application starts at `http://localhost:8080` after PostgreSQL passes its
health check. Compose uses `local_dev_password` for local development. Set
`POSTGRES_PASSWORD` in the environment (or in a root `.env` file) to override it.

Create a short URL:

```bash
curl -i http://localhost:8080/api/v1/urls \
  -H 'Content-Type: application/json' \
  -d '{"originalUrl":"https://example.com","expiresAt":"2099-01-01T00:00:00"}'
```

`expiresAt` is optional. If supplied, it must be a future local date/time.
`expireAt` is also accepted as an input alias.
Open the returned `shortUrl` to redirect to the original destination. Expired
or disabled links return HTTP 410, and unknown links return HTTP 404.

Stop the containers with `docker compose down`. Add `-v` only when you intend to
delete the persisted PostgreSQL data volume.

## Run the application outside Docker

Start just PostgreSQL first:

```bash
docker compose up -d postgres
```

Then run the Spring Boot application from this directory:

```bash
./mvnw spring-boot:run
```

The default connection settings in `application.properties` match the Compose
database when connecting from the host. Override `SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for another
PostgreSQL instance.

## Create an account

The `POST /signin` endpoint creates a new account (registration). In Postman, choose **POST**
`http://localhost:8080/signin`, select **Body → raw → JSON**, and send:

```json
{
  "username": "link_user",
  "password": "secure-pass-123"
}
```

A valid new account returns **201 Created** with its id, username, and creation
time. Passwords are stored as BCrypt hashes and are never included in the
response. Invalid input returns **400 Bad Request**; a username already in use
returns **409 Conflict**.
Usernames may include single spaces between name parts. Passwords must be at
least 8 characters long.

## Log in

Use **POST** `http://localhost:8080/login` with **Body → raw → JSON**:

```json
{
  "username": "link_user",
  "password": "secure-pass-123"
}
```

Correct credentials return **200 OK** with `"success": true`. Unknown usernames
and incorrect passwords both return **401 Unauthorized** with the same generic
message. Passwords are checked against their BCrypt hashes; they are not stored
or returned in plain text. This endpoint verifies credentials only; it does not
issue a session or authentication token.

## Validation

The create endpoint uses Jakarta Bean Validation. `originalUrl` is required,
limited to 2040 characters, and must be an absolute HTTP or HTTPS URL.
`expiresAt`, when provided, must be in the future. Invalid requests receive an
HTTP 400 response.

## OpenAPI and Swagger

The application exposes generated OpenAPI documentation at
`http://localhost:8080/v3/api-docs` and its bundled Swagger UI at
`http://localhost:8080/swagger-ui.html`.

To use the separately running Swagger Editor on port 8082:

1. Start the application and its PostgreSQL database using the instructions
   above.
2. Open `http://localhost:8082/`.
3. Paste or import [`docs/openapi.yaml`](docs/openapi.yaml) into the editor.
4. Use **Try it out** to call the local API. The application allows browser
   requests from `http://localhost:8082` for this purpose.

The OpenAPI server URL is `http://localhost:8080`. If the editor is served from
a different origin, set `APP_SWAGGER_EDITOR_ORIGIN` to that origin before
starting the application. This Swagger Editor origin setting is only for local
documentation/testing; do not expose the API or Swagger UI publicly without
reviewing your production CORS and API-access policies.
