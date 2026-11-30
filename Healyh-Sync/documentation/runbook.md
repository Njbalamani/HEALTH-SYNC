# Runbook

## Health checks

```powershell
docker compose ps
docker compose health
curl.exe http://localhost:8080/actuator/health
curl.exe http://localhost:5173/healthz
```

Expected result: all services are `healthy`; the actuator reports `UP`; the frontend returns `ok`.

Service endpoints:

| Service | Check |
| --- | --- |
| PostgreSQL | `docker compose exec postgres pg_isready -U healthsync -d healthsync` |
| Redis | `docker compose exec redis redis-cli ping` |
| Kafka | `docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list` |
| Backend | `curl.exe http://localhost:8080/actuator/health` |
| Frontend | `curl.exe http://localhost:5173/healthz` |
| pgAdmin | `docker compose --profile tools ps pgadmin` |

OpenAPI and Swagger UI are at `/v3/api-docs` and `/swagger-ui.html` on port 8080.

## Logs

```powershell
docker compose logs -f backend
docker compose logs --since 30m postgres redis kafka
docker compose logs --tail=200 frontend
```

Correlate a user report with the `X-Correlation-Id` header. Audit events are in `audit_logs`; do not search logs for clinical content because logs should not contain it.

## Backups

Database:

```powershell
docker compose exec -T postgres sh -c 'pg_dump -U healthsync -Fc healthsync > /tmp/healthsync-backup.dump'
docker compose cp postgres:/tmp/healthsync-backup.dump ./healthsync-backup.dump
```

Documents:

```powershell
docker run --rm -v healthsync_documents_data:/data -v ${PWD}:/backup alpine tar czf /backup/healthsync-documents.tgz -C /data .
```

Redis persistence is inside `redis_data`. Kafka metadata is inside `kafka_data`, but business state remains recoverable from PostgreSQL and the outbox.

Restore database into a maintenance window:

```powershell
docker compose cp ./healthsync-backup.dump postgres:/tmp/healthsync-backup.dump
docker compose exec -T postgres pg_restore -U healthsync -d healthsync --clean --if-exists /tmp/healthsync-backup.dump
```

Restore documents into a stopped stack before restarting the backend:

```powershell
docker compose stop backend
docker run --rm -v healthsync_documents_data:/data -v ${PWD}:/backup alpine tar xzf /backup/healthsync-documents.tgz -C /data
docker compose start backend
```

Verify backups by restoring to a separate database and comparing row counts and a sample document checksum.

## Common failures

### Ports already in use

Symptoms: `bind: address already in use`, or service never becomes healthy. Identify the owner and stop the conflicting process or change host port mappings in `docker-compose.yml`.

### Backend unhealthy with database errors

Check `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `POSTGRES_PASSWORD`. Confirm the database is healthy before the backend starts:

```powershell
docker compose exec postgres pg_isready -U healthsync -d healthsync
```

### Authentication failures after restart

Verify `JWT_SECRET` and `JWT_REFRESH_SECRET` did not change. Changing signing keys invalidates existing tokens; users must sign in again. Check that the two secrets differ and are valid base64 with at least 32 decoded bytes.

### Encryption errors

`HEALTHSYNC_ENCRYPTION_KEY` must decode to exactly 32 bytes. A wrong or rotated key prevents decryption of existing protected fields. Recover the prior key version and follow the rotation procedure; never overwrite the only copy.

### Kafka not healthy

Inspect controller logs with `docker compose logs kafka`. Confirm `CLUSTER_ID` is stable, `kafka_data` is not corrupt, and `KAFKA_ADVERTISED_LISTENERS` points to `kafka:9092` for other containers. Do not delete `kafka_data` to fix an event issue without an approved recovery plan.

### Frontend loads but API calls fail

Confirm `VITE_API_URL` was set at image build time, then rebuild the frontend. The browser calls `http://localhost:8080/api/v1` by default. Check CORS configuration for other origins and confirm the backend is healthy.

### Blank SPA page on deep links

The nginx config must use `try_files $uri $uri/ /index.html;`. If a custom config replaced it, restore the SPA fallback and rebuild the frontend image.

### Uploads fail

Check free disk space, upload size limits, malware scanner availability, and that the `documents_data` volume is mounted at `/app/storage/documents` with write permission for the backend user.

### Slow startup after a secret change

Health checks intentionally wait for dependencies. Review `depends_on` conditions and allow the configured start periods before declaring failure.

## Maintenance

```powershell
docker compose pull
docker compose up -d --build
docker compose image ls
docker system df
```

Rebuild after changing Dockerfiles, frontend environment variables, or dependency manifests. Use `docker compose down -v` only for an intentional full data reset.
