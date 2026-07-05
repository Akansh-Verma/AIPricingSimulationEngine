# pricing-ingestion-service

Phase 1 microservice: CSV upload, parsing, validation, month-over-month comparison, and audit logging.

## Run locally

```bash
# From repo root
docker-compose up -d
mvn spring-boot:run -pl pricing-ingestion-service
```

Service: http://localhost:8080  
Swagger: http://localhost:8080/swagger-ui.html

## CSV schemas

### Triad (`*_YYYYMM.csv`)

| Header | Rules |
|--------|--------|
| SEGMENT_ID | Required, normalized uppercase |
| PRODUCT_CODE | Required |
| INTEREST_RATE | 0–100 |
| MARGIN_BP | Integer ≥ 0 |
| EFFECTIVE_DATE | ISO date |
| STATUS | ACTIVE or INACTIVE |

### PRF (`*_YYYYMM.csv`)

| Header | Rules |
|--------|--------|
| SEGMENT_ID | Required |
| RISK_CATEGORY | Required |
| PROBABILITY_OF_DEFAULT | 0–100 |
| LOSS_GIVEN_DEFAULT | 0–100 |
| EXPOSURE_AT_DEFAULT | ≥ 0 |
| EFFECTIVE_DATE | ISO date |
| STATUS | ACTIVE or INACTIVE |

Filename pattern: `*_YYYYMM.csv` or `*_YYYYMM.csv.gz`

## Example requests

### Upload

```bash
curl -X POST "http://localhost:8080/api/v1/files/upload" \
  -H "Content-Type: multipart/form-data" \
  -F "file=@triad_202406.csv" \
  -F "fileType=TRIAD" \
  -F "uploadedBy=user@example.com"
```

### Get file metadata

```bash
curl "http://localhost:8080/api/v1/files/{file-id}"
```

### Compare scenarios

```bash
curl -X POST "http://localhost:8080/api/v1/scenarios/compare" \
  -H "Content-Type: application/json" \
  -d '{"baselineFileId":"<uuid>","currentFileId":"<uuid>"}'
```

### Get scenario

```bash
curl "http://localhost:8080/api/v1/scenarios/{scenario-id}"
```

### Get deltas

```bash
curl "http://localhost:8080/api/v1/scenarios/{scenario-id}/delta"
```

### List files

```bash
curl "http://localhost:8080/api/v1/files?page=0&size=20"
```

## Sample response (upload)

```json
{
  "id": "uuid",
  "fileName": "triad_202406.csv",
  "type": "TRIAD",
  "month": 6,
  "year": 2024,
  "rowCount": 100,
  "status": "PARSED",
  "uploadedAt": "2024-06-02T10:30:00",
  "uploadedBy": "user@example.com",
  "validationSummary": {
    "passed": true,
    "warnings": [],
    "parseTime": "0.12s"
  }
}
```

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `pricing.storage.base-path` | temp dir | Uploaded file storage for compare re-parse |
| `pricing.upload.max-per-hour` | 10 | Per-user upload rate limit |
| `spring.servlet.multipart.max-file-size` | 500MB | Max upload size |
