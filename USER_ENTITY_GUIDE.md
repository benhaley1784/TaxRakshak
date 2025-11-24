# User Entity - Complete Guide

## Overview
Comprehensive User entity with Spring Data JPA auditing, OTP functionality, role-based access control, and security features.

## Entity Structure

### Table: `users`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, Auto-increment | User ID |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Username |
| email | VARCHAR(100) | UNIQUE, NOT NULL | Email address |
| phone_number | VARCHAR(15) | UNIQUE, NOT NULL | Indian mobile number |
| password | VARCHAR(255) | NOT NULL | BCrypt encrypted password |
| first_name | VARCHAR(50) | - | First name |
| last_name | VARCHAR(50) | - | Last name |
| status | VARCHAR(20) | NOT NULL | Account status |
| otp_code | VARCHAR(10) | - | Current OTP code |
| otp_expiry | TIMESTAMP | - | OTP expiration time |
| otp_verified | BOOLEAN | DEFAULT false | OTP verification status |
| account_non_expired | BOOLEAN | DEFAULT true | Account expiration flag |
| account_non_locked | BOOLEAN | DEFAULT true | Account lock flag |
| credentials_non_expired | BOOLEAN | DEFAULT true | Credentials expiration flag |
| enabled | BOOLEAN | DEFAULT false | Account enabled flag |
| failed_login_attempts | INTEGER | DEFAULT 0 | Failed login count |
| locked_until | TIMESTAMP | - | Lock expiration time |
| last_login | TIMESTAMP | - | Last successful login |
| last_login_ip | VARCHAR(45) | - | Last login IP address |
| created_date | TIMESTAMP | NOT NULL | Creation timestamp |
| last_modified_date | TIMESTAMP | - | Last modification timestamp |
| created_by | VARCHAR(50) | - | Creator username |
| last_modified_by | VARCHAR(50) | - | Last modifier username |

### Table: `user_roles`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| user_id | BIGINT | FK → users(id) | User reference |
| role | VARCHAR(20) | NOT NULL | Role name (USER, ADMIN, CA) |

## Features

### ✅ Unique Constraints
- **Email**: Unique and indexed for fast lookups
- **Phone Number**: Unique Indian mobile validation
- **Username**: Unique identifier

### ✅ BCrypt Password Encryption
- Automatically handled by Spring Security
- 10 rounds (default strength)
- One-way hashing

### ✅ Role-Based Access Control (RBAC)
Three built-in roles:
- **USER**: Regular user (default)
- **ADMIN**: Administrator with full access
- **CA**: Chartered Accountant with tax filing privileges

### ✅ OTP Functionality
- 6-digit random OTP
- 10-minute validity period
- Auto-cleanup of expired OTPs
- Account activation on verification

### ✅ Account Status
Five status levels:
- **PENDING**: Awaiting OTP verification
- **ACTIVE**: Active and verified
- **SUSPENDED**: Temporarily suspended
- **BLOCKED**: Permanently blocked
- **DELETED**: Soft-deleted

### ✅ Full Audit Trail
- `@CreatedDate`: Auto-set on creation
- `@LastModifiedDate`: Auto-updated on changes
- `@CreatedBy`: Creator username
- `@LastModifiedBy`: Last modifier username

### ✅ Security Features
- Failed login tracking (max 5 attempts)
- Auto-lock for 30 minutes after 5 failed attempts
- IP address tracking
- Last login timestamp

## Code Examples

### Create New User

```java
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    
    @Transactional
    public User createUser(RegisterRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.PENDING)
                .enabled(false)
                .build();
        
        User savedUser = userRepository.save(user);
        
        // Generate and send OTP
        String otp = otpService.generateOtp(savedUser);
        // Send OTP via SMS/Email (implement separately)
        
        return savedUser;
    }
}
```

### Verify OTP

