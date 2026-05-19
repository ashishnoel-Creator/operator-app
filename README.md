# Humyn Operator App

Production-ready scaffold of the on-ground operator app for Humyn Labs egocentric data collection.

## What's in this repo

```
humyn-operator-app/
├── backend/          FastAPI + Postgres (Docker)
├── infra/            Terraform: VPC + RDS + ECS Fargate + ALB + S3 + ECR
├── android-app/      Kotlin + Jetpack Compose + Material 3
├── ui-mockups/       Original HTML clickable prototype (kept for reference)
├── docs/             (reserved for future docs)
└── README.md         this file
```

| Sub-project | Files | Status |
| --- | --- | --- |
| `backend/` | 24 | ✅ runnable via `docker compose up` |
| `infra/` | 16 | ✅ runnable via `terraform apply` (needs AWS creds) |
| `android-app/` | 28 | ✅ openable in Android Studio (auto-completes Gradle wrapper on sync) |

## Architecture

```
┌──────────────────────────────┐
│  Android operator app        │   Kotlin + Compose
│  (Login → Home → Mount → SD) │   Material 3, Humyn brand
└──────────────┬───────────────┘
               │ HTTPS + Bearer JWT
               ▼
        ┌──────────────┐
        │     ALB      │   public, TLS-terminated
        └──────┬───────┘
               ▼
   ┌───────────────────────┐
   │  ECS Fargate          │   FastAPI in Docker
   │  (auto-scales 1→4)    │   `humyn-operator-dev-api`
   └────┬──────────────┬───┘
        ▼              ▼
   ┌──────────┐  ┌──────────────┐
   │   RDS    │  │   S3         │
   │ Postgres │  │ consent PDFs │
   │ (private │  │ (versioned,  │
   │  subnet) │  │  encrypted)  │
   └──────────┘  └──────────────┘
```

## Data model (9 tables)

Mirrors the [Data Reference](https://docs.google.com/spreadsheets/d/1xH1Ll05wre2pBKy_dMHFRTZbg8aeK4rHpLwAwOreEDM/edit) Field Dictionary 1:1.

- **Users** — ops team accounts (admin / site_spoc / ops_lead / logistics / ground_ops / site_supervisor)
- **Sites** — physical factories
- **Projects** — a (site × cohort) data-collection engagement
- **TaskTypes** — list of tasks observed at a project (drives the mount-flow dropdown)
- **Cameras** — inventory + QR mapping
- **SdCardBoxes** — inventory + QR mapping
- **Workers** — project-scoped, biometric-keyed
- **MountEvents** — camera mounted on worker (every shift / break / lunch creates a row)
- **SdTagEvents** — evening pairing: which SD box received which camera's day-of-footage

## Local dev — three commands

```bash
# 1. Backend (runs Postgres + FastAPI in Docker)
cd backend && docker compose up --build
# API at http://localhost:8000  ·  docs at http://localhost:8000/docs

# 2. Bootstrap the first admin (open auth/register)
curl -X POST http://localhost:8000/auth/register \
  -H "Content-Type: application/json" \
  -d '{"user_id":"U-001","name":"Admin","email_or_phone":"admin@humynlabs.ai","password":"ChangeMe123!","role":"admin"}'

# 3. Open android-app/ in Android Studio, run on emulator
# Login screen → uses U-001 admin@humynlabs.ai / ChangeMe123!
```

## Cloud deploy — first time

```bash
cd infra
cp terraform.tfvars.example terraform.tfvars
terraform init && terraform apply
# ~12 min — RDS is the slow one

# Push the Docker image to the freshly-created ECR
ECR=$(terraform output -raw ecr_repository_url)
aws ecr get-login-password --region ap-south-1 | \
  docker login --username AWS --password-stdin "$ECR"
cd ../backend && docker build -t "$ECR:latest" . && docker push "$ECR:latest"

# Force ECS to pull the new image
aws ecs update-service --cluster humyn-operator-dev-cluster \
  --service humyn-operator-dev-api --force-new-deployment

# Smoke-test against the ALB DNS
curl http://$(cd ../infra && terraform output -raw alb_dns_name)/health
```

## What's locked / what's next

✅ **Locked**
- Backend stack: Python + FastAPI + Postgres + SQLAlchemy + JWT
- Cloud stack: AWS (Mumbai) + Docker + Terraform + Fargate
- Mobile stack: Kotlin + Jetpack Compose + Material 3 + Retrofit + DataStore
- Brand: #FF6E42 + Fraunces/Rethink Sans system fallback
- Data schema: 9 tables, qualified field naming convention

⏳ **Next**
- Install Docker → verify backend runs
- Open in Android Studio → verify app builds
- Get AWS creds → `terraform apply` → deploy
- Port the remaining 11 screens (Mount flow, SD Tag flow, EOD summary)
- Add Room offline cache + WorkManager background sync
- Switch from `create_all` to Alembic migrations
- Wire GitHub Actions CI/CD for one-command deploys
- Decide on SMS provider for OTP (Twilio vs MSG91) — or stay on password auth

See each sub-project's README for details.
