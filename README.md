# Sample Web App

A Spring Boot sample that serves a static HTML page and an in-memory User CRUD
REST API.

## Requirements

- Java 21
- Maven 3.6.3 or later

## Run

```sh
mvn spring-boot:run
```

Open [http://localhost:8080/](http://localhost:8080/) for the static page and
[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
for the interactive API documentation.

## User API

The API is rooted at `/api/users`:

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/users` | List users |
| `GET` | `/api/users/{id}` | Get a user |
| `POST` | `/api/users` | Create a user |
| `PUT` | `/api/users/{id}` | Replace a user's details |
| `DELETE` | `/api/users/{id}` | Delete a user |

Example create request:

```sh
curl -i -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"firstname":"Ada","lastname":"Lovelace","birthday":"1815-12-10"}'
```

The server assigns each user a UUID. `birthday` uses the ISO-8601 date format
`YYYY-MM-DD`; first and last names must not be blank. The in-memory data is
shared while the application is running and is cleared on restart.

## Verify

```sh
mvn verify
```

Pull requests run the same Maven verification on Java 21.
