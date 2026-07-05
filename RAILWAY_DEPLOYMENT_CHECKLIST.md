# Railway deployment checklist

## 1. Production profile
- Set `SPRING_PROFILES_ACTIVE=prod` for Railway.
- The service will use [pricing-ingestion-service/src/main/resources/application-prod.yml](pricing-ingestion-service/src/main/resources/application-prod.yml) automatically.

## 2. Configuration from environment variables
All relevant runtime values are sourced from environment variables, including:
- PostgreSQL connection settings
- JWT secret and expiration
- CORS origins
- File upload storage path
- Upload rate limit and multipart size limits

## 3. PostgreSQL on Railway
- Add a PostgreSQL service in Railway.
- Railway will inject `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`, and `PGDATABASE`.
- The app will use those values automatically through the production profile.

## 4. Port binding
- Railway provides `PORT` at runtime.
- Spring Boot listens on `${PORT:8080}`.

## 5. Docker deployment
- A root Dockerfile is provided for containerized deployment.
- The image builds the Maven application and exposes port 8080.

## 6. Maven build
Verified with:
```bash
mvn -pl pricing-ingestion-service -am -DskipTests package
```

## 7. Swagger and Actuator
The app exposes:
- Swagger UI: `/swagger-ui.html`
- OpenAPI docs: `/api-docs`
- Health: `/actuator/health`

## 8. File storage
Uploaded files are stored under `pricing.storage.base-path`, which is controlled by `PRICING_STORAGE_BASE_PATH`.
On Railway, use a persistent volume mounted at `/data/uploads` for durable storage.

## Required environment variables
```bash
SPRING_PROFILES_ACTIVE=prod
JWT_SECRET=<strong-secret>
PGHOST=<railway-postgres-host>
PGPORT=5432
PGUSER=<railway-postgres-user>
PGPASSWORD=<railway-postgres-password>
PGDATABASE=<railway-postgres-db>
PORT=8080
PRICING_STORAGE_BASE_PATH=/data/uploads
CORS_ALLOWED_ORIGINS=https://your-frontend.example
UPLOAD_MAX_PER_HOUR=10
JPA_DDL_AUTO=validate
DB_POOL_SIZE=10
```

## Startup instructions
### Build locally
```bash
docker build -t pricing-ingestion .
```

### Run locally
```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e JWT_SECRET=change-me-in-production \
  -e PGHOST=host.docker.internal \
  -e PGPORT=5432 \
  -e PGUSER=pricing_user \
  -e PGPASSWORD=pricing_pass \
  -e PGDATABASE=pricing_db \
  -e PRICING_STORAGE_BASE_PATH=/data/uploads \
  pricing-ingestion
```

### Railway deploy
1. Connect the repository to Railway.
2. Add a PostgreSQL plugin and link it to the service.
3. Set the environment variables above.
4. Deploy.
5. Verify the health endpoint:
```bash
curl https://<your-app>.up.railway.app/actuator/health
```
