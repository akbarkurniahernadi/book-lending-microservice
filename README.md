# Book Lending Microservice

A self-contained Java microservice for managing book lending operations in a library. Built with Spring Boot, PostgreSQL, JWT authentication, and comprehensive observability features.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Authentication](#authentication)
- [API Endpoints](#api-endpoints)
- [Business Rules](#business-rules)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Building for Production](#building-for-production)
- [Monitoring and Observability](#monitoring-and-observability)
- [Security Considerations](#security-considerations)
- [Troubleshooting](#troubleshooting)

## Features

- **Book Management**: CRUD operations for managing book catalog with pagination
- **Member Management**: Register and manage library members
- **Loan Management**: Borrow and return books with configurable rules
- **JWT Authentication**: Secure API endpoints with role-based access control
- **Configurable Rules**: 
  - Maximum active loans per member
  - Loan duration
  - Overdue loan restrictions
- **Best Practices Implementation**:
  - MapStruct for DTO mapping
  - Pagination & Sorting for all list endpoints
  - N+1 Query optimization with JOIN FETCH
  - Bulk operations support
  - API versioning (/api/v1/)
  - Enhanced exception handling
- **Observability**: Health checks, metrics, and structured logging
- **API Documentation**: Interactive Swagger UI
- **Database Migrations**: Flyway for version-controlled schema management
- **Comprehensive Testing**: Unit and integration tests with TestContainers

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.1**
- **PostgreSQL 16**
- **MapStruct 1.5.5** (DTO Mapping)
- **Flyway** (Database migrations)
- **JWT** (Authentication)
- **Spring Security** (Authorization)
- **Spring Boot Actuator** (Observability)
- **SpringDoc OpenAPI** (API documentation)
- **JUnit 5 & Mockito** (Testing)
- **TestContainers** (Integration testing)
- **Lombok** (Boilerplate reduction)
- **Maven** (Build tool)

## Prerequisites

Before starting, ensure you have:

- **Java 17 or higher**
- **Docker and Docker Compose**
- **Maven 3.6+** (or use included Maven wrapper)

Check your installation:

```bash
# Check Java version (need 17+)
java -version

# Check Docker
docker --version
docker-compose --version
```

## Quick Start

Get the Book Lending Microservice up and running in 5 minutes!

### Getting Started Workflow

Here's the typical workflow to get started:

1. **Start the application** (database + app)
2. **Register an Admin user** (to manage books and members)
3. **Register Member users** (who will borrow books)
4. **Admin can add more books** if needed (10 books are pre-loaded)
5. **Members can borrow and return books**

Let's go through each step:

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd book-lending-microservice
```

### Step 2: Start PostgreSQL Database

```bash
docker-compose up -d
```

Wait a few seconds for PostgreSQL to be ready. Check status:

```bash
docker-compose ps
```

You should see the `book-lending-db` container running.

### Step 3: Run the Application

**Using Maven Wrapper (Recommended):**

Windows:
```bash
mvnw.cmd spring-boot:run
```

Linux/Mac:
```bash
./mvnw spring-boot:run
```

**Or using Maven:**
```bash
mvn spring-boot:run
```

The application will:
1. Download dependencies (first time only)
2. Run Flyway migrations
3. Start on port 8080

Look for this message:
```
Started BookLendingApplication in X.XXX seconds
```

### Step 4: Test the API

#### 4.1 Check Health

Open browser or use curl:

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

#### 4.2 Open Swagger UI

Open in browser:
```
http://localhost:8080/swagger-ui.html
```

You'll see interactive API documentation!

#### 4.3 Register Your First Admin User

Since there are no default users, you need to register an admin first:

**Using Swagger UI:**
1. Find "Admin" section
2. Click "POST /api/v1/admin/register"
3. Click "Try it out"
4. Add header `X-Admin-Secret` with value: `my-super-secret-admin-key-2026`
5. Enter request body:
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }
   ```
6. Click "Execute"
7. Copy the token from response

**Using curl:**
```bash
curl -X POST http://localhost:8080/api/v1/admin/register \
  -H "Content-Type: application/json" \
  -H "X-Admin-Secret: my-super-secret-admin-key-2026" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

**Admin Secret Key (For Testing):** `my-super-secret-admin-key-2026`

**Note:** For subsequent logins, use the login endpoint instead of register.

#### 4.4 Authorize in Swagger

1. Click the "Authorize" button (lock icon) at the top
2. Enter: `Bearer <your-token>`
3. Click "Authorize"
4. Now you can test all endpoints!

#### 4.5 Test Some Endpoints

**First, create a member:**

Members are created automatically when users register with the public registration endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"john\",\"password\":\"password123\",\"name\":\"John Doe\",\"email\":\"john.doe@example.com\"}"
```

This creates both a User account and a Member profile automatically.

Now you can test other endpoints:

**Get All Books (with pagination):**
```bash
curl -X GET "http://localhost:8080/api/v1/books?page=0&size=10&sort=title,asc" \
  -H "Authorization: Bearer <your-token>"
```

**Get All Members:**
```bash
curl -X GET http://localhost:8080/api/v1/members \
  -H "Authorization: Bearer <your-admin-token>"
```

**Borrow a Book (you need memberId from the member you created):**
```bash
curl -X POST http://localhost:8080/api/v1/loans/borrow \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d "{\"bookId\":1,\"memberId\":1}"
```

### Step 5: Import Postman Collection (Optional)

1. Open Postman
2. Click "Import"
3. Select `postman-collection.json`
4. **Important:** First run "Register as Admin" request to create your admin user
5. Then run "Login as Admin" request
6. Token will be automatically saved
7. Test other endpoints!

**Note:** The Postman collection may need to be updated to use the register endpoint first before login.

### Default Data

The application comes with sample book data only. Users and members must be created through registration.

**Books (Pre-loaded):**
- Clean Code by Robert C. Martin (ISBN: 978-0132350884) - 5 copies
- Design Patterns by Gang of Four (ISBN: 978-0201633610) - 3 copies
- Effective Java by Joshua Bloch (ISBN: 978-0134685991) - 4 copies
- Spring in Action by Craig Walls (ISBN: 978-1617294945) - 3 copies
- Java Concurrency in Practice by Brian Goetz (ISBN: 978-0321349606) - 2 copies
- Head First Design Patterns by Eric Freeman (ISBN: 978-0596007126) - 3 copies
- Refactoring by Martin Fowler (ISBN: 978-0201485677) - 2 copies
- The Pragmatic Programmer by Andrew Hunt (ISBN: 978-0135957059) - 4 copies
- Domain-Driven Design by Eric Evans (ISBN: 978-0321125217) - 2 copies
- Microservices Patterns by Chris Richardson (ISBN: 978-1617294549) - 3 copies

**Users & Members:**

No default users or members are created. You need to register users first:

**Register as Admin (requires secret key):**
```bash
curl -X POST http://localhost:8080/api/v1/admin/register \
  -H "Content-Type: application/json" \
  -H "X-Admin-Secret: my-super-secret-admin-key-2026" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Register as Member (public endpoint):**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "password123",
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

Note: Member registration automatically creates both a User account and a Member profile.

## Configuration

The application can be configured via `src/main/resources/application.yml`:

### Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/book_lending
    username: admin
    password: admin123
```

### Lending Rules

```yaml
lending:
  max-active-loans: 3          # Maximum books a member can borrow
  loan-duration-days: 14       # Default loan period
  allow-borrow-with-overdue: false  # Block borrowing if overdue loans exist
```

### JWT Configuration

```yaml
jwt:
  secret: your-secret-key-change-this-in-production-minimum-256-bits
  expiration: 86400000  # 24 hours
```

### Admin Secret Key

```yaml
app:
  admin:
    secret-key: ${ADMIN_SECRET_KEY:my-super-secret-admin-key-2026}
```

**For Testing:** `my-super-secret-admin-key-2026`

**For Production:** Set environment variable `ADMIN_SECRET_KEY` with a strong, random secret.

## Authentication

The API uses JWT (JSON Web Token) for authentication with role-based access control.

### Security Model

For security reasons, the application has separate registration endpoints:

1. **Member Registration** (`/api/v1/auth/register`) - Public endpoint for members
2. **Admin Registration** (`/api/v1/admin/register`) - Protected with secret key

### Register as Member (Public)

Anyone can register as a member through the public registration endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "password123",
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "role": "MEMBER"
}
```

**Note:** Member registration automatically creates both a User account and a Member profile.

### Register as Admin (Protected)

Admin registration requires a secret key in the `X-Admin-Secret` header:

```bash
curl -X POST http://localhost:8080/api/v1/admin/register \
  -H "Content-Type: application/json" \
  -H "X-Admin-Secret: my-super-secret-admin-key-2026" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

**Admin Secret Key (For Testing Only):**
```
X-Admin-Secret: my-super-secret-admin-key-2026
```

⚠️ **Important:** This secret key is for testing purposes only. In production:
- Change the secret key in `application.yml` or use environment variable `ADMIN_SECRET_KEY`
- Keep the secret key secure and never commit it to version control
- Only share with authorized personnel

### Login

After registration, you can login with your credentials:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### Using the Token

Include the token in the Authorization header for subsequent requests:

```bash
curl -X GET http://localhost:8080/api/v1/books \
  -H "Authorization: Bearer <your-token>"
```

## API Endpoints

All endpoints are versioned with `/api/v1/` prefix.

### Authentication

- `POST /api/v1/auth/register` - Register new member (public, creates User + Member)
- `POST /api/v1/auth/login` - Login and get JWT token
- `POST /api/v1/admin/register` - Register new admin (requires X-Admin-Secret header)

### Books (Requires Authentication)

- `GET /api/v1/books` - Get all books (with pagination)
- `GET /api/v1/books/{id}` - Get book by ID
- `GET /api/v1/books/available` - Get available books
- `POST /api/v1/books` - Create book (Admin only)
- `POST /api/v1/books/bulk` - Create multiple books (Admin only)
- `PUT /api/v1/books/{id}` - Update book (Admin only)
- `DELETE /api/v1/books/{id}` - Delete book (Admin only)

**Example: Create a Book (Admin only)**
```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Book",
    "author": "Author Name",
    "isbn": "978-1234567890",
    "totalCopies": 5,
    "availableCopies": 5
  }'
```

**Example: Bulk Create Books (Admin only)**
```bash
curl -X POST http://localhost:8080/api/v1/books/bulk \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '[
    {
      "title": "Book 1",
      "author": "Author 1",
      "isbn": "978-1111111111",
      "totalCopies": 3,
      "availableCopies": 3
    },
    {
      "title": "Book 2",
      "author": "Author 2",
      "isbn": "978-2222222222",
      "totalCopies": 2,
      "availableCopies": 2
    }
  ]'
```

### Members (Requires Authentication)

- `GET /api/v1/members` - Get all members (with pagination)
- `GET /api/v1/members/{id}` - Get member by ID
- `POST /api/v1/members` - Create member (Admin only) - **Note:** Usually members are created via registration
- `PUT /api/v1/members/{id}` - Update member (Admin only)
- `DELETE /api/v1/members/{id}` - Delete member (Admin only)

**Note:** Members are typically created automatically when users register with role `MEMBER`. The POST endpoint is available for admin to manually create members if needed.

### Loans (Requires Authentication)

- `GET /api/v1/loans` - Get all loans (with pagination)
- `GET /api/v1/loans/{id}` - Get loan by ID
- `GET /api/v1/loans/member/{memberId}` - Get active loans for a member
- `POST /api/v1/loans/borrow` - Borrow a book
- `PUT /api/v1/loans/{id}/return` - Return a book

### Observability

- `GET /actuator/health` - Health check
- `GET /actuator/metrics` - Application metrics
- `GET /actuator/info` - Application info

## Business Rules

### 1. User Registration and Member Creation

- **Member Registration** (`/api/v1/auth/register`): Public endpoint that creates both User and Member
  - Requires: `username`, `password`, `name`, `email`
  - Automatically assigns role `MEMBER`
  - Creates linked Member profile
- **Admin Registration** (`/api/v1/admin/register`): Protected endpoint for creating admin users
  - Requires: `username`, `password`, and `X-Admin-Secret` header
  - Only creates User with role `ADMIN` (no Member profile)
  - Secret key protects against unauthorized admin creation
- Usernames must be unique
- Member emails must be unique

### 2. Maximum Active Loans

A member cannot have more than the configured maximum active loans (default: 3).

### 3. Overdue Loan Restriction

If a member has at least one overdue loan, they cannot borrow new books (configurable).

### 4. Loan Duration

Due date is automatically calculated based on the configured loan duration (default: 14 days).

### 5. Book Availability

Books can only be borrowed if `availableCopies > 0`. When a book is borrowed, `availableCopies` is decremented. When returned, it is incremented.

## Database Schema

The application uses Flyway for database migrations. Schema files are located in `src/main/resources/db/migration/`.

### Tables

- **books**: Book catalog with ISBN, title, author, and copy counts
- **members**: Library members with name and email
- **users**: Authentication users with username, password, and role
- **loans**: Loan records with book, member, dates, and return status

## Testing

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=LoanServiceTest
```

### Run Tests with Coverage

```bash
./mvnw clean test jacoco:report
```

The tests use TestContainers to spin up a PostgreSQL container automatically.

## Building for Production

### Create Executable JAR

```bash
./mvnw clean package
```

The JAR file will be created in `target/book-lending-microservice-1.0.0.jar`

### Run the JAR

```bash
java -jar target/book-lending-microservice-1.0.0.jar
```

### Skip Tests During Build

```bash
./mvnw clean package -DskipTests
```

## Monitoring and Observability

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

### Logs

The application uses structured logging with SLF4J and Logback. Logs include:

- Request/response logging
- Business operation logging
- Error logging with stack traces

## Security Considerations

⚠️ **Important for Production:**

1. **Change the JWT secret** in `application.yml` - use a strong, random secret key
2. **Change the Admin secret key** - set environment variable `ADMIN_SECRET_KEY` with a strong, random value
3. **Use environment variables** for sensitive data (database credentials, JWT secret, admin secret)
4. **Secure the admin secret key** - never commit it to version control, only share with authorized personnel
5. **Enable HTTPS** in production
6. **Configure CORS** appropriately for your frontend
7. **Use a proper secret management solution** (e.g., HashiCorp Vault, AWS Secrets Manager)
8. **Implement rate limiting** to prevent brute force attacks
9. **Add password complexity requirements** in production
10. **Consider email verification** for member registration
11. **Implement account lockout** after failed login attempts
12. **Monitor admin registration attempts** and set up alerts for suspicious activity

## Troubleshooting

### Port 8080 Already in Use

Change port in `src/main/resources/application.yml`:
```yaml
server:
  port: 8081
```

### Database Connection Failed

Check if PostgreSQL is running:
```bash
docker-compose ps
docker-compose logs postgres
```

Restart if needed:
```bash
docker-compose restart
```

### Maven Build Failed

Clean and rebuild:
```bash
./mvnw clean install
```

```

## Stopping the Application

1. Press `Ctrl+C` in the terminal running the app
2. Stop PostgreSQL:
   ```bash
   docker-compose down
   ```

## Quick Reference

| Resource | URL |
|----------|-----|
| Application | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| API Docs | http://localhost:8080/api-docs |
| Health Check | http://localhost:8080/actuator/health |
| Metrics | http://localhost:8080/actuator/metrics |

## Additional Documentation
- [postman-collection.json](postman-collection.json) - Postman collection for API testing

## License

This project is created for the Demandlane Software Engineer Assignment.

## Contact

For questions or issues, please contact the developer.
