# =============================================================================
# S3 bucket for factory consent PDFs. Private, encrypted, versioned.
# =============================================================================

resource "random_string" "bucket_suffix" {
  length  = 6
  special = false
  upper   = false
}

resource "aws_s3_bucket" "consent" {
  bucket        = "${local.name}-consent-${random_string.bucket_suffix.result}"
  force_destroy = true # V1 only

  tags = { Name = "${local.name}-consent" }
}

resource "aws_s3_bucket_versioning" "consent" {
  bucket = aws_s3_bucket.consent.id

  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "consent" {
  bucket = aws_s3_bucket.consent.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_public_access_block" "consent" {
  bucket = aws_s3_bucket.consent.id

  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
