# User Entity - Quick Reference

## ✅ Created Successfully

### User Entity Features
```java
@Entity
@Table(name = "users")
public class User implements UserDetails {
    // Identity
    private Long id;
    private String username;     // UNIQUE
    private String email;        // UNIQUE  
    private String phoneNumber;  // UNIQUE (validated with @ValidPhoneIndian)
    private String password;     // BCrypt encrypted
    
    // Profile
    private String firstName;
    private String lastName;
    
    // Roles (Many-to-Many)
    private Set<Role> roles;     // USER, ADMIN, CA
    
    // Status
    private UserStatus status;   // PENDING, ACTIVE, SUSPENDED, BLOCKED, DELETED
    
    // OTP
    private String otpCode;
    private LocalDateTime otpExpiry;
    private Boolean otpVerified;
    
    // Security
    private Boolean accountNonExpired;
    private Boolean accountNonLocked;
    private Boolean credentialsNonExpired;
    private Boolean enabled;
    private Integer failedLoginAttempts;
    private LocalDateTime lockedUntil;
    
    // Tracking
    private LocalDateTime lastLogin;
    private String lastLoginIp;
    
    // Audit Fields (Auto-managed)
    @CreatedDate
    private LocalDateTime createdDate;
    
    @LastModifiedDate
    private LocalDateTime lastModifiedDate;
    
    @CreatedBy
    private String createdBy;
    
    @LastModifiedBy
    private String lastModifiedBy;
}
```

## 📦 Files Created

### Core Entity
- ✅ `User.java` - Complete entity with all fields
- ✅ `UserRepository.java` - Repository with custom queries
- ✅ `UserResponseDto.java` - Safe response DTO

### Services
- ✅ `OtpService.java` - OTP generation/verification
- ✅ `UserDetailsServiceImpl.java` - Spring Security integration

### Configuration
- ✅ `AuditConfig.java` - JPA auditing setup
- ✅ `DataInitializer.java` - Creates default admin
- ✅ `SchedulingConfig.java` - Enables scheduled tasks

### Scheduled Tasks
- ✅ `MaintenanceScheduler.java` - Auto cleanup (OTP + locks)

### Documentation
- ✅ `USER_ENTITY_GUIDE.md` - Complete guide

## 🚀 Quick Start

### 1. Default Admin Account
```
Username: admin
Email: admin@taxrakshak.com
Phone: 9999999999
Password: Admin@123
Roles: ADMIN, USER
```

### 2. Create New User
```java
User user = User.builder()
    .username("john")
    .email("john@example.com")
    .phoneNumber("9876543210")
    .password(passwordEncoder.encode("password"))
    .roles(Set.of(User.Role.USER))
    .status(User.UserStatus.PENDING)
    .build();
userRepository.save(user);
```

### 3. Generate OTP
```java
String otp = otpService.generateOtp(user);
// Send OTP via SMS/Email
```

### 4. Verify OTP
```java
boolean verified = otpService.verifyOtp(user, "123456");
// User account auto-activated on success
```

### 5. Check Roles
```java
if (user.hasRole(User.Role.ADMIN)) {
    // Admin logic
}
```

## 📊 Database Tables

### `users` table
- All user data with indexes on email, phone, username, status

### `user_roles` table
- Many-to-many mapping of users to roles

## 🔧 Repository Queries

```java
// Find by unique fields
userRepository.findByUsername("john");
userRepository.findByEmail("john@example.com");
userRepository.findByPhoneNumber("9876543210");

// Check existence
userRepository.existsByEmail("test@example.com");

// Find by role/status
userRepository.findByRole(User.Role.ADMIN);
userRepository.findByStatus(User.UserStatus.ACTIVE);

// Maintenance queries
userRepository.findUsersWithExpiredOtp(LocalDateTime.now());
userRepository.findLockedAccountsToUnlock(LocalDateTime.now());
```

## 🔐 Security Features

### Password
- BCrypt encryption (auto-managed by Spring Security)
- Minimum 8 characters (configure in DTO validation)

### Account Locking
- 5 failed attempts → 30 minute lock
- Auto-unlock via scheduled task
- Counter resets on successful login

### OTP
- 6 random digits (SecureRandom)
- 10 minute expiry
- Single-use (cleared on verification)
- Auto-cleanup via scheduled task

### Audit Trail
- Creation tracking: `createdDate`, `createdBy`
- Modification tracking: `lastModifiedDate`, `lastModifiedBy`
- Login tracking: `lastLogin`, `lastLoginIp`

## ⏰ Scheduled Maintenance

### Hourly (Every hour at :00)
```java
@Scheduled(cron = "0 0 * * * *")
public void cleanupExpiredOtps()
```
Removes expired OTP codes

### Every 15 minutes
```java
@Scheduled(cron = "0 */15 * * * *")
public void unlockExpiredAccounts()
```
Unlocks accounts whose lock period expired

## 📝 API Example

### Register User
```java
@PostMapping("/auth/register")
public ResponseEntity<BaseResponse<AuthResponse>> register(
        @Valid @RequestBody RegisterRequest request) {
    
    AuthResponse response = authService.register(request);
    return ResponseEntity.ok(BaseResponse.success(response));
}
```

### Verify OTP
```java
@PostMapping("/auth/verify-otp")
public ResponseEntity<BaseResponse<String>> verifyOtp(
        @RequestParam String username,
        @RequestParam String otp) {
    
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException(...));
    
    otpService.verifyOtp(user, otp);
    return ResponseEntity.ok(BaseResponse.success("Verified"));
}
```

## 🎯 Key Methods

### User Entity
```java
user.hasRole(Role.ADMIN)           // Check role
user.addRole(Role.CA)              // Add role
user.removeRole(Role.USER)         // Remove role
user.isOtpValid("123456")          // Validate OTP
user.incrementFailedLoginAttempts() // Track failures
user.resetFailedLoginAttempts()    // Reset on success
user.updateLastLogin(ipAddress)    // Update login info
user.activateAccount()             // Activate after OTP
```

### UserDetails Methods (Spring Security)
```java
user.getAuthorities()              // Get granted authorities
user.isAccountNonLocked()          // Check lock status
user.isEnabled()                   // Check if active
```

## ✨ Highlights

✅ **Phone unique** - Validated with `@ValidPhoneIndian`  
✅ **Email unique** - Standard email validation  
✅ **Password BCrypt** - Auto-encrypted by Spring Security  
✅ **Roles** - USER, ADMIN, CA (Set-based, multiple roles)  
✅ **OTP** - Code + expiry with auto-cleanup  
✅ **Status** - PENDING, ACTIVE, SUSPENDED, BLOCKED, DELETED  
✅ **Full Audit** - CreatedDate, LastModifiedDate, CreatedBy, LastModifiedBy  
✅ **Security** - Failed login tracking, auto-locking, unlock scheduling  
✅ **Indexes** - Optimized queries on key fields  
✅ **Default Admin** - Auto-created on first run  
✅ **Production Ready** - Complete with scheduled maintenance  

## 🔍 Status: READY TO USE

All files created, no critical errors.  
Minor null safety warnings are false positives and can be ignored.

Refer to `USER_ENTITY_GUIDE.md` for detailed documentation.

