variable "project" {
  description = "Project slug used in resource names"
  type        = string
  default     = "humyn-operator"
}

variable "environment" {
  description = "Environment name (dev / staging / prod)"
  type        = string
  default     = "dev"
}

variable "region" {
  description = "AWS region"
  type        = string
  default     = "ap-south-1"
}

variable "vpc_cidr" {
  type    = string
  default = "10.20.0.0/16"
}

variable "az_count" {
  description = "Number of AZs to span (2 minimum for ALB)"
  type        = number
  default     = 2
}

# ===== RDS =====
variable "db_name" {
  type    = string
  default = "humyn_operator"
}

variable "db_username" {
  type    = string
  default = "humyn"
}

variable "db_instance_class" {
  type    = string
  default = "db.t4g.micro"
}

variable "db_allocated_storage" {
  type    = number
  default = 20
}

variable "db_engine_version" {
  type    = string
  default = "16.4"
}

# ===== ECS =====
variable "api_container_image" {
  description = "Full ECR image URI for the API. Set after first push (or leave empty for plan-only)."
  type        = string
  default     = ""
}

variable "api_cpu" {
  type    = number
  default = 512 # 0.5 vCPU
}

variable "api_memory" {
  type    = number
  default = 1024 # 1 GB
}

variable "api_desired_count" {
  type    = number
  default = 1
}

# ===== Domain (optional V1) =====
variable "domain_name" {
  description = "Custom domain for the API (e.g. api.humynlabs.ai). Leave empty to use ALB DNS only."
  type        = string
  default     = ""
}

variable "acm_certificate_arn" {
  description = "ACM certificate ARN for HTTPS. Required if domain_name is set."
  type        = string
  default     = ""
}
