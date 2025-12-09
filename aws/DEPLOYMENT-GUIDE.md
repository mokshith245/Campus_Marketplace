# AWS Deployment Guide - Campus Marketplace

This guide will help you deploy the Campus Marketplace application to AWS with auto-scaling, load balancing, and high availability.

## Architecture Overview

- **Frontend**: React app hosted on S3 + CloudFront CDN
- **Backend**: Spring Boot API on ECS Fargate with Application Load Balancer
- **Database**: RDS PostgreSQL Multi-AZ
- **Auto Scaling**: ECS Service Auto Scaling based on CPU/Memory
- **Security**: Secrets Manager for sensitive data, VPC with private/public subnets

## Prerequisites

1. AWS Account with appropriate permissions
2. AWS CLI installed and configured
3. Terraform >= 1.0 installed
4. Docker installed
5. Node.js >= 18 installed

## Step 1: Initial AWS Setup

### 1.1 Configure AWS CLI

```bash
aws configure
# Enter your AWS Access Key ID
# Enter your AWS Secret Access Key
# Default region: us-east-1
# Default output format: json
```

### 1.2 Create S3 Bucket for Terraform State (Optional but Recommended)

```bash
aws s3 mb s3://campus-marketplace-terraform-state --region us-east-1
aws s3api put-bucket-versioning \
  --bucket campus-marketplace-terraform-state \
  --versioning-configuration Status=Enabled
```

## Step 2: Deploy Infrastructure with Terraform

### 2.1 Initialize Terraform

```bash
cd aws/terraform
terraform init
```

### 2.2 Review and Apply Infrastructure

```bash
# Review the plan
terraform plan

# Apply the infrastructure
terraform apply -auto-approve
```

This will create:
- VPC with public/private subnets across 3 AZs
- RDS PostgreSQL database (Multi-AZ)
- ECS Cluster with Fargate
- Application Load Balancer
- ECR Repository for Docker images
- S3 Bucket for frontend
- CloudFront distribution
- Auto Scaling policies

### 2.3 Note Important Outputs

```bash
terraform output
```

Save these outputs:
- `rds_endpoint`: Database endpoint
- `alb_dns_name`: Backend API URL
- `cloudfront_domain`: Frontend URL
- `s3_bucket_name`: S3 bucket for frontend
- `ecr_repository_url`: ECR Repository URL

## Step 3: Build and Deploy Backend

### 3.1 Login to ECR

```bash
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin \
  YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com
```

### 3.2 Build and Push Docker Image

```bash
cd ../../backend

# Build the Docker image
docker build --platform linux/amd64 -t campus-marketplace-backend .

# Tag the image
docker tag campus-marketplace-backend:latest \
  YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/campus-marketplace-backend:latest

# Push to ECR
docker push YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/campus-marketplace-backend:latest
```

### 3.3 Deploy to ECS

The ECS service is configured to pull the `latest` image. To force a new deployment:

```bash
aws ecs update-service \
  --cluster campus-marketplace-cluster \
  --service campus-marketplace-backend-service \
  --force-new-deployment
```

## Step 4: Build and Deploy Frontend

### 4.1 Update Environment Variables

Create `.env.production` in the `frontend` directory (or root if combined):

```env
VITE_API_URL=http://YOUR_ALB_DNS_NAME
```

### 4.2 Build Frontend

```bash
cd ../
# Install dependencies
npm ci

# Build for production
npm run build
```

### 4.3 Deploy to S3

```bash
# Sync build files to S3
aws s3 sync dist/ s3://campus-marketplace-frontend-prod --delete

# Invalidate CloudFront cache
aws cloudfront create-invalidation \
  --distribution-id YOUR_DISTRIBUTION_ID \
  --paths "/*"
```

## Step 5: Database Migration

The application is configured to run Flyway migrations automatically on startup.
The migrations are located in `src/main/resources/db/migration`.
The application will connect to the `campus_marketplace` database on RDS.

## Step 6: Verify Deployment

### 6.1 Check Backend Health

```bash
curl http://YOUR_ALB_DNS_NAME/api/actuator/health
```

### 6.2 Access Frontend

Open your browser and navigate to:
```
https://YOUR_CLOUDFRONT_DOMAIN
```

## Cleanup

To destroy all resources:

```bash
cd aws/terraform
terraform destroy -auto-approve
```

**Warning**: This will delete the database and all data!
