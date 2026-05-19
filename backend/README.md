# Humyn Operator API

Backend for the Humyn Labs operator app. FastAPI + Postgres in Docker.

## Stack

| Layer | Tech |
| --- | --- |
| Language | Python 3.12 |
| Framework | FastAPI (async) |
| ORM | SQLAlchemy 2.x (async) |
| DB | Postgres 16 |
| Auth | JWT (OAuth2 password flow) |
| Migrations | Alembic (Wired but disabled for V1 — `create_all` on startup) |
| Container | Docker Compose for local dev |

## Quick start (Docker — recommended)

Install Docker Desktop (https://www.docker.com/products/docker-desktop/), then:

```bash
cd backend
docker compose up --build
```

That brings up two containers:
- `db` — Postgres on `localhost:5432`
- `api` — FastAPI on `localhost:8000`

Verify:
- API root: <http://localhost:8000/>
- OpenAPI docs: <http://localhost:8000/docs>
- Swagger try-it-out: <http://localhost:8000/docs#/auth/login_auth_login_post>

## First-time bootstrap (create the admin user)

After `docker compose up`, the DB is empty. Create the first admin via the open-for-bootstrap `/auth/register` endpoint:

```bash
curl -X POST http://localhost:8000/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": "U-001",
    "name": "Ashish Noel",
    "email_or_phone": "ashish@humynlabs.ai",
    "password": "ChangeMeNow123!",
    "role": "admin"
  }'
```

Once that user exists, `/auth/register` will refuse any further calls. Subsequent users must be created by an admin via `POST /users` with a Bearer token.

## Login + grab a token

```bash
curl -X POST http://localhost:8000/auth/login \
  -F username=ashish@humynlabs.ai \
  -F password=ChangeMeNow123!
```

Response:
```json
{
  "access_token": "eyJhbGc...",
  "token_type": "bearer",
  "user_id": "U-001",
  "role": "admin"
}
```

Use it in subsequent requests:
```bash
TOKEN="eyJ..."
curl http://localhost:8000/auth/me -H "Authorization: Bearer $TOKEN"
```

## API surface

All endpoints (except `/`, `/health`, `/auth/login`, `/auth/register`) require a Bearer token.

| Group | Endpoints |
| --- | --- |
| auth | `POST /auth/register`, `POST /auth/login`, `GET /auth/me` |
| users | `POST/GET/PATCH/DELETE /users[/{id}]` — admin-only writes |
| sites | `POST/GET/DELETE /sites[/{id}]` |
| projects | `POST/GET/DELETE /projects[/{id}]` |
| task-types | `POST/GET/DELETE /task-types[/{id}]` |
| cameras | `POST/GET/DELETE /cameras[/{id}]` |
| sd-boxes | `POST/GET/DELETE /sd-boxes[/{id}]` |
| workers | `POST /workers/resolve` (auto-create on first biometric scan), plus CRUD |
| mount-events | `POST /mount-events`, `GET /mount-events?project_id=…` |
| sd-tag-events | `POST /sd-tag-events`, `GET /sd-tag-events?…` |

Full reference at `/docs` after the server is up.

## Project structure

```
backend/
├── Dockerfile             # python:3.12-slim image
├── docker-compose.yml     # Postgres + API
├── requirements.txt       # pinned deps
├── .env.example           # template — copy to .env for local non-docker run
├── alembic.ini            # wired for future migrations
├── alembic/               # (empty versions/ for now)
└── app/
    ├── main.py            # FastAPI app + lifespan(create_all) + router includes
    ├── config.py          # pydantic-settings env loader
    ├── db.py              # async engine + session factory
    ├── auth.py            # JWT, password hashing, current_user, require_roles
    ├── models.py          # 9 SQLAlchemy models
    ├── schemas.py         # Pydantic schemas (Create/Read/Update)
    └── routers/
        ├── _crud.py       # generic CRUD factory
        ├── auth.py        # register / login / me
        ├── users.py       # admin-only writes
        ├── sites.py
        ├── projects.py
        ├── task_types.py
        ├── cameras.py
        ├── sd_boxes.py
        ├── workers.py     # has special /resolve endpoint for biometric lookup
        ├── mount_events.py
        └── sd_tag_events.py
```

## Local dev without Docker

Requires Postgres 14+ running locally on port 5432.

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
# edit .env to point at your local Postgres if different
createdb humyn_operator    # if you haven't already
uvicorn app.main:app --reload
```

## Smoke test (after bootstrap)

```bash
TOKEN="<paste from /auth/login>"

# Create a site
curl -X POST http://localhost:8000/sites \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"site_id":"S-001","name":"Acme Garments","address":"Tirupur, TN","status":"approved"}'

# Create a project against that site
curl -X POST http://localhost:8000/projects \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "project_id":"P-001","project_name":"Acme Pilot",
    "site_id":"S-001","site_spoc_user_id":"U-001",
    "status":"planned","start_date":"2026-06-01",
    "approved_cameras":50,"approved_workers":80
  }'

# Register a camera
curl -X POST http://localhost:8000/cameras \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"camera_id":"CAM-001","qr_code_value":"QR-CAM-001","serial_number":"SN12345","mount_type":"head"}'
```

## What's NOT in V1

- SMS OTP login (using password for V1)
- File upload to S3 for factory consent PDFs
- Alembic migrations (using `create_all` on startup)
- Sites <-> Users role enforcement (any authenticated user can write most things)
- Idempotency keys for offline-replay safety (handled by client UUIDs for events)
- WebSocket / push for live updates
- Rate limiting

These are all on the roadmap once V1 is stable.

## Deploy to AWS

See `../infra/` (Terraform) — coming next.
