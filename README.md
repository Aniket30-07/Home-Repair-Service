# Home Repair Service Hub

Spring Boot REST API for customer profiles and repair requests. PostgreSQL stores the profiles and requests.

## Run locally with PostgreSQL

Start the PostgreSQL service (Docker required):

```powershell
docker compose up -d
```

The local database listens on `localhost:5432`. The Compose file uses a named volume, so data survives container restarts. Its default credentials are for local development only; set `DB_PASSWORD` before starting Compose and the application to use a different password.

Start the API:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

The default connection settings are database `home_repair_service`, user `home_repair_user`, password `home_repair_dev`. Override them with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables. For example, in PowerShell:

```powershell
$env:DB_PASSWORD = "your-local-password"
docker compose up -d
.\mvnw.cmd spring-boot:run
```

The same environment variables are used when running the test suite, so PostgreSQL must be running first:

```powershell
.\mvnw.cmd test
```

## Endpoints

- `POST`, `GET` `/api/profiles`; `GET`, `PUT`, `PATCH` `/api/profiles/{id}`; `GET` `/api/profiles/search?tag=north-district`
- `POST`, `GET` `/api/listings`; `GET`, `PUT`, `PATCH` `/api/listings/{id}`; `GET` `/api/listings/search?tag=plumbing`; `GET` `/api/listings/by-owner/{ownerId}`

Create and replace requests supply the full editable state. PATCH changes only fields present in the request. An omitted field is unchanged; an explicitly supplied `null` is rejected with HTTP 400 because these fields are required. PATCH with no fields is also rejected.

Example profile:

```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```

Example listing (use the created profile's ID as `ownerId`):

```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```

Run the automated API and persistence checks with:

```powershell
.\mvnw.cmd test
```
