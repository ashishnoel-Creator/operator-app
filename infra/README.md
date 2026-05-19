# Humyn Operator — AWS Infra (Terraform)

Provisions VPC + RDS Postgres + ECS Fargate + ALB + S3 + ECR + Secrets Manager + CloudWatch Logs in `ap-south-1`.

## What gets created

| Resource | Purpose | Cost (approx, ap-south-1, monthly) |
| --- | --- | --- |
| VPC + 2 public + 2 private subnets | network | free |
| Internet Gateway | public outbound | free |
| ALB | TLS + routing | ~$22 |
| ECS Fargate (1 task, 0.5 vCPU, 1 GB) | runs API | ~$15 |
| RDS Postgres db.t4g.micro, 20 GB gp3, single-AZ | persistent DB | ~$13 |
| ECR repo | Docker image storage | ~$0.10/GB |
| S3 bucket | factory consent PDFs | <$1 V1 |
| Secrets Manager (2 secrets) | DB password + JWT secret | ~$0.80 |
| CloudWatch Logs | API logs (30-day retention) | ~$0.50 |
| **Total V1 baseline** | | **~$52/mo** |

Multi-AZ RDS (when we go to prod) ~doubles the RDS cost; NAT Gateway (if we move ECS to private subnets) is +$32/mo.

## Prerequisites

```bash
# 1. Terraform 1.6+
brew install terraform

# 2. AWS CLI configured with admin credentials
aws configure
# AWS Access Key ID: ...
# AWS Secret Access Key: ...
# Default region: ap-south-1
# Default output: json

# 3. Docker (for building/pushing the API image)
```

## Bring it up

```bash
cd infra
cp terraform.tfvars.example terraform.tfvars
# edit terraform.tfvars if you want non-defaults

terraform init
terraform plan
terraform apply
```

First apply takes ~10–12 minutes (RDS is the slow one).

## Push the API image, then deploy

The ECS task definition references `<ecr_url>:latest`. After `apply`:

```bash
# Grab the ECR URL from terraform output
ECR_URL=$(terraform output -raw ecr_repository_url)
AWS_REGION=ap-south-1

# Login to ECR
aws ecr get-login-password --region $AWS_REGION \
  | docker login --username AWS --password-stdin $ECR_URL

# Build + push (run from project root, not infra/)
cd ../backend
docker build -t humyn-operator-api:latest .
docker tag humyn-operator-api:latest $ECR_URL:latest
docker push $ECR_URL:latest

# Force ECS to pull the new image
aws ecs update-service \
  --cluster humyn-operator-dev-cluster \
  --service humyn-operator-dev-api \
  --force-new-deployment
```

## Smoke test the deployed API

```bash
ALB_DNS=$(cd ../infra && terraform output -raw alb_dns_name)
curl http://$ALB_DNS/health
# {"status":"ok"}
```

## Hooking up a custom domain (optional)

1. Request an ACM certificate for `api.humynlabs.ai` in `ap-south-1`
2. Validate via DNS (Route 53 makes this 1-click)
3. Add to `terraform.tfvars`:
   ```hcl
   domain_name         = "api.humynlabs.ai"
   acm_certificate_arn = "arn:aws:acm:ap-south-1:123:certificate/abc..."
   ```
4. `terraform apply` — the HTTPS listener appears + HTTP redirects to it
5. Manually create a Route 53 A-record alias from `api.humynlabs.ai` → ALB DNS

## File layout

```
infra/
├── main.tf              providers + locals
├── variables.tf         all inputs
├── outputs.tf           ALB DNS, ECR URL, etc.
├── vpc.tf               VPC, subnets, IGW, route tables
├── security_groups.tf   ALB → ECS → RDS
├── rds.tf               Postgres + parameter group + subnet group
├── ecr.tf               Docker image repo + lifecycle
├── ecs.tf               cluster + task def + service
├── alb.tf               ALB + target group + listeners
├── s3.tf                consent bucket (private, versioned)
├── secrets.tf           DB password + JWT secret
├── iam.tf               task execution + task role
├── logs.tf              CloudWatch log group
├── terraform.tfvars.example
├── .gitignore
└── README.md
```

## Tearing down

```bash
terraform destroy
```

Will free everything. Note: `skip_final_snapshot = true` on the RDS so it deletes cleanly in dev. For production, flip that.
