# Railway Deployment Guide

Deployment guide for the **pricing-ingestion-service** on [Railway](https://railway.app).

---

## Pre-Deployment Checklist

### Completed in this repo

- [x] `application-prod.yml` — production profile with env-var configuration
- [x] `Dockerfile` — multi-stage Maven build + JRE 21 runtime
- [x] `railway.toml` — health check at `/actuator/health`
- [x] Spring Boot Actuator — health + info endpoints
- [x] `PORT` environment variable for server binding
- [x] PostgreSQL via `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`, `PGDATABASE`
- [x] Configurable file upload storage (`PRICING_STORAGE_BASE_PATH`)
- [x] JWT secret required in production (`JWT_SECRET`)
- [x] Test user seeding disabled in prod (`app.seed-users.enabled=false`)
- [x] Swagger UI + OpenAPI docs publicly accessible
- [x] CORS configurable via `CORS_ALLOWED_ORIGINS`
- [x] Global exception handler with structured `ApiErrorResponse`
- [x] Request validation on DTOs

### Must fix / configure before go-live

| Priority | Item | Action |
|----------|------|--------|
| **Critical** | JWT secret | Set `JWT_SECRET` (≥ 32 chars) in Railway variables |
| **Critical** | PostgreSQL | Add Railway PostgreSQL plugin; link env vars to service |
| **Critical** | Admin users | Create production users via SQL or one-time script — seed users are **disabled** in prod |
| **Critical** | Persistent storage | Mount Railway volume at `/data/uploads` OR accept ephemeral uploads |
| **High** | Database migrations | Currently uses `JPA_DDL_AUTO=update`; add Flyway before schema changes in prod |
| **High** | CORS | Set `CORS_ALLOWED_ORIGINS` to your frontend URL(s) |
| **Medium** | Rate limiting | In-memory limiter resets on restart; consider Redis for multi-instance |
| **Medium** | Logging | Add log aggregation (Railway logs are ephemeral) |
| **Low** | pgvector | Docker Compose provisions it; unused in Phase 1 code |

---

## Required Environment Variables

### Mandatory (production)

| Variable | Description | Example |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Activates prod profile | `prod` |
| `JWT_SECRET` | HMAC signing key (≥ 32 characters) | `openssl rand -base64 48` |
| `PGHOST` | PostgreSQL host (auto-set by Railway plugin) | `containers-us-west-xxx.railway.app` |
| `PGPORT` | PostgreSQL port | `5432` |
| `PGUSER` | PostgreSQL username | `postgres` |
| `PGPASSWORD` | PostgreSQL password | *(from Railway)* |
| `PGDATABASE` | Database name | `railway` |

### Optional (with defaults)

| Variable | Default | Description |
|----------|---------|-------------|
| `PORT` | `8080` | HTTP port (Railway sets automatically) |
| `PRICING_STORAGE_BASE_PATH` | `/data/uploads` | Uploaded CSV storage directory |
| `UPLOAD_MAX_PER_HOUR` | `10` | Per-user upload rate limit |
| `JWT_EXPIRATION_MS` | `3600000` | Access token TTL (1 hour) |
| `JWT_REFRESH_EXPIRATION_MS` | `86400000` | Refresh token TTL (24 hours) |
| `JPA_DDL_AUTO` | `update` | Hibernate schema mode (`validate` recommended after migrations) |
| `DB_POOL_SIZE` | `10` | HikariCP max pool size |
| `CORS_ALLOWED_ORIGINS` | *(empty = allow all patterns)* | Comma-separated frontend origins |
| `MAX_FILE_SIZE` | `500MB` | Multipart max file size |
| `MAX_REQUEST_SIZE` | `500MB` | Multipart max request size |

### Alternative datasource override

Instead of `PG*` variables, you can set Spring Boot standard vars:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/dbname
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=secret
```

---

## Startup Instructions

### Local Docker build & run

```bash
# Build image
docker build -t pricing-ingestion .

# Run with local Postgres (docker-compose)
docker-compose up -d
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e JWT_SECRET="your-production-secret-at-least-32-characters-long" \
  -e PGHOST=host.docker.internal \
  -e PGPORT=5432 \
  -e PGUSER=pricing_user \
  -e PGPASSWORD=pricing_pass \
  -e PGDATABASE=pricing_db \
  -e SEED_USERS_ENABLED=true \
  pricing-ingestion
```

### Railway deployment

1. **Create project** on Railway and connect this GitHub repository.
2. **Add PostgreSQL** — Railway injects `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`, `PGDATABASE`.
3. **Configure the web service** variables:

   ```
   SPRING_PROFILES_ACTIVE=prod
   JWT_SECRET=<generate-a-strong-secret>
   CORS_ALLOWED_ORIGINS=https://your-frontend.app
   ```

4. **Deploy** — Railway detects `Dockerfile` via `railway.toml`.
5. **Verify health**:

   ```bash
   curl https://<your-app>.up.railway.app/actuator/health
   # {"status":"UP"}
   ```

6. **Open Swagger**: `https://<your-app>.up.railway.app/swagger-ui.html`

7. **Create admin user** (seed disabled in prod):

   ```sql
   INSERT INTO users (username, password, email, role, enabled, created_at, updated_at)
   VALUES ('admin', '$2a$10$...bcrypt-hash...', 'admin@company.com', 'ADMIN', true, NOW(), NOW());
   ```

### Maven build (without Docker)

```bash
mvn clean package -DskipTests
java -jar pricing-ingestion-service/target/pricing-ingestion-service-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

---

## Health & Monitoring Endpoints

| Endpoint | Auth | Purpose |
|----------|------|---------|
| `GET /actuator/health` | Public | Railway health checks |
| `GET /actuator/info` | Authenticated | App info |
| `GET /swagger-ui.html` | Public | API documentation |
| `GET /api-docs` | Public | OpenAPI JSON |

---

## File Storage on Railway

Railway containers have **ephemeral filesystems**. Uploaded CSV files are stored on disk for re-parsing during comparison.

**Options:**

1. **Railway Volume** — mount at `/data/uploads` (recommended for Phase 1)
2. **Accept ephemeral** — uploads lost on redeploy; metadata remains in DB but compare will fail for old files
3. **Phase 2+** — migrate to S3/R2 object storage

Set in Railway:

```
PRICING_STORAGE_BASE_PATH=/data/uploads
```

And attach a volume mounted at `/data/uploads`.

---

## Troubleshooting

| Symptom | Likely cause | Fix |
|---------|--------------|-----|
| App crashes on start | Missing `JWT_SECRET` | Set env var |
| DB connection refused | PG vars not linked | Reference PostgreSQL service in Railway |
| 401 on all API calls | No users in DB | Insert users manually |
| Compare fails for old files | Ephemeral storage | Add Railway volume |
| CORS errors from frontend | Origins not set | Set `CORS_ALLOWED_ORIGINS` |
