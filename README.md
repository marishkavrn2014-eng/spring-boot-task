# spring-boot-task
## Database
PostgreSQL runs in Docker; the schema is created from `db/init/01-schema.sql`.
```
docker compose down -v   # optional: drop any old data
docker compose up -d
```
## Run
```
./gradlew bootRun
```
- `GET /about` - public
- `GET /info` - requires auth (email/password, e.g. `user@example.com` / `password`)

## Evidence
In `docs/evidence/`:
- `db-schema.txt` - freshly created PostgreSQL schema (Docker in WSL)
- `db-users.txt` - user stored with a salted BCrypt hash
- `http-checks.txt` - `/about` is public, `/info` requires authentication
