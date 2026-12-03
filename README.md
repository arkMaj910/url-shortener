# URL Shortener

Production-ready URL shortener with **Spring Boot 3**, **PostgreSQL**, **Maven**, and **Docker**.

## Features

- REST API + Web UI
- Custom aliases & expiration dates
- Click tracking (atomic counters)
- Secure: HTTPS-only URLs, input validation, non-root Docker user
- Hourly cleanup of expired links
- RFC 7807 error responses
- CI/CD with GitHub Actions

## Quick Start (Docker)

```bash
git clone https://github.com/your-username/url-shortener.git
cd url-shortener
cp .env.example .env
# Edit .env if needed
docker compose up -d --build
open http://localhost:8080
```

## Quick Start (Local)

```bash
# Requires: Java 21, Maven 3.9, PostgreSQL 16
# Set env vars or edit application.properties
mvn spring-boot:run
```

## Configuration

| Variable          | Default                 | Description                 |
|-------------------|-------------------------|-----------------------------|
| `DB_HOST`         | `localhost`             | PostgreSQL host             |
| `DB_PORT`         | `5432`                  | PostgreSQL port             |
| `DB_NAME`         | `url_shortener`         | Database name               |
| `DB_USER`         | `postgres`              | Database user               |
| `DB_PASSWORD`     | `postgres`              | Database password           |
| `APP_BASE_URL`    | `http://localhost:8080` | Public base for short links |
| `SERVER_PORT`     | `8080`                  | Server port                 |
| `APP_CODE_LENGTH` | `7`                     | Short code length           |

> **Never commit `.env`** — it's in `.gitignore`.

## API

| Method   | Path               | Description      |
|----------|--------------------|------------------|
| `POST`   | `/api/urls`        | Create short URL |
| `GET`    | `/api/urls/{code}` | Get stats        |
| `DELETE` | `/api/urls/{code}` | Delete short URL |
| `GET`    | `/{code}`          | Redirect (302)   |

**Create:**

```bash
curl -X POST http://localhost:8080/api/urls \
  -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com","customAlias":"demo","expiresInDays":30}'
```

**Redirect:**

```bash
curl -i http://localhost:8080/demo
```

## Build & Test

```bash
mvn test
mvn clean package
java -jar target/url-shortener-1.0.0.jar
```

## Docker

```bash
docker build -t url-shortener .
docker run -d -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PASSWORD=your-password \
  -e APP_BASE_URL=https://short.yourdomain.com \
  url-shortener
```

CI/CD (`.github/workflows/ci.yml`) runs tests and pushes Docker images to GHCR on every push to `main`.

## Design Notes

- **Codes**: Random base62 via `SecureRandom`, unique DB index as guard
- **Validation**: Only `http`/`https` URLs allowed
- **Clicks**: Atomic `UPDATE ... SET clickCount = clickCount + 1`
- **Redirects**: `302` + `Cache-Control: no-store`
- **Expiry**: `410 Gone` for expired; hourly `@Scheduled` cleanup
- **Security**: Non-root user, parameterized queries, RFC 7807 errors
