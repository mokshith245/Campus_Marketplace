# Campus Marketplace – Full Stack Application

A complete multi-tenant SaaS platform for university marketplace applications, enabling students to buy and sell items within their university community. Built with React + Vite frontend and Spring Boot backend.

##  Project Overview

The Campus Marketplace is a full-featured platform that provides:

- **Multi-Tenant Architecture**: Each university gets its own isolated database and subdomain
- **User Authentication**: Secure JWT-based authentication with email verification
- **Marketplace Features**: Browse, search, create, and manage listings
- **Communication**: Real-time messaging between buyers and sellers
- **AI-Powered Search**: Intelligent product search using OpenAI GPT-4
- **Admin Dashboard**: Analytics, user management, and listing approval workflows
- **Events Module**: Discover and attend campus events
- **Shopping Features**: Cart, favorites, and order management

##  Architecture

### System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend (React)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │   Pages      │  │  Components  │  │   Services   │       │
│  │              │  │              │  │              │       │
│  │ - Home       │  │ - Navbar     │  │ - Auth API   │       │
│  │ - Login      │  │ - Chatbot    │  │ - Listing API│       │
│  │ - Admin      │  │ - Forms      │  │ - Chat API   │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ HTTP/REST API
                            │
┌─────────────────────────────────────────────────────────────┐
│                    Backend (Spring Boot)                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │ Controllers  │  │   Services   │  │  Repositories│       │
│  │              │  │              │  │              │       │
│  │ - Auth       │  │ - Business   │  │ - JPA Data   │       │
│  │ - Listing    │  │   Logic      │  │   Access     │       │
│  │ - Chat       │  │ - Multi-     │  │              │       │
│  │ - Admin      │  │   Tenant     │  │              │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼──────┐  ┌────────▼────────┐  ┌──────▼──────┐
│  PostgreSQL  │  │      Redis      │  │   AWS S3    │
│              │  │                 │  │             │
│ - Master DB  │  │ - Caching       │  │ - Images    │
│ - Tenant DBs │  │ - Sessions      │  │             │
└──────────────┘  └─────────────────┘  └─────────────┘
```

# Project Journal
Refer to "Sprint Artifacts.xlsx" file in github for the Sprint report, backlog, burndown chart, Core XP values and all the user stories - https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies/blob/main/Sprint%20Artifacts.xlsx

DEPLOYMENT IMAGES - https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies/tree/main/aws-deployment-images 

BURNDOWN CHARTS - https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies/tree/main/burndown-charts 

UML DIAGRAMS - https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies/tree/main/uml-diagrams 

UI WIREFRAME DIAGRAMS - https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies/tree/main/UI-wireframes

for UI WIREFRAME DIAGRAM IMAGES (or) open in draw.io and import the following document - https://drive.google.com/file/d/1dJwbzMqkBeKWPcnXnYKTXDCtwRkx8kHL/view?usp=sharing
  
### Multi-Tenant Architecture

- **Master Database**: Stores tenant (university) information
- **Tenant Databases**: Each university has its own isolated database
- **Dynamic Routing**: Tenant resolution via subdomain or header
- **Data Isolation**: Complete separation between tenants

## Documentation

- [Backend README](backend/README.md) - Detailed backend documentation
- [Frontend README](src/README.md) - Detailed frontend documentation
- [AWS Deployment Guide](aws/DEPLOYMENT-GUIDE.md) - Detailed AWS Deployment documentation
  
## Technology Stack

### Frontend
- **Framework**: React 18
- **Build Tool**: Vite 7
- **Routing**: React Router DOM 6
- **State Management**: Redux Toolkit
- **UI Library**: Material-UI (MUI) 5
- **Form Handling**: React Hook Form
- **HTTP Client**: Axios
- **Notifications**: React Toastify
- **Charts**: Recharts
- **Debouncing**: use-debounce

### Backend
- **Framework**: Spring Boot 3.2.12
- **Java Version**: 17 LTS
- **Database**: PostgreSQL 15+
- **Cache**: Redis 6+
- **Build Tool**: Maven 3.9+
- **Authentication**: JWT (Spring Security)
- **File Storage**: AWS S3
- **AI Integration**: OpenAI GPT-4
- **API Documentation**: SpringDoc OpenAPI 3
- **Database Migrations**: Flyway
- **Testing**: JUnit 5, Testcontainers

| Layer | Technology |
|-------|-----------|
| **Frontend** | React 18, Vite, Redux Toolkit, Material-UI (MUI), React Router v7, Axios |
| **Backend** | Spring Boot 3.2.12, Java 17, Spring Security |
| **Database** | PostgreSQL 16, Flyway Migrations |
| **Storage** | AWS S3 |
| **Email** | SMTP (Gmail) |
| **AI** | Google Gemini API |
| **Auth** | JWT |

## Project Structure

```
.
├── backend/                    # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/campusmarketplace/
│   │   │   │   ├── application/    # Application layer (DTOs, Services, Mappers)
│   │   │   │   ├── domain/         # Domain layer (Entities, Repositories)
│   │   │   │   ├── infrastructure/ # Infrastructure (Security, Tenant, S3)
│   │   │   │   ├── presentation/   # Presentation layer (Controllers)
│   │   │   │   └── config/         # Configuration classes
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/   # Flyway migrations
│   │   └── test/                   # Test files
│   ├── pom.xml
│   └── README.md
│
├── src/                        # React frontend
│   ├── components/             # Reusable components
│   │   ├── auth/              # Authentication components
│   │   ├── chat/              # Chat components
│   │   └── common/            # Common components
│   ├── pages/                  # Page components
│   ├── services/               # API service layer
│   ├── store/                  # Redux store
│   ├── context/                # React context
│   ├── hooks/                  # Custom hooks
│   └── utils/                  # Utility functions
│
├── wireframes/                 # UI wireframes
│   ├── *.html                  # Wireframe HTML files
│   ├── measurements.js         # Measurement tool
│   └── generate-images.js      # PNG generation script
│
├── package.json                # Frontend dependencies
├── vite.config.js             # Vite configuration
└── README.md                   # This file
```

## � Prerequisites

### Required
- **Node.js** 18+ and npm
- **Java** 17 LTS
- **PostgreSQL** 15+
- **Redis** 6+
- **Maven** 3.9+

### Optional (for full features)
- **AWS Account** with S3 access (for image uploads)
- **OpenAI API Key** (for AI search)
- **SMTP Server** credentials (for email verification)

##  Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/gopinathsjsu/team-project-cmpe202-03-fall2025-spartantechies.git
cd team-project-cmpe202-03-fall2025-spartantechies
```