```java
@PostMapping("/verify-otp")
public ResponseEntity<BaseResponse<String>> verifyOtp(
        @RequestParam String username,
        @RequestParam String otp) {
    
    User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    
    boolean verified = otpService.verifyOtp(user, otp);
    
    if (verified) {
        return ResponseEntity.ok(
            BaseResponse.success("Account activated successfully")
        );
    } else {
        throw new BusinessException("Invalid OTP", "INVALID_OTP");
    }
}
```

### Check User Roles

```java
// Check if user has specific role
if (user.hasRole(User.Role.ADMIN)) {
    // Admin-specific logic
}

// Add role to user
user.addRole(User.Role.CA);
userRepository.save(user);

// Remove role from user
user.removeRole(User.Role.USER);
userRepository.save(user);

// Get all authorities for Spring Security
Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
// Returns: [ROLE_USER, ROLE_ADMIN, ROLE_CA]
```

### Handle Failed Login

```java
@Service
public class AuthenticationService {
    
    @Transactional
    public void handleFailedLogin(User user) {
        user.incrementFailedLoginAttempts();
        userRepository.save(user);
        
        if (!user.isAccountNonLocked()) {
            throw new BusinessException(
                "Account locked due to multiple failed login attempts. " +
                "Please try again after 30 minutes.",
                "ACCOUNT_LOCKED"
            );
        }
    }
    
    @Transactional
    public void handleSuccessfulLogin(User user, String ipAddress) {
        user.resetFailedLoginAttempts();
        user.updateLastLogin(ipAddress);
        userRepository.save(user);
    }
}
```

### Query Examples

```java
// Find by username
Optional<User> user = userRepository.findByUsername("john_doe");

// Find by email
Optional<User> user = userRepository.findByEmail("john@example.com");

// Find by phone
Optional<User> user = userRepository.findByPhoneNumber("9876543210");

// Check if exists
boolean exists = userRepository.existsByEmail("test@example.com");

// Find all admins
List<User> admins = userRepository.findByRole(User.Role.ADMIN);

// Find all active users
List<User> activeUsers = userRepository.findByStatus(User.UserStatus.ACTIVE);

// Find pending users older than 24 hours
LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
List<User> pendingUsers = userRepository.findByStatusAndCreatedDateBefore(
    User.UserStatus.PENDING,
    cutoff
);

// Count users by status
long activeCount = userRepository.countByStatus(User.UserStatus.ACTIVE);
long adminCount = userRepository.countByRole(User.Role.ADMIN);
```

## Database Schema (PostgreSQL)

```sql
-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(15) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    otp_code VARCHAR(10),
    otp_expiry TIMESTAMP,
    otp_verified BOOLEAN DEFAULT FALSE,
    account_non_expired BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    credentials_non_expired BOOLEAN DEFAULT TRUE,
    enabled BOOLEAN DEFAULT FALSE,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP,
    last_login TIMESTAMP,
    last_login_ip VARCHAR(45),
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP,
    created_by VARCHAR(50),
    last_modified_by VARCHAR(50)
);

-- User roles table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_phone ON users(phone_number);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_status ON users(status);
```

## Scheduled Maintenance

### OTP Cleanup (Hourly)
Removes expired OTP codes from database:
```java
@Scheduled(cron = "0 0 * * * *") // Every hour
public void cleanupExpiredOtps() {
    otpService.cleanupExpiredOtps();
}
```

### Account Unlock (Every 15 minutes)
Unlocks accounts whose lock period has expired:
```java
@Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
public void unlockExpiredAccounts() {
    otpService.unlockExpiredLocks();
}
```

## Default Admin Account

On first startup, a default admin account is created:

- **Username**: `admin`
- **Email**: `admin@taxrakshak.com`
- **Phone**: `9999999999`
- **Password**: `Admin@123`
- **Roles**: ADMIN, USER
- **Status**: ACTIVE

⚠️ **Change this password in production!**

## Security Considerations

### Password Requirements
Implement in your `RegisterRequest` DTO:
```java
@Pattern(
    regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$",
    message = "Password must contain at least 8 characters, one uppercase, one lowercase, one digit, and one special character"
)
private String password;
```

