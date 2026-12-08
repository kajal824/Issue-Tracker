# Issue Tracker API (Spring Boot 3 + PostgreSQL)

Java 17, Maven, Spring Data JPA, Spring Security with a JWT in an HTTP-only cookie.
Lombok is used, so enable annotation processing in your IDE.

## Run
```bash
docker compose up -d          # PostgreSQL on :5432 (or use your own and set DB_URL/DB_USER/DB_PASSWORD)
mvn spring-boot:run           # API on :8080
```
Set `JWT_SECRET` (32+ characters) outside local dev, and `COOKIE_SECURE=true` behind HTTPS.
Tables are created automatically (`ddl-auto: update`).

## Endpoints
| Method | Route | Auth | Notes |
|---|---|---|---|
| POST | /api/auth/register | no | `{name,email,password}` -> 201 + cookie |
| POST | /api/auth/login | no | `{email,password}` -> 200 + cookie |
| POST | /api/auth/logout | no | clears cookie |
| GET | /api/auth/me | yes | current user |
| GET | /api/issues?search=&status=&priority= | yes | own issues only |
| POST | /api/issues | yes | `{title,description,priority,status}` |
| PUT | /api/issues/{id} | yes | full update of own issue |
| DELETE | /api/issues/{id} | yes | 204 |

Enums: `priority` = LOW | MEDIUM | HIGH, `status` = OPEN | IN_PROGRESS | RESOLVED.

## Quick test with curl
```bash
curl -c a.txt -H 'Content-Type: application/json' -d '{"name":"A","email":"a@x.com","password":"secret1"}' localhost:8080/api/auth/register
curl -b a.txt -H 'Content-Type: application/json' -d '{"title":"Login bug","description":"500 on login","priority":"HIGH","status":"OPEN"}' localhost:8080/api/issues
curl -b a.txt 'localhost:8080/api/issues?search=login&status=OPEN'
curl localhost:8080/api/issues            # 401 without cookie
# register user B (cookie file b.txt), then PUT/DELETE A's issue id -> 404
```

## Layers
controller (HTTP only) -> service (business rules, ownership) -> repository (data).
DTO records validate input; `GlobalExceptionHandler` maps errors to 400/401/404/409.

## Frontend (React + Vite) - `client/`
```bash
cd client
npm install
npm run dev        # http://localhost:5173
```
Vite proxies `/api` to `http://localhost:8080`, so the browser talks to one origin and the HTTP-only cookie works without CORS setup.
Pages: login / register, and a protected issue list with title search, status and priority filters, create/edit form, and delete with confirmation.
Start the backend first, then open http://localhost:5173.
