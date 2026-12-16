# JWT Refresh Authentication API

### Spring Boot 3.4 · Spring Security 6 · JWT · MariaDB

A RESTful authentication and authorization API built with **Spring Boot 3**, **Spring Security 6** and **JSON Web Tokens (JWT)**.

The project implements stateless authentication using short-lived access tokens and long-lived refresh tokens, including token rotation, server-side revocation, session management and Role-Based Access Control (RBAC).

**Live Demo:** [API Playground](https://api-playground.marcpericot.es/)

[![API Playground](https://marcpericot.es/images/projects/jwt.webp)](https://api-playground.marcpericot.es/)

## Features

### Authentication & Authorization

- User registration and login.
- Authentication using username or email.
- JWT-based authentication.
- Short-lived access tokens.
- Long-lived refresh tokens.
- Automatic refresh token rotation.
- Refresh token revocation and persistence.
- Password hashing using BCrypt.
- Role-Based Access Control (RBAC).
- Stateless authentication with Spring Security.
- Custom authentication and authorization exception handling.

### Session Management

- Retrieve all active user sessions.
- Revoke a specific session.
- Revoke all active sessions.
- Configurable maximum number of concurrent sessions.
- Automatic revocation of older sessions when the session limit is reached.
- Session validation through refresh token state.

### Administration

- Automatically initializes an administrator account.
- Administrator-only endpoints.
- Dynamically configurable maximum sessions per user.
- Configurable administrator credentials through environment variables.

### Additional Features

- Request validation using Jakarta Bean Validation.
- Centralized exception handling.
- Standardized API response structure.
- Internationalized error messages (English and Spanish).
- Configurable CORS origins.
- Database persistence using Spring Data JPA.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 3.4.5 | Application framework |
| Spring Security 6 | Authentication and authorization |
| Spring Data JPA | Database persistence |
| MariaDB | Relational database |
| JJWT 0.11.5 | JWT generation and validation |
| BCrypt | Password hashing |
| Jakarta Validation | Request validation |
| Maven | Dependency management and build |
| Lombok | Boilerplate reduction |

## Architecture

The application follows a layered architecture, separating HTTP controllers, business logic, persistence and security responsibilities.

```text
src/main/java/com/marcptr/jwt/
│
├── config/
│   ├── DataInitializer.java
│   └── Messages.java
│
├── controller/
│   ├── AuthController.java
│   ├── SessionController.java
│   └── AdminSecurityController.java
│
├── dto/
│   ├── common/
│   │   ├── ApiError.java
│   │   └── ApiResponse.java
│   ├── request/
│   └── response/
│
├── exception/
│   ├── FieldValidationException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidCredentialsException.java
│   ├── JwtAuthenticationException.java
│   ├── ResourceAlreadyExistsException.java
│   └── ResourceNotFoundException.java
│
├── model/
│   ├── AppSetting.java
│   ├── Token.java
│   ├── User.java
│   └── enums/
│
├── repository/
│   ├── AppSettingRepository.java
│   ├── TokenRepository.java
│   └── UserRepository.java
│
├── security/
│   ├── CustomAccessDeniedHandler.java
│   ├── CustomAuthenticationEntryPoint.java
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
│
├── service/
│   ├── AuthService.java
│   ├── JwtService.java
│   ├── SessionPolicyService.java
│   ├── TokenService.java
│   └── UserService.java
│
└── utils/
    └── MessageResolver.java
```

## API Documentation

Base URL:

```text
http://localhost:8080
```

### 1. Authentication

Base path:

```text
/api/auth
```

| Endpoint | Method | Access | Description |
|---|---|---|---|
| `/register` | POST | Public | Register a new user |
| `/login` | POST | Public | Authenticate and obtain JWT tokens |
| `/refresh` | POST | Public | Rotate refresh token and generate new tokens |

#### Register

`POST /api/auth/register`

Request:

```json
{
  "username": "john",
  "email": "john@example.com",
  "password": "Password123!"
}
```

Validation rules:

- Username: 2–10 alphanumeric characters.
- Email: Must be a valid email address.
- Password: At least 8 characters, including uppercase, lowercase, a number and a special character.

Response: `201 Created`

```json
{
  "success": true,
  "data": {
    "id": "UUID",
    "email": "john@example.com",
    "username": "john"
  },
  "error": null
}
```

#### Login

`POST /api/auth/login`

Request:

```json
{
  "usernameOrEmail": "john",
  "password": "Password123!"
}
```

Response: `200 OK`

```json
{
  "success": true,
  "data": {
    "user": {
      "id": "UUID",
      "email": "john@example.com",
      "username": "john"
    },
    "accessToken": "ACCESS_TOKEN",
    "refreshToken": "REFRESH_TOKEN"
  },
  "error": null
}
```

Both username and email can be used to authenticate.

#### Refresh Tokens

`POST /api/auth/refresh`

Request:

```json
{
  "refreshToken": "REFRESH_TOKEN"
}
```

Response: `200 OK`

```json
{
  "success": true,
  "data": {
    "accessToken": "NEW_ACCESS_TOKEN",
    "refreshToken": "NEW_REFRESH_TOKEN"
  },
  "error": null
}
```

The previous refresh token is revoked when a new token pair is generated.

### 2. Session Management

Base path:

```text
/api/sessions
```

All endpoints require authentication.

| Endpoint | Method | Description |
|---|---|---|
| `/api/sessions` | GET | Retrieve active sessions |
| `/api/sessions` | DELETE | Revoke all active sessions |
| `/api/sessions/{id}` | DELETE | Revoke a specific session |

#### Retrieve Active Sessions

`GET /api/sessions`

Response:

```json
{
  "success": true,
  "data": [
    {
      "tokenId": "UUID",
      "createdAt": "2026-01-01T12:00:00"
    }
  ],
  "error": null
}
```

#### Revoke a Specific Session

`DELETE /api/sessions/{id}`

The session identifier is the `tokenId` returned by the sessions endpoint.

Response: `204 No Content`

Users can only revoke their own sessions.

#### Revoke All Sessions

`DELETE /api/sessions`

Revokes all active refresh tokens belonging to the authenticated user.

Response: `204 No Content`

### 3. Administration

Base path:

```text
/api/admin/security
```

Administrator privileges (`ROLE_ADMIN`) are required.

| Endpoint | Method | Access | Description |
|---|---|---|---|
| `/max-sessions` | PUT | ADMIN | Update maximum concurrent sessions |

#### Update Maximum Sessions

`PUT /api/admin/security/max-sessions`

Request:

```json
{
  "maxSessions": 5
}
```

Allowed values: 1–10.

Response: `204 No Content`

The configuration is persisted in the database and applied to subsequent logins.

## JWT Token Design

The application uses two types of JWT tokens.

### Access Token

Access tokens are short-lived and are used to authenticate requests to protected endpoints.

### Refresh Token

Refresh tokens have a longer lifetime and are used exclusively to obtain new token pairs.

Refresh tokens are persisted in the database, allowing the application to revoke sessions and validate their state.

### JWT Claims

| Claim | Description |
|---|---|
| `sub` | Authenticated username |
| `role` | User role (`ROLE_USER` or `ROLE_ADMIN`) |
| `type` | Token type (`ACCESS` or `REFRESH`) |
| `jti` | Unique token identifier |
| `iss` | Token issuer |
| `aud` | Intended token audience |
| `iat` | Token creation timestamp |
| `exp` | Token expiration timestamp |
| `refresh_jti` | Associated refresh token identifier (access tokens only) |

Example access token payload:

```json
{
  "role": "ROLE_USER",
  "type": "ACCESS",
  "jti": "access-token-uuid",
  "refresh_jti": "refresh-token-uuid",
  "iss": "jwt-auth-template",
  "sub": "john",
  "aud": "api-client",
  "iat": 1760000000,
  "exp": 1760000900
}
```

Example refresh token payload:

```json
{
  "role": "ROLE_USER",
  "type": "REFRESH",
  "jti": "refresh-token-uuid",
  "iss": "jwt-auth-template",
  "sub": "john",
  "aud": "api-client",
  "iat": 1760000000,
  "exp": 1760604800
}
```

### Token Security

The implementation includes the following security mechanisms:

- HS256 signature verification.
- Configurable token issuer and audience validation.
- Access and refresh token type validation.
- Unique token identifiers (`jti`).
- Refresh token persistence and revocation.
- Access token validation against the associated refresh token.
- Automatic refresh token rotation.
- Database-backed session invalidation.
- Minimum 256-bit JWT signing secret.

An access token becomes unusable when its associated refresh token is revoked or expired.

## Authentication Flow

The authentication lifecycle works as follows:

```text
       User
        |
        v
      Login
        |
        v
  Authentication
        |
        v
 Generate Refresh Token
        |
        v
 Generate Access Token
        |
        v
 Persist Refresh Token
        |
        v
 Return Both Tokens
        |
        v
 Protected API Requests
        |
        v
 Validate Access Token
        |
        v
 Validate Refresh Session
        |
        v
   Authorized Request
```

When the access token expires:

1. The client sends its refresh token to `/api/auth/refresh`.
2. The API validates the JWT and checks its database record.
3. The previous refresh token is revoked.
4. A new refresh token is generated.
5. A new access token is generated and linked to the new refresh token.
6. Both new tokens are returned to the client.

## Database Structure

The application uses MariaDB with three main entities.

### Users

Stores registered user accounts and authentication information.

| Field | Description |
|---|---|
| `id` | UUID primary key |
| `username` | Unique username |
| `email` | Unique email address |
| `password` | BCrypt-hashed password |
| `role` | User role |
| `created_at` | Account creation timestamp |
| `enabled` | Account enabled status |

### Tokens

Stores refresh token information and session state.

| Field | Description |
|---|---|
| `id` | UUID primary key |
| `token` | JWT token value |
| `jti` | Unique JWT identifier |
| `token_type` | Token type |
| `revoked` | Revocation status |
| `expired` | Expiration status |
| `created_at` | Session creation timestamp |
| `user_id` | Associated user |

### App Settings

Stores configurable application settings.

| Field | Description |
|---|---|
| `id` | Primary key |
| `config_key` | Configuration identifier |
| `config_value` | Configuration value |

Example:

```text
config_key: security.max_sessions
config_value: 3
```

## Installation and Configuration

### Requirements

- Java 17 or newer.
- Maven 3.6+ (or use the included Maven Wrapper).
- MariaDB.
- Git.

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
cd YOUR_REPOSITORY
```

### 2. Create the Database

Create a MariaDB database:

```sql
CREATE DATABASE jwt_auth;
```

### 3. Configure Environment Variables

The application uses environment variables instead of hardcoded credentials.

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | MariaDB JDBC connection URL | Required |
| `DB_USERNAME` | Database username | Required |
| `DB_PASSWORD` | Database password | Required |
| `JWT_SECRET` | JWT signing secret (minimum 32 bytes) | Required |
| `JWT_EXPIRATION` | Access token lifetime in milliseconds | `900000` |
| `JWT_REFRESH_EXPIRATION` | Refresh token lifetime in milliseconds | `604800000` |
| `JWT_ISSUER` | JWT issuer | `jwt-auth-template` |
| `JWT_AUDIENCE` | JWT audience | `api-client` |
| `ADMIN_USERNAME` | Initial administrator username | `admin` |
| `ADMIN_PASSWORD` | Initial administrator password | `change-me` |
| `ADMIN_EMAIL` | Initial administrator email | `admin@example.com` |
| `MAX_SESSIONS` | Maximum concurrent sessions | `3` |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins | `http://localhost:3000` |

Example configuration:

```bash
export DB_URL=jdbc:mariadb://localhost:3306/jwt_auth
export DB_USERNAME=root
export DB_PASSWORD=your_database_password

export JWT_SECRET=your_secure_secret_of_at_least_32_bytes

export JWT_EXPIRATION=900000
export JWT_REFRESH_EXPIRATION=604800000

export ADMIN_USERNAME=admin
export ADMIN_PASSWORD=YourSecureAdminPassword123!
export ADMIN_EMAIL=admin@example.com

export MAX_SESSIONS=3
export CORS_ALLOWED_ORIGINS=http://localhost:3000
```

**Important:** Never commit real passwords, database credentials or JWT secrets to GitHub. Use a securely generated random signing secret in production.

### 4. Run the Application

Using Maven Wrapper:

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```cmd
mvnw.cmd spring-boot:run
```

Alternatively, using Maven:

```bash
mvn spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

Hibernate automatically updates the database schema using the configured JPA settings.

### 5. Initial Administrator Account

On application startup, the application checks whether an administrator account exists.

If no administrator exists, an initial administrator is created using the configured environment variables.

The initial administrator can then access protected administration endpoints.

## Testing the API

You can test the API using:

- [Postman](https://www.postman.com/)
- [Insomnia](https://insomnia.rest/)
- [API Playground](https://api-playground.marcpericot.es/)

For authenticated requests, include the access token in the HTTP Authorization header:

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
```

Example:

```http
GET /api/sessions HTTP/1.1
Host: localhost:8080
Authorization: Bearer YOUR_ACCESS_TOKEN
```

## API Response Structure

Successful responses use a standardized structure:

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

Error responses follow the corresponding error structure:

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ERROR_CODE",
    "message": "Error description",
    "details": null
  }
}
```

## Security Configuration

The application uses Spring Security with the following configuration:

- CSRF disabled for the stateless REST API.
- HTTP session creation disabled (`STATELESS`).
- Public access to `/api/auth/**`.
- Administrator-only access to `/api/admin/**`.
- Authentication required for all other endpoints.
- JWT authentication filter executed before the standard username/password authentication filter.
- BCrypt password encoding.
- Configurable CORS policy.
- Custom authentication entry point and access denied handler.

## Future Improvements

Potential extensions include:

- Automated integration and security tests.
- OpenAPI / Swagger documentation.
- Email verification and password recovery.
- Account lockout policies.
- Docker and Docker Compose deployment.
- Rate limiting and brute-force protection.
- Audit logging and session metadata.

## License

This project is available for educational and development purposes. Add a `LICENSE` file to the repository if you intend to distribute it under a specific open-source license.

---

**Developed by [Marc Pericot](https://marcpericot.es/)**