# Film Festival Submission Portal

SST Spring Boot Lab 03. A REST API for a directory of filmmakers and the draft film entries they manage.
A filmmaker can own many film entries. Requests are validated, every error has the same JSON shape, and every
list is paginated.

Built with Java 17, Spring Boot, Spring Data JPA, Bean Validation, Flyway and PostgreSQL.

## Setup

You need:

- JDK 17 or newer
- PostgreSQL
- Docker (only for the tests)

Maven is not needed; `./mvnw` downloads it.

## Database

Create an empty database:

```bash
createdb -h localhost -U postgres film_festival
```

Flyway creates the tables on startup (`src/main/resources/db/migration`), and Hibernate only validates them.

The connection is read from these environment variables:

| Variable      | Default                                         |
|---------------|-------------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/film_festival` |
| `DB_USERNAME` | `postgres`                                      |
| `DB_PASSWORD` | `postgres`                                      |

## Run

```bash
./mvnw spring-boot:run
```

The API is then available at `http://localhost:8080`.

## Test

With Docker running:

```bash
./mvnw test
```

The tests start their own PostgreSQL container, so they do not touch your database.

## Endpoints

| Method | Path                               | Purpose                     |
|--------|------------------------------------|-----------------------------|
| POST   | `/api/profiles`                    | Create a profile            |
| GET    | `/api/profiles`                    | List profiles               |
| GET    | `/api/profiles/{id}`               | Get one profile             |
| PUT    | `/api/profiles/{id}`               | Replace a profile           |
| PATCH  | `/api/profiles/{id}`               | Update some fields          |
| GET    | `/api/profiles/search?tag=`        | Find profiles by tag        |
| POST   | `/api/listings`                    | Create a film entry         |
| GET    | `/api/listings`                    | List film entries           |
| GET    | `/api/listings/{id}`               | Get one film entry          |
| PUT    | `/api/listings/{id}`               | Replace a film entry        |
| PATCH  | `/api/listings/{id}`               | Update some fields          |
| GET    | `/api/listings/search?tag=`        | Find film entries by tag    |
| GET    | `/api/listings/by-owner/{ownerId}` | Film entries of one profile |

