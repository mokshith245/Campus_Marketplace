# Campus Marketplace Backend

A multi-tenant SaaS platform for university marketplace applications built with Spring Boot 3.2+ and Java 17.

## Features

- **Multi-Tenant Architecture**: Database-per-tenant isolation with dynamic data source routing
- **University Onboarding**: Automated tenant creation with database provisioning
- **Email Domain Validation**: Student verification using university email domains
- **JWT Authentication**: Secure authentication with tenant-scoped access
- **Marketplace Core**: Products, categories, messaging, and user management
- **File Storage**: AWS S3 integration for image uploads
- **Smart Search**: OpenAI GPT-4 integration for intelligent product search
- **Caching**: Redis-based caching for improved performance
- **API Documentation**: OpenAPI/Swagger integration
- **Database Migrations**: Flyway migrations for both master and tenant databases

## Architecture

```
├── Domain Layer (Core Business Logic)
│   ├── Entities (JPA entities)
│   ├── Repositories (Domain interfaces)
│   └── Services (Business logic)
├── Application Layer (Use Cases)
│   ├── DTOs (Data Transfer Objects)
│   ├── Services (Application services)
│   └── Mappers (Entity-DTO conversion)
├── Infrastructure Layer (External Dependencies)
│   ├── Repositories (JPA implementations)
│   ├── Security (JWT, filters)
│   └── Tenant (Multi-tenant support)
└── Presentation Layer (API Controllers)
    └── Controllers (REST endpoints)
```

## Technology Stack

- **Framework**: Spring Boot 3.2.12
- **Java Version**: 17 LTS
- **Database**: PostgreSQL 15+
- **Cache**: Redis 6+
- **Build Tool**: Maven 3.9+
- **Authentication**: JWT
- **File Storage**: AWS S3
- **AI Integration**: OpenAI GPT-4
- **API Documentation**: SpringDoc OpenAPI 3
- **Testing**: JUnit 5, Testcontainers

## Prerequisites

Before running the application, ensure you have:

1. **Java 17** or higher installed
2. **PostgreSQL 15+** installed and running
3. **Redis 6+** installed and running
4. **Maven 3.9+** installed

### Optional (for full features):
- AWS Account with S3 access
- OpenAI API key

## Quick Start

### 1. Clone and Setup

```bash
git clone <repository-url>
cd campus-marketplace-backend
```

### 2. Database Setup

Create the master database in PostgreSQL:

```sql
-- Connect to PostgreSQL as superuser
CREATE DATABASE campus_marketplace_master;
CREATE USER campus_user WITH PASSWORD 'campus_password';
GRANT ALL PRIVILEGES ON DATABASE campus_marketplace_master TO campus_user;
```

### 3. Configuration

Update `src/main/resources/application.yml` with your local settings:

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

# Optional: Add your AWS and OpenAI credentials
app:
  aws:
    s3:
      bucket: your-bucket-name
  openai:
    api-key: your-openai-api-key
```

### 4. Build and Run

```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Access API Documentation

Once the application is running, access the Swagger UI at:
- http://localhost:8080/api/swagger-ui.html

## Multi-Tenant Testing

### Testing with Subdomains (Production-like)

1. **Add entries to your hosts file** (`/etc/hosts` on macOS/Linux, `C:\Windows\System32\drivers\etc\hosts` on Windows):

```
127.0.0.1   demo.localhost
127.0.0.1   stonybrook.localhost
127.0.0.1   ucla.localhost
```

2. **Create a demo tenant** using the API:

```bash
curl -X POST http://localhost:8080/api/tenants \\
  -H "Content-Type: application/json" \\
  -d '{
    "tenantId": "demo",
    "universityName": "Demo University",
    "domain": "demo.localhost:8080",
    "emailDomain": "demo.edu",
    "adminEmail": "admin@demo.edu",
    "contactEmail": "contact@demo.edu"
  }'
```

3. **Access tenant-specific endpoints**:
- http://demo.localhost:8080/api/products
- http://demo.localhost:8080/api/users

### Testing with Headers (Development)

For development, you can use the `X-Tenant-ID` header:

```bash
curl -X GET http://localhost:8080/api/products \\
  -H "X-Tenant-ID: demo"
```

## Database Structure

### Master Database
- **tenants**: Stores university information and configuration
- Manages tenant lifecycle and metadata

### Tenant Databases (per university)
- **users**: Student/faculty accounts with email validation
- **products**: Marketplace items with categories and images
- **categories**: Product categorization system
- **messages**: Buyer-seller communication
- **favorites**: User wishlist functionality
- **reviews**: User rating system
- **reports**: Content moderation

## API Endpoints

### Tenant Management
- `POST /api/tenants` - Create new tenant (university onboarding)
- `GET /api/tenants` - List all tenants
- `GET /api/tenants/{tenantId}` - Get tenant details
- `PUT /api/tenants/{tenantId}` - Update tenant
- `DELETE /api/tenants/{tenantId}` - Delete tenant

### Authentication (Tenant-scoped)
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token
- `POST /api/auth/verify-email` - Verify email address

### Marketplace (Tenant-isolated)
- `GET /api/products` - List products
- `POST /api/products` - Create product
- `GET /api/products/{id}` - Get product details
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

## Development Workflow

### 1. Create New Tenant

```bash
# Create tenant via API
curl -X POST http://localhost:8080/api/tenants \\
  -H "Content-Type: application/json" \\
  -d '{
    "tenantId": "stonybrook",
    "universityName": "Stony Brook University",
    "domain": "stonybrook.campusmarket.com",
    "emailDomain": "stonybrook.edu",
    "adminEmail": "admin@stonybrook.edu"
  }'
```

### 2. Test Tenant Isolation

```bash
# Register user for Stony Brook tenant
curl -X POST http://stonybrook.localhost:8080/api/auth/register \\
  -H "Content-Type: application/json" \\
  -d '{
    "email": "student@stonybrook.edu",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### 3. Create Products

```bash
# Login and get JWT token, then create product
curl -X POST http://stonybrook.localhost:8080/api/products \\
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \\
  -H "Content-Type: application/json" \\
  -d '{
    "title": "MacBook Pro 2023",
    "description": "Excellent condition laptop",
    "price": 1500.00,
    "condition": "LIKE_NEW",
    "categoryId": 1
  }'
```

## Testing

Run the test suite:

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Run specific test class
mvn test -Dtest=TenantServiceTest
```

## Environment Profiles

### Development (default)
- H2 in-memory database for testing
- Debug logging enabled
- Swagger UI enabled

### Production
- PostgreSQL with connection pooling
- Error logging only
- Security headers enabled
- Database migrations validation

## Monitoring and Health Checks

Access management endpoints:
- `/actuator/health` - Application health status
- `/actuator/info` - Application information
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus metrics

## Troubleshooting

### Common Issues

1. **Database Connection Issues**
   - Verify PostgreSQL is running
   - Check connection credentials in `application.yml`
   - Ensure database exists

2. **Redis Connection Issues**
   - Verify Redis is running on port 6379
   - Check Redis configuration

3. **Multi-tenant Issues**
   - Verify tenant exists in master database
   - Check tenant database exists
   - Validate domain/subdomain configuration

4. **Email Validation Issues**
   - Ensure email domains match tenant configuration
   - Check university email domain in tenant settings

### Logs

Application logs are written to:
- Console (development)
- `logs/campus-marketplace.log` (production)

Enable debug logging for specific packages:

```yaml
logging:
  level:
    com.campusmarketplace: DEBUG
    org.springframework.security: DEBUG
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the API documentation at `/swagger-ui.html`