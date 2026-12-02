# URL Shortener (Spring Boot + Maven)

## Requirements
- Java 17+
- Maven 3.9+

## Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080 for the web UI.

## Test / package
```bash
mvn test
mvn clean package && java -jar target/url-shortener-1.0.0.jar
```

## API

| Method | Path | Description |
|--------|------|-------------|
| POST   | `/api/urls` | Create a short URL |
| GET    | `/api/urls/{code}` | Stats (click count, expiry) |
| DELETE | `/api/urls/{code}` | Delete a short URL |
| GET    | `/{code}` | 302 redirect to the original URL |

```bash
curl -X POST localhost:8080/api/urls -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com/very/long/path","customAlias":"demo","expiresInDays":30}'

curl -i localhost:8080/demo
curl localhost:8080/api/urls/demo
```
`customAlias` and `expiresInDays` are optional.

## Configuration (`application.properties`)
- `app.base-url`: public base used in returned short links (set to your domain)
- `app.code-length`: length of generated codes (default 7)
- `spring.datasource.*`: H2 file DB by default

### Using PostgreSQL
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/urls
spring.datasource.username=postgres
spring.datasource.password=secret
spring.h2.console.enabled=false
```

## Design notes
- Codes are random base62 from `SecureRandom`, with collision retry (unique DB index as the final guard).
- Only `http`/`https` URLs are accepted (blocks `javascript:` and similar).
- Click counts use an atomic SQL `UPDATE ... SET clickCount = clickCount + 1`.
- Redirects are `302` with `no-store` so every click is counted.
- Expired links return `410 Gone`; an hourly job deletes them.
- Errors use RFC 7807 `ProblemDetail` responses.
