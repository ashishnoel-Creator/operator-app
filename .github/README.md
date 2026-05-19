# GitHub Actions workflows

Four workflows + Dependabot for keeping deps current.

## Workflows

| File | Trigger | What it does |
| --- | --- | --- |
| `backend-ci.yml` | PR / push to `backend/**` | Lints + builds the Docker image, spins it up against Postgres, hits `/health` |
| `backend-deploy.yml` | push to `main` touching `backend/**`, or manual `workflow_dispatch` | Builds, pushes to ECR with SHA + `latest`, force-new-deployment on ECS, smoke test ALB |
| `android-ci.yml` | PR / push to `android-app/**` | `./gradlew assembleDebug`, uploads APK artifact for download |
| `terraform.yml` | PR / push to `infra/**` | `fmt` + `validate` + `plan` (posted as PR comment); on push to main also `apply` (gated by `production` environment) |

## One-time setup

### 1. Apply Terraform with `github_repo` set

In `infra/terraform.tfvars`:
```hcl
github_repo = "humyn-labs/operator-app"   # owner/repo
```

Then `terraform apply` — this creates the OIDC provider + IAM role.

### 2. Note the AWS account ID

```bash
aws sts get-caller-identity --query Account --output text
# 123456789012
```

### 3. Add the GitHub secret

In your repo → **Settings → Secrets and variables → Actions → New repository secret**:
- `AWS_ACCOUNT_ID` = `123456789012` (the 12-digit ID from step 2)

That's the only secret needed. No long-lived access keys.

### 4. (Optional) Enable `production` environment

For the `terraform apply` step to require manual approval:
- **Settings → Environments → New environment → "production"**
- Add yourself as required reviewer
- Now every infra apply on main pauses for your approval

## How a typical PR flow looks

1. **Open PR touching backend/** — `backend-ci.yml` runs in ~3 min, blocks merge if Docker doesn't build.
2. **Open PR touching infra/** — `terraform.yml` runs `plan` and posts diff as a PR comment.
3. **Open PR touching android-app/** — `android-ci.yml` builds APK, attaches as artifact.
4. **Merge to main** — `backend-deploy.yml` rolls the new image out to ECS Fargate; `terraform.yml` applies any infra changes (with manual gate if `production` environment is set up).

## Caveats

- **First Docker push fails until ECR exists** — run `terraform apply` once to provision ECR before merging the first backend change.
- **First ECS deploy fails until the task definition references a real image** — push your first image manually, then `update-service` will work.
- **Android wrapper jar** — first CI run downloads Gradle to generate the wrapper jar. We don't check it in; saves binary bloat. Locally, Android Studio creates it on sync.
