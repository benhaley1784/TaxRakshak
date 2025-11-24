# 📚 Swagger/OpenAPI Documentation Guide

## 🎉 **Beautiful API Docs - COMPLETE!**

Access your API documentation at: **http://localhost:8080/swagger-ui.html**

---

## 🚀 **Quick Start**

### 1. Start the Application
```bash
mvn spring-boot:run
```

### 2. Open Swagger UI
Navigate to: **http://localhost:8080/swagger-ui.html**

### 3. Authenticate
1. Click the **"Authorize"** 🔓 button (top right)
2. Enter: `Bearer <your-jwt-token>`
3. Click **"Authorize"**
4. All secured endpoints will now work! ✅

---

## 🔗 **Available URLs**

| URL | Description |
|-----|-------------|
| `http://localhost:8080/` | Redirects to Swagger UI |
| `http://localhost:8080/swagger-ui.html` | Swagger UI (Interactive docs) |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON specification |
| `http://localhost:8080/v3/api-docs.yaml` | OpenAPI YAML specification |
| `http://localhost:8080/docs` | Redirects to Swagger UI |
| `http://localhost:8080/api-docs` | Redirects to Swagger UI |

---

## 📖 **API Modules (20 Groups)**

### 1. 🔐 **Authentication**
- `/api/v1/auth/register` - Phone + OTP registration
- `/api/v1/auth/verify-otp` - OTP verification
- `/api/v1/auth/login` - Username/password login
- `/api/v1/auth/refresh-token` - Refresh JWT token

### 2. 📄 **Documents**
- `POST /api/v1/documents/upload` - Upload documents
- `GET /api/v1/documents` - List all documents (paginated)
- `GET /api/v1/documents/{id}` - Get document details
- `GET /api/v1/documents/download/{signedUrl}` - Download file

### 3. 📋 **Form16 Parsing**
- `POST /api/v1/form16/parse` - Parse Form-16 PDF
- `GET /api/v1/form16/{id}` - Get parsed Form-16 data

### 4. 💰 **Payslip Parsing**
- `POST /api/v1/payslips/parse` - Parse payslip PDF
- `GET /api/v1/payslips/user/{userId}` - Get all payslips
- `GET /api/v1/payslips/yearly-summary/{userId}/{year}` - Yearly summary

### 5. 📊 **AIS/TIS**
- `POST /api/v1/ais/parse` - Parse AIS JSON/PDF
- `GET /api/v1/ais/{id}` - Get parsed AIS data

### 6. ⚖️ **Tax Regime Chooser**
- `POST /api/v1/regime/compare` - Compare old vs new regime
- `POST /api/v1/regime/recommend` - Get recommendation

### 7. 📈 **Capital Gains**
- `POST /api/v1/capital-gains/calculate` - Calculate STCG/LTCG
- `POST /api/v1/capital-gains/schedule-112a` - Generate Schedule 112A
- `POST /api/v1/capital-gains/schedule-cg` - Generate Schedule CG

### 8. ₿ **Crypto/VDA**
- `POST /api/v1/crypto/calculate` - Calculate VDA gains
- `POST /api/v1/crypto/schedule` - Generate VDA schedule

### 9. 💼 **ESOP/RSU**
- `POST /api/v1/esop/calculate` - Calculate ESOP/RSU tax
- `POST /api/v1/esop/form67` - Generate Form 67

### 10. 🎯 **Deductions**
- `POST /api/v1/deductions/calculate` - Calculate Chapter VI-A deductions
- `POST /api/v1/deductions/80c` - Calculate 80C
- `POST /api/v1/deductions/80d` - Calculate 80D

### 11. 💵 **Other Income**
- `POST /api/v1/other-income/calculate` - Calculate other sources income
- `POST /api/v1/other-income/interest` - Calculate interest income
- `POST /api/v1/other-income/rental` - Calculate rental income

### 12. 🌐 **IT Portal Integration**
- `GET /api/v1/it-portal/auth` - Authenticate with IT portal
- `GET /api/v1/it-portal/prefill` - Get pre-fill data
- `POST /api/v1/it-portal/upload` - Upload ITR JSON
- `POST /api/v1/it-portal/e-verify` - E-verify return

