terraform {
  required_version = ">= 1.7.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.75"
    }
  }
}

provider "aws" {
  region = var.aws_region
  default_tags {
    tags = {
      Project     = "merugu-junior-college-erp"
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}
