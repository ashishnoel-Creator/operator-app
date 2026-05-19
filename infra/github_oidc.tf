# =============================================================================
# GitHub Actions → AWS via OIDC. No long-lived access keys; GitHub mints a
# short-lived token, AWS trusts it via the OIDC provider below, and our
# Actions workflows assume `aws_iam_role.github_actions`.
#
# To enable: set `github_repo` in terraform.tfvars to "owner/repo".
# =============================================================================

variable "github_repo" {
  description = "GitHub repo as 'owner/repo' (e.g. 'humyn-labs/operator-app'). Leave empty to skip OIDC setup."
  type        = string
  default     = ""
}

data "aws_iam_policy_document" "github_assume" {
  count = var.github_repo != "" ? 1 : 0

  statement {
    actions = ["sts:AssumeRoleWithWebIdentity"]

    principals {
      type        = "Federated"
      identifiers = [aws_iam_openid_connect_provider.github[0].arn]
    }

    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:aud"
      values   = ["sts.amazonaws.com"]
    }

    condition {
      test     = "StringLike"
      variable = "token.actions.githubusercontent.com:sub"
      # Scope to main + PRs of THIS repo only
      values = [
        "repo:${var.github_repo}:ref:refs/heads/main",
        "repo:${var.github_repo}:pull_request",
      ]
    }
  }
}

resource "aws_iam_openid_connect_provider" "github" {
  count = var.github_repo != "" ? 1 : 0

  url             = "https://token.actions.githubusercontent.com"
  client_id_list  = ["sts.amazonaws.com"]
  thumbprint_list = ["6938fd4d98bab03faadb97b34396831e3780aea1"]
}

resource "aws_iam_role" "github_actions" {
  count = var.github_repo != "" ? 1 : 0

  name               = "${local.name}-github-actions"
  assume_role_policy = data.aws_iam_policy_document.github_assume[0].json
}

# Permissions the workflows need:
# - push to ECR
# - update ECS service
# - describe ALB
# - read Secrets Manager (for the deploy smoke test)
# - terraform plan/apply (broad — narrow per project policy later)
data "aws_iam_policy_document" "github_actions_perms" {
  count = var.github_repo != "" ? 1 : 0

  statement {
    actions = [
      "ecr:GetAuthorizationToken",
      "ecr:BatchCheckLayerAvailability",
      "ecr:GetDownloadUrlForLayer",
      "ecr:BatchGetImage",
      "ecr:InitiateLayerUpload",
      "ecr:UploadLayerPart",
      "ecr:CompleteLayerUpload",
      "ecr:PutImage",
    ]
    resources = ["*"]
  }

  statement {
    actions = [
      "ecs:UpdateService",
      "ecs:DescribeServices",
      "ecs:DescribeTasks",
      "ecs:DescribeTaskDefinition",
      "ecs:RegisterTaskDefinition",
      "ecs:ListTasks",
    ]
    resources = ["*"]
  }

  statement {
    actions   = ["elasticloadbalancing:DescribeLoadBalancers"]
    resources = ["*"]
  }

  statement {
    actions   = ["iam:PassRole"]
    resources = [
      aws_iam_role.task_execution.arn,
      aws_iam_role.task.arn,
    ]
  }

  # Allow terraform apply — broad but scoped to dev. Narrow for prod.
  statement {
    actions = [
      "ec2:*", "rds:*", "s3:*", "iam:*", "ecs:*", "ecr:*",
      "elasticloadbalancing:*", "logs:*", "secretsmanager:*",
      "kms:*", "application-autoscaling:*",
    ]
    resources = ["*"]
  }
}

resource "aws_iam_role_policy" "github_actions" {
  count = var.github_repo != "" ? 1 : 0

  name   = "github-actions-perms"
  role   = aws_iam_role.github_actions[0].id
  policy = data.aws_iam_policy_document.github_actions_perms[0].json
}

output "github_actions_role_arn" {
  description = "Set this in GitHub secrets as AWS_ACCOUNT_ID (just the 12-digit account part is enough)"
  value       = length(aws_iam_role.github_actions) > 0 ? aws_iam_role.github_actions[0].arn : ""
}
