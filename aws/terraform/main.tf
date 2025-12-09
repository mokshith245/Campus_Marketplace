terraform {
  required_version = ">= 1.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }

  # Using local backend due to limited S3 permissions
  # backend "s3" {
  #   bucket = "campus-marketplace-terraform-state"
  #   key    = "terraform.tfstate"
  #   region = "us-east-1"
  # }
}

provider "aws" {
  region = var.aws_region
}

# VPC Configuration
module "vpc" {
  source  = "terraform-aws-modules/vpc/aws"
  version = "~> 5.0"

  name = "${var.project_name}-vpc"
  cidr = "10.0.0.0/16"

  azs             = ["${var.aws_region}a", "${var.aws_region}b", "${var.aws_region}c"]
  private_subnets = ["10.0.1.0/24", "10.0.2.0/24", "10.0.3.0/24"]
  public_subnets  = ["10.0.101.0/24", "10.0.102.0/24", "10.0.103.0/24"]
  database_subnets = ["10.0.201.0/24", "10.0.202.0/24", "10.0.203.0/24"]

  enable_nat_gateway = true
  enable_vpn_gateway = false
  enable_dns_hostnames = true
  enable_dns_support   = true

  tags = {
    Environment = var.environment
    Project     = var.project_name
  }
}

# RDS PostgreSQL Database
module "rds" {
  source = "./modules/rds"

  project_name        = var.project_name
  environment         = var.environment
  vpc_id              = module.vpc.vpc_id
  database_subnets    = module.vpc.database_subnets
  allowed_cidr_blocks = module.vpc.private_subnets_cidr_blocks
}

# ECS Cluster with Auto Scaling
module "ecs" {
  source = "./modules/ecs"

  project_name              = var.project_name
  environment               = var.environment
  vpc_id                    = module.vpc.vpc_id
  private_subnets           = module.vpc.private_subnets
  public_subnets            = module.vpc.public_subnets
  db_endpoint               = module.rds.db_endpoint
  db_name                   = module.rds.db_name
  db_username               = module.rds.db_username
  db_password_secret_arn    = module.rds.db_password_secret_arn
  frontend_url              = "https://${module.cloudfront.cloudfront_domain_name}"
  certificate_arn           = "arn:aws:acm:us-east-1:563302110765:certificate/faff0431-0e03-4d04-ab99-b631c75ce6f0"
}

# S3 Bucket for Frontend
module "s3_frontend" {
  source = "./modules/s3"

  project_name = var.project_name
  environment  = var.environment
}

# CloudFront Distribution
module "cloudfront" {
  source = "./modules/cloudfront"

  project_name     = var.project_name
  environment      = var.environment
  s3_bucket_id     = module.s3_frontend.bucket_id
  s3_bucket_arn    = module.s3_frontend.bucket_arn
  s3_bucket_domain = module.s3_frontend.bucket_regional_domain_name
}

# Outputs
output "rds_endpoint" {
  value       = module.rds.db_endpoint
  description = "RDS database endpoint"
}

output "alb_dns_name" {
  value       = module.ecs.alb_dns_name
  description = "Application Load Balancer DNS name"
}

output "cloudfront_domain" {
  value       = module.cloudfront.cloudfront_domain_name
  description = "CloudFront distribution domain name"
}

output "s3_bucket_name" {
  value       = module.s3_frontend.bucket_id
  description = "S3 bucket name for frontend"
}
