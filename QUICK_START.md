# TaxRakshak - Quick Start Guide

## Prerequisites
- JDK 21
- PostgreSQL database
- Maven
- (Optional) React frontend on port 3000

## Quick Setup (5 Minutes)

### 1. Create Database
```sql
CREATE DATABASE taxrakshak_dev;
```

### 2. Configure Environment (Optional)
The application works out of the box with defaults. To customize:

```bash
# .env file or environment variables
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
export SPRING_PROFILE=dev
```

### 3. Run Application
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Test the Application

### 1. Check Health
```bash
curl http://localhost:8080/api/v1/public/health
```

Expected Response:
```json
{
  "success": true,
  "message": "Application is healthy",
  "data": {
    "status": "UP",
    "application": "TaxRakshak"
  }
}
```

### 2. Register a User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@taxrakshak.com",
    "password": "Admin123456",
    "firstName": "Admin",
    "lastName": "User"
  }'
```

Save the `accessToken` from the response.

### 3. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin123456"
  }'
```

### 4. Access Protected Endpoint
```bash
curl http://localhost:8080/api/v1/auth/test \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## Key Files Summary

| File | Purpose |
|------|---------|
| `pom.xml` | All dependencies configured |
| `application.yaml` | Dev/prod profiles, JWT, rate limiting config |
| `SecurityConfig.java` | Spring Security 6 with stateless JWT |
| `JwtService.java` | JWT token generation and validation |
| `BaseResponse.java` | Standard API response wrapper |
| `GlobalExceptionHandler.java` | Centralized error handling |
| `CorsConfig.java` | CORS for React frontend (port 3000) |
| `RateLimiterConfig.java` | Rate limiting setup |
| `AuditConfig.java` | Automatic audit logging |

## Quick Code Examples

### Create a New Controller
```java
@RestController
@RequestMapping("/api/v1/tax")
@RequiredArgsConstructor
public class TaxController {

    private final TaxService taxService;

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<TaxDto>> getTax(@PathVariable Long id) {
        TaxDto tax = taxService.findById(id);
        return ResponseEntity.ok(BaseResponse.success(tax));
    }

    @PostMapping
    @RateLimited(name = "default")
    public ResponseEntity<BaseResponse<TaxDto>> createTax(@Valid @RequestBody TaxDto dto) {
        TaxDto created = taxService.create(dto);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(BaseResponse.success(created, "Tax record created"));
    }
}
```

### Create an Auditable Entity
```java
@Entity
@Table(name = "tax_records")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class TaxRecord extends Auditable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private BigDecimal amount;
    private String category;
    
    // createdBy, createdDate, lastModifiedBy, lastModifiedDate 
    // are automatically handled by Auditable
}
```

### Handle Business Logic Exceptions
```java
@Service
public class TaxService {
    
    public TaxDto findById(Long id) {
        return taxRepository.findById(id)
            .map(this::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("Tax record", "id", id));
        // Automatically returns 404 with proper error structure
    }
    
    public TaxDto create(TaxDto dto) {
        if (dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Amount cannot be negative", "INVALID_AMOUNT");
            // Automatically returns 400 with proper error structure
        }
        // ... rest of logic
    }
}
```

## React Integration (Quick Setup)

### Install Axios
```bash
npm install axios
```

### Create API Client (`src/services/api.js`)
```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
});

// Auto-add token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle responses and errors
api.interceptors.response.use(
  (response) => response.data, // Returns BaseResponse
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

### Use in Components
```javascript
import api from './services/api';

// Login
async function handleLogin(username, password) {
  try {
    const response = await api.post('/auth/login', { username, password });
    if (response.success) {
      localStorage.setItem('accessToken', response.data.accessToken);
      // Navigate to dashboard
    }
  } catch (error) {
    console.error(error.message);
  }
}

// Fetch protected data
async function fetchTaxRecords() {
  try {
    const response = await api.get('/tax');
    if (response.success) {
      setRecords(response.data);
    }
  } catch (error) {
    console.error(error.message);
  }
}
```

## Important Notes

### Default Credentials
No default users are created. You must register first.

### Rate Limiting
- Auth endpoints: 5 requests/minute per IP
- Other endpoints: 100 requests/minute per IP

### JWT Token
- Access token expires in 24 hours
- Refresh token expires in 7 days
- Default secret is for development only - change in production!

### CORS
Currently allows:
- `http://localhost:3000`
- `http://127.0.0.1:3000`
- `https://localhost:3000`
- `https://127.0.0.1:3000`

To add production URLs, update `CorsConfig.java`.

### Database
- Dev mode: Hibernate auto-updates schema
- Prod mode: Requires manual migrations (use Flyway/Liquibase)

## Troubleshooting

### Port Already in Use
```bash
# Change port in application.yaml or:
./mvnw spring-boot:run -Dserver.port=8081
```

### Database Connection Error
- Verify PostgreSQL is running
- Check database exists: `psql -l`
- Verify credentials in application.yaml

### JWT Secret Error
- Ensure JWT_SECRET is at least 256 bits (64 hex characters)
- Use a secure random generator for production

### CORS Issues
- Verify React app is running on port 3000
- Check browser console for specific CORS errors
- Update `CorsConfig.java` if using different port

## Next Steps

1. **Add Business Logic**: Create your tax calculation services
2. **Add Entities**: Extend `Auditable` for automatic audit fields
3. **Add Validation**: Use `@Valid` and Bean Validation annotations
4. **Add Tests**: Use `@SpringBootTest` and `@WebMvcTest`
5. **Add API Docs**: Integrate Swagger/OpenAPI
6. **Add Migrations**: Use Flyway or Liquibase for production

## Production Checklist

- [ ] Change JWT secret to a secure random value
- [ ] Set `ddl-auto: validate` in production
- [ ] Add database migrations (Flyway/Liquibase)
- [ ] Configure production CORS origins
- [ ] Enable HTTPS/SSL
- [ ] Set up proper logging (ELK stack, etc.)
- [ ] Configure connection pooling
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Set up CI/CD pipeline
- [ ] Add comprehensive tests
- [ ] Review and adjust rate limits
- [ ] Set up backup strategy

## Support

For detailed documentation, see `README_SETUP.md`

For issues, create a GitHub issue or contact the development team.