### 2. Backend Setup

#### Database Setup

Create the master database:

```sql
-- Connect to PostgreSQL as superuser
CREATE DATABASE campus_marketplace_master;
CREATE USER campus_user WITH PASSWORD 'campus_password';
GRANT ALL PRIVILEGES ON DATABASE campus_marketplace_master TO campus_user;
```

#### Configuration

Update `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    master:
      url: jdbc:postgresql://localhost:5432/campus_marketplace_master
      username: campus_user
      password: campus_password
  
  data:
    redis:
      host: localhost
      port: 6379

# Optional: Add AWS and OpenAI credentials
app:
  aws:
    s3:
      bucket: your-bucket-name
  openai:
    api-key: your-openai-api-key
```

#### Build and Run Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### 3. Frontend Setup

#### Install Dependencies

```bash
npm install
```

#### Run Frontend

```bash
npm run dev
```


##  API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token
- `POST /api/auth/verify-email` - Verify email address
- `POST /api/auth/forgot-password` - Request password reset
- `POST /api/auth/reset-password` - Reset password

### Listings/Products
- `GET /api/listings` - List all listings (with filters)
- `POST /api/listings` - Create new listing
- `GET /api/listings/{id}` - Get listing details
- `PUT /api/listings/{id}` - Update listing
- `DELETE /api/listings/{id}` - Delete listing
- `GET /api/listings/user/{userId}` - Get user's listings

### Categories
- `GET /api/categories` - List all categories
- `POST /api/categories` - Create category (admin)
- `GET /api/categories/{id}` - Get category details

### Messaging/Chat
- `GET /api/chat/conversations` - Get user conversations
- `GET /api/chat/conversations/{listingId}` - Get conversation for listing
- `POST /api/chat/messages` - Send message
- `GET /api/chat/messages/{conversationId}` - Get messages

### Favorites
- `GET /api/favorites` - Get user favorites
- `POST /api/favorites` - Add to favorites
- `DELETE /api/favorites/{listingId}` - Remove from favorites

### Search
- `POST /api/search` - AI-powered search
- `GET /api/search/suggestions` - Get search suggestions

### Admin
- `GET /api/admin/users` - List all users
- `PUT /api/admin/users/{id}/role` - Update user role
- `GET /api/admin/listings/pending` - Get pending listings
- `PUT /api/admin/listings/{id}/approve` - Approve listing
- `PUT /api/admin/listings/{id}/reject` - Reject listing
- `GET /api/admin/reports` - Get reports
- `GET /api/admin/statistics` - Get dashboard statistics

### Tenant Management
- `POST /api/tenants` - Create new tenant (university)
- `GET /api/tenants` - List all tenants
- `GET /api/tenants/{tenantId}` - Get tenant details
- `PUT /api/tenants/{tenantId}` - Update tenant

### Reports
- `POST /api/reports` - Report a listing
- `GET /api/reports` - Get reports (admin)

##  Frontend Routes

