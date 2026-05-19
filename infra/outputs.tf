output "alb_dns_name" {
  description = "ALB DNS — point your Android app at this (over HTTPS once cert is attached)"
  value       = aws_lb.api.dns_name
}

output "alb_zone_id" {
  description = "ALB hosted zone — for Route 53 alias record"
  value       = aws_lb.api.zone_id
}

output "ecr_repository_url" {
  description = "Push the Docker image here"
  value       = aws_ecr_repository.api.repository_url
}

output "rds_endpoint" {
  description = "Postgres connection endpoint (private — accessible from VPC)"
  value       = aws_db_instance.postgres.address
  sensitive   = true
}

output "consent_bucket" {
  description = "S3 bucket for factory consent PDFs"
  value       = aws_s3_bucket.consent.id
}

output "cloudwatch_log_group" {
  value = aws_cloudwatch_log_group.api.name
}

output "db_password_secret_arn" {
  description = "Secrets Manager secret with the DB password"
  value       = aws_secretsmanager_secret.db_password.arn
}

output "jwt_secret_arn" {
  description = "Secrets Manager secret with the JWT signing key"
  value       = aws_secretsmanager_secret.jwt.arn
}