The five list routes (both lists, both searches and by-owner) are paginated. See [Pagination](#pagination).

## Examples

These assume an empty database, so the first profile and film entry get ID 1. Otherwise, use the IDs
returned by the create requests.

### Profiles

```bash
# Create (201)
curl -i -X POST http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}'

# List and get one
curl -i 'http://localhost:8080/api/profiles?page=0&size=10'
curl -i http://localhost:8080/api/profiles/1

# Replace
curl -i -X PUT http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mira Sen","email":"mira@example.test","bio":"Documentary filmmaker","tags":["documentary"]}'

# Patch one field
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{"bio":"Independent documentary filmmaker"}'

# Search by tag (case does not matter)
curl -i 'http://localhost:8080/api/profiles/search?tag=Documentary'
```

### Film entries

```bash
# Create (201)
curl -i -X POST http://localhost:8080/api/listings \
  -H 'Content-Type: application/json' \
  -d '{"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}'

# List and get one
curl -i http://localhost:8080/api/listings
curl -i http://localhost:8080/api/listings/1

# Replace
curl -i -X PUT http://localhost:8080/api/listings/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Night Market","synopsis":"An evening market","tags":["short-film"],"ownerId":1}'

# Patch one field
curl -i -X PATCH http://localhost:8080/api/listings/1 \
  -H 'Content-Type: application/json' \
  -d '{"synopsis":"Short documentary about an evening market"}'

# Search by tag, and list by owner
curl -i 'http://localhost:8080/api/listings/search?tag=short-film'
curl -i http://localhost:8080/api/listings/by-owner/1
```

### Errors

```bash
# 400: invalid fields
curl -i -X POST http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' -d '{"name":" ","email":"not-an-email"}'

# 400: invalid ID and paging
curl -i http://localhost:8080/api/profiles/0
curl -i 'http://localhost:8080/api/listings?size=101'

# 404: missing record or owner
curl -i http://localhost:8080/api/profiles/999
curl -i http://localhost:8080/api/listings/by-owner/999

# 409: email already used
curl -i -X POST http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' \
  -d '{"name":"Other","email":"MIRA@example.test","bio":"Another filmmaker","tags":[]}'
```

Every error has the same body. `errors` maps field or parameter names to messages, and is `{}` when the problem
is not about a particular field:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/listings",
  "errors": {
    "size": "must be less than or equal to 100"
  }
}
```

| Status | When                                                                                   |
|--------|----------------------------------------------------------------------------------------|
| 400    | Invalid field or parameter, malformed JSON, wrong parameter type, missing `tag`        |
| 404    | Missing profile, film entry or owner, or unknown route                                 |
| 405    | Method not allowed on the route                                                        |
| 406    | The client does not accept JSON                                                        |
| 409    | Email already used by another profile                                                  |
| 415    | The request body is not JSON                                                           |
| 500    | Unexpected error. The message is only `Internal server error`; the cause is logged     |

## Pagination

`page` starts at 0 (default 0). `size` is 1 to 100 (default 10). Results are sorted by ID, oldest first.

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

A page past the end returns 200 with empty `content` and the correct totals.

## Postman collection

Import `postman/film-festival-submission-portal.postman_collection.json` into Postman and run the folders in
order: Profiles, Listings, then Errors. Each request checks its status code and response body, and the create
requests save the new IDs for the requests after them. The collection uses a unique email on every run, so it
can be repeated on a database that already has data. `baseUrl` defaults to `http://localhost:8080`.

To run it from the command line with the application started:

```bash
npx newman run postman/film-festival-submission-portal.postman_collection.json
```

## DTO decisions

Controllers only accept request DTOs and return response DTOs; entities are never exposed.

| Resource | Request fields                         | Response fields                              |
|----------|----------------------------------------|----------------------------------------------|
| Profile  | `name`, `email`, `bio`, `tags`         | `id`, `name`, `email`, `bio`, `tags`         |
| Entry    | `title`, `synopsis`, `tags`, `ownerId` | `id`, `title`, `synopsis`, `tags`, `ownerId` |

| Field             | Rule                                               |
|-------------------|----------------------------------------------------|
| `name`, `title`   | Required, 2 to 100 characters after trimming       |
| `email`           | Required, valid format, at most 254 characters     |
| `bio`, `synopsis` | Required, 5 to 1000 characters after trimming      |
| `tags`            | Required, 0 to 10 tags, each 1 to 40 characters    |
| `ownerId`         | Required, positive whole number                    |
| `tag` in a search | Required, 1 to 40 characters after trimming        |

- IDs are generated by the database and cannot be set or changed by a request. IDs in a URL must be positive.
- A film entry refers to its owner by `ownerId`. The profile must exist, otherwise the response is 404.
- Emails are unique regardless of case, enforced by a unique index.
- Tags are stored trimmed and lowercased, without duplicates. Search matches a whole tag only.

### PUT, PATCH and null

- **PUT** replaces the whole record, so every field is required.
- **PATCH** changes only the supplied fields, which follow the same rules as above. An omitted field stays as it
  is, an explicit `null` is rejected with 400, and `{}` changes nothing.
- In a PATCH, `"tags": []` removes all tags.
- A PATCH with `ownerId` moves the film entry to another existing profile.

## Verification results

Run on 30 December 2026.

**Automated tests** (`./mvnw test`, PostgreSQL in Testcontainers): 36 tests, 0 failures. They include a
simulated unexpected exception to check the safe 500 response, which a real request cannot cause.

**Postman collection** (run with Newman against the running application): 37 requests, 86 checks, 0 failures.