### 13. 📝 **ITR Generation**
- `POST /api/v1/itr/generate` - Generate ITR JSON
- `GET /api/v1/itr/filing-types` - Get filing type info

### 14. 📊 **Tax Summary**
- `POST /api/v1/tax-summary/calculate` - Calculate tax summary
- `POST /api/v1/tax-summary/pdf` - Generate PDF summary

### 15. ⚠️ **Notices**
- `POST /api/v1/notices/upload` - Upload IT notice
- `GET /api/v1/notices/user/{userId}` - Get all notices
- `POST /api/v1/notices/{noticeId}/response` - Submit response

### 16. 💳 **Bank SMS Parser**
- `POST /api/v1/bank-sms/parse` - Parse single SMS
- `POST /api/v1/bank-sms/batch-parse` - Parse multiple SMS
- `GET /api/v1/bank-sms/tracker/{userId}` - Get investment tracker

### 17. 💰 **Payments**
- `POST /api/v1/payments/create-order` - Create Razorpay order
- `POST /api/v1/payments/verify` - Verify payment
- `GET /api/v1/payments/subscription` - Get subscription status

### 18. 👨‍💼 **Admin Dashboard**
- `GET /api/v1/admin/users` - List all users
- `GET /api/v1/admin/statistics` - System statistics
- `POST /api/v1/admin/block-user` - Block user
- `POST /api/v1/admin/impersonate` - Impersonate user

### 19. ⚡ **Cache Management**
- `GET /api/v1/admin/cache/stats` - View cache statistics
- `DELETE /api/v1/admin/cache/{cacheName}` - Evict cache
- `DELETE /api/v1/admin/cache/all` - Evict all caches

### 20. 🏥 **Health & Monitoring**
- `GET /api/v1/health` - Health check
- `GET /actuator/health` - Actuator health

---

## 🔐 **Authentication Flow**

### Step 1: Register/Login
```bash
# Phone-based registration
POST /api/v1/auth/register
{
  "phone": "+919876543210",
  "name": "John Doe",
  "email": "john@example.com"
}

Response:
{
  "status": "success",
  "message": "OTP sent successfully",
  "data": {
    "userId": "uuid",
    "otpSentAt": "2024-11-21T10:30:00Z"
  }
}
```

### Step 2: Verify OTP
```bash
POST /api/v1/auth/verify-otp
{
  "phone": "+919876543210",
  "otp": "123456"
}

Response:
{
  "status": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 86400
  }
}
```

