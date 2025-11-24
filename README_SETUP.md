# TaxRakshak - Spring Boot Security Setup

## Overview
Complete Spring Boot 4.0.0 (Spring Security 6) application with JWT authentication, rate limiting, CORS, audit logging, and global exception handling.

## Features

### 1. **Spring Security 6 with JWT Authentication**
- Stateless JWT-based authentication
- BCrypt password encoding
- Refresh token support
- Custom authentication filter

### 2. **Rate Limiting (Resilience4j)**
- Default rate limiter: 100 requests per minute
- Auth endpoints: 5 requests per minute
- IP-based rate limiting
- Custom `@RateLimited` annotation

### 3. **CORS Configuration**
- Configured for React frontend on `localhost:3000`
- Supports all standard HTTP methods
- Credential support enabled

### 4. **Audit Logging**
- Automatic tracking of created/modified by and dates
- Aspect-based audit logging for all controller methods
- Logs user, method, IP address, and timestamp

### 5. **Global Exception Handling**
- Centralized error handling
- Consistent error response format
- Validation error handling
- Custom business exceptions

### 6. **BaseResponse Wrapper**
- Generic response wrapper for all API responses
- Consistent response structure
- Success and error factory methods

### 7. **Environment Profiles**
- Development profile (`dev`)
- Production profile (`prod`)
- Profile-specific database and logging configurations

## Project Structure

```
src/main/java/com/tax/rakshak/
├── aspect/
│   ├── RateLimitAspect.java         # AOP for rate limiting
│   └── RateLimited.java             # Rate limit annotation
├── audit/
│   ├── Auditable.java               # Base auditable entity
│   └── AuditLogService.java         # Audit logging service
├── auth/
│   ├── dto/
│   │   ├── AuthResponse.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   ├── AuthController.java          # Auth endpoints
│   └── AuthService.java             # Auth business logic
├── common/
│   └── response/
│       └── BaseResponse.java        # Generic response wrapper
├── config/
│   ├── ApplicationConfig.java       # General app config
│   ├── AuditConfig.java             # JPA audit config
│   ├── CorsConfig.java              # CORS configuration
│   ├── RateLimiterConfig.java       # Rate limiter setup
│   └── SecurityConfig.java          # Spring Security config
├── controller/
│   └── HealthController.java        # Health check endpoint
├── exception/
│   ├── BusinessException.java       # Custom business exception
│   ├── GlobalExceptionHandler.java  # Global error handler
│   └── ResourceNotFoundException.java
├── security/
│   ├── JwtAuthenticationFilter.java # JWT filter
│   └── JwtService.java              # JWT operations
└── user/
    ├── User.java                    # User entity
    ├── UserRepository.java          # User repository
    └── UserDetailsServiceImpl.java  # UserDetails implementation
```

## Configuration

### application.yaml

The application uses profile-based configuration:

**Common Configuration:**
- JWT secret and expiration times
- Rate limiter settings
- Jackson JSON configuration
- JPA settings

**Dev Profile:**
- Database: `jdbc:postgresql://localhost:5432/taxrakshak_dev`
- Hibernate: `ddl-auto: update`
- Debug logging enabled
- Full error details in responses

**Prod Profile:**
- Database: Uses environment variables
- Hibernate: `ddl-auto: validate`
- Info/Warn logging
- Minimal error details in responses
- Compression enabled

## API Endpoints

### Public Endpoints

#### Health Check
```http
GET /api/v1/public/health
```

Response:
```json
{
  "success": true,
  "message": "Application is healthy",
  "data": {
    "status": "UP",
    "timestamp": "2024-01-01T12:00:00",
    "application": "TaxRakshak",
    "version": "1.0.0"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### Authentication Endpoints

#### Register
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "firstName": "John",
  "lastName": "Doe"
}
```

Response:
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "username": "john_doe",
    "email": "john@example.com"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "SecurePass123"
}
```

#### Test Authentication
```http
GET /api/v1/auth/test
Authorization: Bearer <token>
```

## Usage Examples

### Using BaseResponse in Controllers

```java
@RestController
@RequestMapping("/api/v1/example")
@RequiredArgsConstructor
public class ExampleController {

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ExampleDto>> getById(@PathVariable Long id) {
        ExampleDto data = service.findById(id);
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    @PostMapping
    public ResponseEntity<BaseResponse<ExampleDto>> create(@Valid @RequestBody ExampleDto dto) {
        ExampleDto created = service.create(dto);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(BaseResponse.success(created, "Created successfully"));
    }
}
```

### Using Rate Limiting

```java
@GetMapping("/limited")
@RateLimited(name = "default", byIp = true)
public ResponseEntity<BaseResponse<String>> limitedEndpoint() {
    return ResponseEntity.ok(BaseResponse.success("Success!"));
}
```

### Creating Auditable Entities

```java
@Entity
@Table(name = "example")
public class Example extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    // Other fields...
}
```

## Database Setup

### Create Development Database
```sql
CREATE DATABASE taxrakshak_dev;
```

### Create Production Database
```sql
CREATE DATABASE taxrakshak_prod;
```

### Environment Variables (Production)

```bash
# Database
export DATABASE_URL=jdbc:postgresql://localhost:5432/taxrakshak_prod
export DB_USERNAME=your_username
export DB_PASSWORD=your_password

# JWT
export JWT_SECRET=your_secure_secret_key_here

# Profile
export SPRING_PROFILE=prod
```

## Running the Application

### Development Mode
```bash
# Using Maven
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Or
export SPRING_PROFILE=dev
./mvnw spring-boot:run
```

### Production Mode
```bash
export SPRING_PROFILE=prod
export DATABASE_URL=jdbc:postgresql://localhost:5432/taxrakshak_prod
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=your_secure_secret_key

./mvnw spring-boot:run
```

### Build and Run JAR
```bash
./mvnw clean package
java -jar target/TaxRakshak-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Testing with cURL

### Register a User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test123456",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123456"
  }'
```

### Access Protected Endpoint
```bash
curl -X GET http://localhost:8080/api/v1/auth/test \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## React Frontend Integration

### Axios Configuration

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle responses
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('accessToken');
      window.location.href = '/login';
    }
    return Promise.reject(error.response?.data);
  }
);

export default api;
```

### Login Example

```javascript
import api from './api';

async function login(username, password) {
  try {
    const response = await api.post('/auth/login', {
      username,
      password,
    });
    
    if (response.success) {
      localStorage.setItem('accessToken', response.data.accessToken);
      localStorage.setItem('refreshToken', response.data.refreshToken);
      return response.data;
    }
  } catch (error) {
    console.error('Login failed:', error.message);
    throw error;
  }
}
```

## Security Best Practices

1. **JWT Secret**: Use a strong, randomly generated secret key (at least 256 bits)
2. **HTTPS**: Always use HTTPS in production
3. **Password Policy**: Implement strong password requirements
4. **Rate Limiting**: Adjust rate limits based on your needs
5. **CORS**: Update allowed origins for production domains
6. **Database**: Use connection pooling and prepared statements
7. **Logging**: Don't log sensitive information (passwords, tokens)

## Dependencies

Key dependencies used:
- Spring Boot 4.0.0
- Spring Security 6
- JWT (jjwt) 0.12.5
- Resilience4j 2.2.0
- Lombok
- PostgreSQL Driver
- Jackson (JSON processing)

## License

[Your License Here]

## Support

For issues and questions, please create an issue in the repository.

