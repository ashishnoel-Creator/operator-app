terraform {
  required_version = ">= 1.6"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.49"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }

  # For team use, switch to S3 backend with DynamoDB lock table.
  # backend "s3" {
  #   bucket         = "humyn-tf-state"
  #   key            = "operator/terraform.tfstate"
  #   region         = "ap-south-1"
  #   dynamodb_table = "humyn-tf-lock"
  #   encrypt        = true
  # }
}

provider "aws" {
  region = var.region

  default_tags {
    tags = {
      Project     = "humyn-operator"
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}

locals {
  name = "${var.project}-${var.environment}"
}