### Step 3: Use Token
Click **"Authorize"** in Swagger UI and enter:
```
Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 📊 **Configuration**

### application.yaml
```yaml
# SpringDoc OpenAPI Configuration
springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operationsSorter: alpha
    tagsSorter: alpha
    display-request-duration: true
    show-extensions: true
    show-common-extensions: true
    default-models-expand-depth: 3
    default-model-expand-depth: 3
    doc-expansion: none
    filter: true
  show-actuator: false
  paths-to-match: /api/v1/**
  packages-to-scan: com.tax.rakshak
```

### Disable in Production
```yaml
spring:
  profiles: prod

springdoc:
  swagger-ui:
    enabled: false  # Disable Swagger in production
  api-docs:
    enabled: false
```

---

## 🎨 **Customization**

### Add Tags to Controllers
```java
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "1. Authentication", description = "🔐 User registration, login, OTP verification")
public class AuthController {
    
    @Operation(
        summary = "Register new user",
        description = "Register with phone number and receive OTP for verification"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OTP sent successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid phone number"),
        @ApiResponse(responseCode = "429", description = "Too many OTP requests")
    })
    @PostMapping("/register")
    public BaseResponse<AuthResponse> register(@RequestBody RegisterRequest request) {
        // ...
    }
}
```

### Add Schema Descriptions
```java
@Schema(description = "Login request with username and password")
public class LoginRequest {
    
    @Schema(description = "Username (email or phone)", example = "john@example.com")
    private String username;
    
    @Schema(description = "Password (min 8 chars)", example = "SecurePass123!")
    private String password;
}
```

---

## 🚀 **Advanced Features**

### 1. **Multiple Servers**
Swagger UI shows 3 server options:
- Local Development: `http://localhost:8080`
- Dev Server: `https://api-dev.taxrakshak.com`
- Production: `https://api.taxrakshak.com`

### 2. **Request Duration**
Shows how long each API call took (enabled by default)

### 3. **Try It Out**
Click "Try it out" → Edit parameters → "Execute" to test APIs directly!

### 4. **Export OpenAPI Spec**
Download JSON/YAML spec for Postman, Insomnia, or client generation:
- JSON: `http://localhost:8080/v3/api-docs`
- YAML: `http://localhost:8080/v3/api-docs.yaml`

### 5. **Code Generation**
Use OpenAPI Generator to create client SDKs:
```bash
# Generate Java client
openapi-generator-cli generate \
  -i http://localhost:8080/v3/api-docs \
  -g java \
  -o ./generated-client

# Generate TypeScript/React client
openapi-generator-cli generate \
  -i http://localhost:8080/v3/api-docs \
  -g typescript-axios \
  -o ./frontend/src/api
```

---

## 📸 **Screenshots**

### Main Page
- Beautiful API overview with TaxRakshak branding
- 20 grouped modules with emojis
- Clear authentication instructions

### Endpoint Details
- Request/response examples
- Schema definitions with descriptions
- Try-it-out functionality
- Response status codes

### Authentication
- Bearer token input
- Lock icons on secured endpoints
- Clear authentication status

---

## 🔍 **Search & Filter**

### Search Endpoints
Type in the filter box to find specific endpoints:
- "form16" → Shows all Form-16 related endpoints
- "admin" → Shows all admin endpoints
- "capital" → Shows capital gains endpoints

### Filter by Tags
Click on module tags to expand/collapse sections

---

## 📦 **Export/Import**

### Postman Collection
1. Go to `http://localhost:8080/v3/api-docs`
2. Copy the JSON
3. Open Postman → Import → Paste JSON
4. ✅ All endpoints imported!

### Insomnia
Same process as Postman - paste OpenAPI JSON

---

## 🎯 **Best Practices**

### ✅ DO:
- Add `@Tag` to all controllers
- Add `@Operation` to important endpoints
- Add `@Schema` descriptions to DTOs
- Use `@ApiResponse` for all status codes
- Add examples to schemas
- Group related endpoints

### ❌ DON'T:
- Enable Swagger in production (security risk)
- Expose internal/admin endpoints publicly
- Skip authentication documentation
- Forget to update docs when APIs change

---

## 🛡️ **Security**

### Production Deployment
```yaml
# Disable Swagger in production
spring:
  profiles: prod

springdoc:
  swagger-ui:
    enabled: ${SWAGGER_ENABLED:false}
  api-docs:
    enabled: ${SWAGGER_ENABLED:false}
```

### Access Control
If you need Swagger in production:
```java
@Configuration
public class SwaggerSecurityConfig {
    
    @Bean
    public SecurityFilterChain swaggerSecurity(HttpSecurity http) {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/swagger-ui/**", "/v3/api-docs/**")
            .hasRole("ADMIN")  // Only admins can see docs
        );
        return http.build();
    }
}
```

---

## 🎉 **Summary**

### What's Been Added:
✅ SpringDoc OpenAPI dependency  
✅ Beautiful Swagger UI with TaxRakshak branding  
✅ Bearer JWT authentication in Swagger  
✅ 20 API module groups with emojis  
✅ Server configuration (Local/Dev/Prod)  
✅ Comprehensive API information  
✅ Redirect controllers (/, /docs, /api-docs)  
✅ Production disable configuration  

### Features:
⚡ **Interactive API testing**  
⚡ **Beautiful UI with grouped endpoints**  
⚡ **Bearer token authentication**  
⚡ **Request/response examples**  
⚡ **Schema definitions**  
⚡ **Export to Postman/Insomnia**  
⚡ **Client code generation**  

### Access:
🌐 **http://localhost:8080/swagger-ui.html**

---

**Your API is now beautifully documented! 📚✨**

Made with ❤️ by TaxRakshak Team