### Phone Number Validation
Uses custom `@ValidPhoneIndian` annotation:
```java
@ValidPhoneIndian(message = "Invalid Indian mobile number")
private String phoneNumber;
```

### Account Lockout Policy
- 5 failed login attempts → 30 minute lock
- Auto-unlock after timeout
- Counter resets on successful login

### OTP Security
- 6 random digits (SecureRandom)
- 10-minute validity
- Single-use (cleared after verification)
- Resend cooldown period

## API Response Example

### User Response DTO (Safe)
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "phoneNumber": "9876543210",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["USER"],
  "status": "ACTIVE",
  "enabled": true,
  "lastLogin": "2024-01-15T10:30:00",
  "createdDate": "2024-01-01T08:00:00",
  "lastModifiedDate": "2024-01-15T10:30:00"
}
```

Note: Password and OTP fields are **never** exposed in API responses.

## Migration from Old User Entity

If you had a previous User entity:

```java
// Old entity will be dropped, new schema created
// Make sure to backup data before running the application

// Data migration script (if needed):
INSERT INTO users (username, email, phone_number, password, ...)
SELECT username, email, phone, password, ...
FROM old_users_table;
```

## Testing

### Unit Test Example
```java
@Test
void testUserCreation() {
    User user = User.builder()
            .username("testuser")
            .email("test@example.com")
            .phoneNumber("9876543210")
            .password("encodedPassword")
            .build();
    
    assertNotNull(user);
    assertEquals("testuser", user.getUsername());
    assertTrue(user.getRoles().contains(User.Role.USER));
    assertEquals(User.UserStatus.PENDING, user.getStatus());
}

@Test
void testOtpValidation() {
    User user = new User();
    user.setOtpCode("123456");
    user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
    
    assertTrue(user.isOtpValid("123456"));
    assertFalse(user.isOtpValid("wrong"));
}

@Test
void testFailedLoginAttempts() {
    User user = User.builder().build();
    
    for (int i = 0; i < 5; i++) {
        user.incrementFailedLoginAttempts();
    }
    
    assertFalse(user.isAccountNonLocked());
    assertNotNull(user.getLockedUntil());
}
```

## Troubleshooting

### Issue: Auditing not working
**Solution**: Ensure `@EnableJpaAuditing` is present in a configuration class:
```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig { ... }
```

### Issue: OTP not expiring
**Solution**: Check if scheduling is enabled:
```java
@Configuration
@EnableScheduling
public class SchedulingConfig { }
```

### Issue: Unique constraint violation
**Solution**: Check for existing email/phone/username before creating user:
```java
if (userRepository.existsByEmail(email)) {
    throw new BusinessException("Email already exists");
}
```

## Performance Tips

1. **Use indexes** on frequently queried columns (already configured)
2. **Eager fetch roles** (already configured with `FetchType.EAGER`)
3. **Batch operations** for bulk updates
4. **Pagination** for large result sets

```java
Pageable pageable = PageRequest.of(0, 20);
Page<User> users = userRepository.findAll(pageable);
```

## Related Files

- `User.java` - Main entity
- `UserRepository.java` - Repository with custom queries
- `UserResponseDto.java` - Safe response DTO
- `OtpService.java` - OTP generation and verification
- `DataInitializer.java` - Creates default admin
- `MaintenanceScheduler.java` - Background cleanup tasks
- `AuditConfig.java` - JPA auditing configuration

## Summary

✅ Unique phone, email, username  
✅ BCrypt password encryption  
✅ Roles: USER, ADMIN, CA  
✅ OTP with 10-minute expiry  
✅ Status: PENDING, ACTIVE, etc.  
✅ Full audit trail (@CreatedDate, @LastModifiedDate, @CreatedBy, @LastModifiedBy)  
✅ Security features (failed login tracking, account locking)  
✅ Auto-maintenance (OTP cleanup, account unlock)  
✅ Default admin account  
✅ Production-ready with indexes and optimizations  

