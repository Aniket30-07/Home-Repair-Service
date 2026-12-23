# Home Repair Service Hub

Spring Boot REST API for customer profiles and repair requests. Profiles and requests are stored in a file-backed H2 database at `./data/home-repair-service-hub`, so records survive application restarts.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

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
