# Sub-Tracker API

A production-ready **Java Spring Boot** backend for subscription management. Track your subscriptions, get reminders for upcoming bills, and analyze your spending.

## Features

- **User Authentication**: JWT-based authentication with registration, login, and token refresh
- **Subscription Management**: Full CRUD operations for subscriptions with status tracking
- **Categories**: Organize subscriptions into customizable categories
- **Reminders**: Set up billing reminders to never miss a payment
- **Analytics**: Get insights into your monthly/yearly spending
- **Multi-tenant Ready**: Designed for future multi-tenancy support

## Tech Stack

- Java 21
- Spring Boot 3.x
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- Flyway (database migrations)
- MapStruct (object mapping)
- Lombok
- OpenAPI/Swagger
- Testcontainers

## Project Structure

```
src/main/java/com/subtracker/api/
├── auth/                    # Authentication module
│   ├── controller/
│   ├── dto/
│   ├── security/
│   └── service/
├── user/                    # User management
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
├── subscription/            # Subscription management
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
├── category/                # Category management
├── reminder/                # Reminder management
├── billing/                 # Billing calculations
├── tenant/                  # Multi-tenancy support
│   ├── context/
│   ├── filter/
│   └── service/
└── shared/                  # Shared utilities
    ├── config/
    ├── dto/
    ├── entity/
    ├── exception/
    └── util/
```

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- Docker & Docker Compose (for PostgreSQL)

### 1. Start PostgreSQL

```bash
# Start only PostgreSQL
docker-compose up -d postgres

# Or with PgAdmin (optional)
docker-compose --profile tools up -d
```

PostgreSQL will be available at `localhost:5432`.

### 2. Configure Environment

```bash
# Copy the example environment file
cp .env.example .env

# Edit .env with your settings (especially JWT_SECRET for production)
```

### 3. Run the Application

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or build and run JAR
./mvnw package -DskipTests
java -jar target/sub-tracker-api-1.0.0-SNAPSHOT.jar
```

The API will be available at `http://localhost:8080`.

### 4. Access API Documentation

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Login and get tokens |
| POST | `/api/v1/auth/refresh` | Refresh access token |
| GET | `/api/v1/auth/me` | Get current user profile |

### Subscriptions

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/subscriptions` | List all subscriptions |
| POST | `/api/v1/subscriptions` | Create a subscription |
| GET | `/api/v1/subscriptions/{id}` | Get subscription by ID |
| PUT | `/api/v1/subscriptions/{id}` | Update a subscription |
| DELETE | `/api/v1/subscriptions/{id}` | Delete a subscription |
| GET | `/api/v1/subscriptions/upcoming` | Get upcoming billings |
| GET | `/api/v1/subscriptions/stats` | Get spending statistics |
| POST | `/api/v1/subscriptions/{id}/pause` | Pause a subscription |
| POST | `/api/v1/subscriptions/{id}/resume` | Resume a subscription |
| POST | `/api/v1/subscriptions/{id}/cancel` | Cancel a subscription |

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/categories` | List all categories |
| POST | `/api/v1/categories` | Create a category |
| GET | `/api/v1/categories/{id}` | Get category by ID |
| PUT | `/api/v1/categories/{id}` | Update a category |
| DELETE | `/api/v1/categories/{id}` | Delete a category |

### Reminders

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/reminders` | List all reminders |
| POST | `/api/v1/reminders` | Create a reminder |
| GET | `/api/v1/reminders/upcoming` | Get upcoming reminders |
| POST | `/api/v1/reminders/{id}/toggle` | Toggle reminder enabled |
| DELETE | `/api/v1/reminders/{id}` | Delete a reminder |

## Authentication

The API uses JWT (JSON Web Tokens) for authentication.

### Getting a Token

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

### Using the Token

Include the token in the `Authorization` header:

```bash
curl http://localhost:8080/api/v1/subscriptions \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Token Refresh

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken": "YOUR_REFRESH_TOKEN"}'
```

## Database Migrations

Flyway manages database schema migrations. Migration files are located in:

```
src/main/resources/db/migration/
├── V1__Initial_Schema.sql
└── V2__Seed_Default_Categories.sql
```

Migrations run automatically on application startup.

### Creating New Migrations

Create a new file following the naming convention:
```
V{version}__{description}.sql
```

Example: `V3__Add_notification_preferences.sql`

## Testing

### Run Unit Tests

```bash
./mvnw test
```

### Run Integration Tests

Integration tests use Testcontainers to spin up a real PostgreSQL database:

```bash
./mvnw verify
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=AuthServiceTest
```

## Multi-Tenancy Design

The application is designed to support multi-tenancy in the future. Here's how it works:

### Current State (Tenant Discriminator)

- All entities extend `TenantAwareEntity` which includes a `tenant_id` field
- `TenantContext` stores the current tenant ID in ThreadLocal
- `TenantFilter` extracts tenant ID from `X-Tenant-ID` request header

### Using Multi-Tenancy

Send the tenant ID in the request header:

```bash
curl http://localhost:8080/api/v1/subscriptions \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "X-Tenant-ID: your-tenant-uuid"
```

### Evolution Path

1. **Shared DB with Discriminator** (current) → Simple, all tenants in same tables
2. **Shared DB, Separate Schema** → Better isolation, implement via Hibernate multi-tenancy
3. **Separate Databases** → Maximum isolation, use `AbstractRoutingDataSource`

See `TenantContext.java` for detailed documentation on evolution options.

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8080 |
| `DB_HOST` | Database host | localhost |
| `DB_PORT` | Database port | 5432 |
| `DB_NAME` | Database name | subtracker |
| `DB_USERNAME` | Database username | postgres |
| `DB_PASSWORD` | Database password | postgres |
| `JWT_SECRET` | JWT signing secret | (dev default) |
| `JWT_EXPIRATION` | Access token expiry (ms) | 86400000 (24h) |
| `JWT_REFRESH_EXPIRATION` | Refresh token expiry (ms) | 604800000 (7d) |
| `CORS_ORIGINS` | Allowed CORS origins | localhost:3000,5173 |

## Docker

### Build Image

```bash
docker build -t sub-tracker-api .
```

### Run Full Stack

```bash
docker-compose --profile full up -d
```

This starts:
- PostgreSQL database
- Sub-Tracker API

## Production Considerations

1. **JWT Secret**: Generate a strong secret: `openssl rand -base64 32`
2. **Database**: Use a managed PostgreSQL service
3. **HTTPS**: Always use HTTPS in production
4. **Rate Limiting**: Consider adding rate limiting
5. **Monitoring**: Enable Actuator endpoints for health checks
6. **Logging**: Configure appropriate log levels

## License

MIT License

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request