### Public Routes
- `/` - Home page with listings
- `/login` - User login
- `/signup` - User registration
- `/events` - Browse events
- `/events/:id` - Event details
- `/listings/:id` - Listing details
- `/forgot-password` - Password reset request
- `/reset-password` - Password reset form
- `/verify-email` - Email verification
- `/verify-email-pending` - Email verification pending

### Protected Routes (Require Authentication)
- `/dashboard` - User dashboard
- `/my-listings` - Manage your listings
- `/listings/create` - Create new listing
- `/cart` - Shopping cart
- `/favorites` - Saved favorites
- `/messages` - Conversations list
- `/messages/:listingId` - Chat with seller
- `/admin` - Admin panel (Admin only)

##  Database Structure

### Master Database
- **tenants**: University/tenant information and configuration

### Tenant Databases (per university)
- **users**: Student/faculty accounts with email validation
- **products/listings**: Marketplace items with categories and images
- **categories**: Product categorization system
- **messages**: Buyer-seller communication
- **conversations**: Chat conversation metadata
- **favorites**: User wishlist functionality
- **reports**: Content moderation reports
- **notifications**: User notifications
- **courses**: Course listings (optional)

##  Key Features

### Frontend Features
- ✅ Responsive Material-UI design
- ✅ JWT-based authentication
- ✅ Advanced search and filtering
- ✅ AI chatbot for intelligent search
- ✅ Real-time messaging interface
- ✅ Shopping cart and favorites
- ✅ Admin dashboard with analytics
- ✅ Image upload and management
- ✅ Toast notifications
- ✅ Form validation

### Backend Features
- ✅ Multi-tenant architecture
- ✅ JWT authentication with refresh tokens
- ✅ Email verification workflow
- ✅ AWS S3 image storage
- ✅ OpenAI GPT-4 integration for search
- ✅ Redis caching
- ✅ Database migrations with Flyway
- ✅ RESTful API with OpenAPI documentation
- ✅ Role-based access control (Admin, User)
- ✅ Comprehensive error handling

##  Testing

### Backend Tests

```bash
cd backend
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn test jacoco:report
```

### Frontend Tests

```bash
# Run tests (when configured)
npm test
```

##  Monitoring


### Logs
- Backend logs: `backend/logs/campus-marketplace.log`
- Frontend: Browser console


## Security

### Authentication Flow
1. User registers with university email
2. Email verification required
3. JWT token issued on login
4. Token stored in localStorage (frontend)
5. Token sent in Authorization header
6. Backend validates token and tenant context

### Security Features
- JWT token-based authentication
- Password encryption (BCrypt)
- Email domain validation
- Role-based access control
- CORS configuration
- SQL injection prevention (JPA)
- XSS protection

##  Deployment

The application is deployed on **AWS** using the following infrastructure:

### AWS Deployment Architecture

- **Backend**: Deployed on AWS EC2 with Auto Scaling
- **Frontend**: Deployed on AWS S3 Static Website Hosting, managed by CloudFront CDN
- **Database**: AWS RDS (PostgreSQL)
- **Cache**: AWS ElastiCache (Redis)
- **File Storage**: AWS S3 (for images)
- **Load Balancer**: AWS Application Load Balancer (for EC2 auto scaling)

### Backend Deployment (AWS EC2 with Auto Scaling)

#### Build and Deploy

```bash
# Build the application
cd backend
mvn clean package

# Copy JAR to EC2 instance
scp target/campus-marketplace-backend-1.0.0.jar user@ec2-instance:/app/

# SSH into EC2 and run
ssh user@ec2-instance
java -jar /app/campus-marketplace-backend-1.0.0.jar
```

#### Auto Scaling Configuration:
- Set up EC2 Auto Scaling Group
- Configure Application Load Balancer (ALB) for traffic distribution
- Define scaling policies based on CPU/memory metrics
- Set minimum, desired, and maximum instance counts
- Configure health checks for auto scaling

#### Backend Configuration:
- Set `SPRING_PROFILES_ACTIVE=prod` in environment variables
- Configure RDS connection string
- Configure ElastiCache Redis endpoint
- Set AWS credentials for S3 access
- Configure domain/subdomain for multi-tenant routing
- Set up IAM roles for EC2 instances

### Frontend Deployment (AWS S3 Static Website Hosting + CloudFront)

#### Setup S3 Static Website Hosting

```bash
# Build the frontend
npm run build

# Create S3 bucket and enable static website hosting
aws s3 mb s3://your-bucket-name
aws s3 website s3://your-bucket-name --index-document index.html --error-document index.html

# Upload built files to S3 bucket
aws s3 sync dist/ s3://your-bucket-name --delete

# Configure bucket policy for public read access
# (Required for static website hosting)
```

#### Configure CloudFront CDN

1. **Create CloudFront Distribution**:
   - Origin: S3 bucket (use website endpoint, not REST API endpoint)
   - Default root object: `index.html`
   - Error pages: Configure 404 errors to return `index.html` (for React Router)

2. **Custom Domain & SSL**:
   - Add custom domain (e.g., `yourdomain.com`)
   - Request SSL certificate via AWS Certificate Manager (ACM)
   - Configure CloudFront to use the certificate

3. **Cache Configuration**:
   - Set appropriate cache behaviors for static assets
   - Configure TTL for HTML files (shorter) vs assets (longer)

#### Deployment Steps

```bash
# Build the frontend
npm run build

# Upload to S3
aws s3 sync dist/ s3://your-bucket-name --delete

# Invalidate CloudFront cache (optional, for immediate updates)
aws cloudfront create-invalidation --distribution-id YOUR_DIST_ID --paths "/*"
```

### AWS Services Configuration

#### RDS (PostgreSQL)
- Create RDS PostgreSQL instance
- Configure security groups for backend access
- Set up automated backups
- Update `application.yml` with RDS endpoint

#### ElastiCache (Redis)
- Create ElastiCache Redis cluster
- Configure security groups
- Update `application.yml` with ElastiCache endpoint

#### S3 (File Storage)
- Create S3 bucket for images
- Configure bucket policies and CORS
- Set up IAM role with S3 access permissions
- Update backend with bucket name and credentials

#### Environment Variables

**Backend** (`application.yml` or environment variables):
```yaml
spring:
  datasource:
    master:
      url: jdbc:postgresql://your-rds-endpoint:5432/campus_marketplace_master
      username: ${DB_USERNAME}
      password: ${DB_PASSWORD}
  data:
    redis:
      host: ${REDIS_ENDPOINT}
      port: 6379
app:
  aws:
    s3:
      bucket: ${S3_BUCKET_NAME}
      access-key: ${AWS_ACCESS_KEY}
      secret-key: ${AWS_SECRET_KEY}
```

**Frontend** (`.env.production`):
```env
VITE_API_BASE_URL=https://api.yourdomain.com/api
```

### Deployment Checklist

- [ ] RDS PostgreSQL instance created and accessible
- [ ] ElastiCache Redis cluster configured
- [ ] S3 bucket for static website hosting created and configured
- [ ] S3 bucket for file storage (images) created with proper permissions
- [ ] CloudFront distribution created and configured for frontend
- [ ] EC2 Auto Scaling Group configured with Application Load Balancer
- [ ] Backend deployed to EC2 and health check passing
- [ ] Frontend built and deployed to S3 static website hosting
- [ ] Domain names configured (DNS records pointing to CloudFront and ALB)
- [ ] SSL certificates installed via ACM (for CloudFront and ALB)
- [ ] Environment variables set correctly on EC2 instances
- [ ] Security groups configured properly (EC2, RDS, ElastiCache)
- [ ] CORS settings updated for production domain
- [ ] Database migrations run on RDS
- [ ] Multi-tenant routing configured (subdomain/domain)
- [ ] CloudFront cache invalidation configured for deployments

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify PostgreSQL is running
   - Check credentials in `application.yml`
   - Ensure database exists

2. **Redis Connection Error**
   - Verify Redis is running on port 6379
   - Check Redis configuration

3. **CORS Errors**
   - Verify backend CORS configuration
   - Check frontend API base URL

4. **Multi-tenant Issues**
   - Verify tenant exists in master database
   - Check tenant database exists
   - Validate domain/subdomain configuration

5. **Email Not Sending**
   - Check SMTP credentials
   - Verify email service configuration
   - Check application logs

##  Development Workflow

### Git Branch Structure
- `main` - Production branch
- `dev/frontend-*` - Frontend feature branches
- `dev/backend-*` - Backend feature branches

##  Development Notes

- Backend uses mock services for some features (check service implementations)
- Frontend uses localStorage for cart and favorites persistence
- Multi-tenant routing works via subdomain or header
- Email verification required for full authentication flow
- Admin panel accessible only to users with ADMIN role

## Health Check Endpoint

This service exposes a health check endpoint using *Spring Boot Actuator*.

- *URL*: https://campus-marketplace-alb-506588985.us-east-1.elb.amazonaws.com/api/actuator/health
- *Method*: GET
- *Description*: Returns the current health status of the application.  
  It is used by the AWS Application Load Balancer and monitoring tools to verify
  that the service is running correctly.

### Example Response

```json
{
  "status": "UP"
}
```

Application link (deployed on AWS) - https://d2kis9dhlbcxzf.cloudfront.net/

## Contributors
- Ramya Gopalaswamy (@ramya-gopalaswamy)
- Revati Pathrudkar (@Revati-sp)
- Mani Mokshith Noonety (@mokshith245)
- Mithil Sri Sai Devisetty (@mithil-sri-sai)
