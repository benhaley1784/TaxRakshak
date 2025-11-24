# Custom Indian Validators - Usage Guide

## Overview
TaxRakshak includes custom Bean Validation 3.0 annotations for validating Indian-specific data formats.

## Available Validators

### 1. @ValidPhoneIndian
Validates Indian mobile phone numbers.

**Format:**
- 10 digits
- Must start with 6, 7, 8, or 9
- Accepts formats: `9876543210`, `+91 9876543210`, `91-9876543210`, `09876543210`

**Usage:**
```java
public class UserDto {
    @ValidPhoneIndian
    private String mobileNumber;
    
    @ValidPhoneIndian(allowNull = true)
    private String alternateMobile;
}
```

**Valid Examples:**
- `9876543210`
- `8123456789`
- `+91 9876543210`
- `91-9876543210`
- `09876543210` (old format with leading 0)

**Invalid Examples:**
- `5123456789` (starts with 5)
- `98765432` (only 8 digits)
- `12345678901` (starts with 1)

---

### 2. @ValidPAN
Validates Indian PAN (Permanent Account Number).

**Format:** `AAAAA9999A`
- First 3 characters: Any uppercase letters (AAA-ZZZ)
- 4th character: Entity type
  - `P` = Person/Individual
  - `F` = Firm/Partnership
  - `C` = Company
  - `H` = Hindu Undivided Family (HUF)
  - `A` = Association of Persons (AOP)
  - `T` = Trust
  - `B` = Body of Individuals (BOI)
  - `L` = Local Authority
  - `J` = Artificial Juridical Person
  - `G` = Government
  - `K` = Krish (Farmer/Agricultural)
- 5th character: First letter of surname/name
- Next 4 characters: Sequential number (0001-9999)
- Last character: Check digit (any uppercase letter)

**Usage:**
```java
public class TaxpayerDto {
    @ValidPAN
    private String panNumber;
    
    @ValidPAN(allowNull = true, validateEntityType = false)
    private String alternatePAN;
}
```

**Valid Examples:**
- `ABCDE1234F`
- `BNZAA2318J`
- `AFZPK7190K`
- `AABCP1234C` (Company)
- `AABCT1234T` (Trust)

**Invalid Examples:**
- `ABC1234567` (wrong format)
- `abcde1234f` (lowercase not allowed)
- `ABCXE1234F` (X is not valid entity type when validateEntityType=true)

---

### 3. @ValidAadhar
Validates Indian Aadhaar number with Verhoeff algorithm checksum.

**Format:**
- 12 digits
- Cannot start with 0 or 1
- Must pass Verhoeff checksum validation

**Usage:**
```java
public class CitizenDto {
    @ValidAadhar
    private String aadharNumber;
    
    @ValidAadhar(allowNull = true, validateChecksum = false)
    private String aadharOptional;
}
```

**Valid Examples:**
- `234567890123` (if checksum passes)
- `9876 5432 1098` (spaces are allowed)
- `9876-5432-1098` (dashes are allowed)

**Invalid Examples:**
- `012345678901` (starts with 0)
- `123456789012` (starts with 1)
- `98765432` (less than 12 digits)

---

### 4. @ValidGSTIN
Validates Indian GSTIN (Goods and Services Tax Identification Number).

**Format:** `99AAAAA9999A9Z9`
- First 2 digits: State code (01-37)
- Next 10 characters: PAN of the entity
- 13th character: Entity registration number (1-9, A-Z)
- 14th character: Always 'Z'
- 15th character: Check digit (0-9, A-Z)

**Usage:**
```java
public class BusinessDto {
    @ValidGSTIN
    private String gstin;
    
    @ValidGSTIN(allowNull = true)
    private String gstinOptional;
}
```

**Valid Examples:**
- `29ABCDE1234F1Z5`
- `07AABCP1234C1Z8`
- `27AABCT1234T2ZA`

**Invalid Examples:**
- `99ABCDE1234F1Z5` (invalid state code)
- `29ABCDE1234F1Y5` (14th char must be Z)
- `29abcde1234f1z5` (lowercase not allowed)

---

## Complete DTO Example

```java
package com.tax.rakshak.user.dto;

import com.tax.rakshak.validation.*;
import jakarta.validation.constraints.*;

@Data
public class TaxpayerRegistrationDto {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @ValidPhoneIndian(message = "Invalid Indian mobile number")
    private String mobileNumber;

    @ValidPAN(message = "Invalid PAN number")
    private String panNumber;

    @ValidAadhar(allowNull = true, message = "Invalid Aadhaar number")
    private String aadharNumber;

    @ValidGSTIN(allowNull = true, message = "Invalid GSTIN")
    private String gstin;

    @NotBlank
    private String address;

    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid PIN code")
    private String pinCode;
}
```

---

## Controller Example

```java
@RestController
@RequestMapping("/api/v1/taxpayer")
public class TaxpayerController {

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<String>> register(
            @Valid @RequestBody TaxpayerRegistrationDto dto) {
        
        // Validation happens automatically
        // If validation fails, GlobalExceptionHandler catches it
        
        return ResponseEntity.ok(
            BaseResponse.success("Taxpayer registered successfully")
        );
    }
}
```

---

## Error Response Example

When validation fails, the `GlobalExceptionHandler` automatically formats errors:

**Request:**
```json
{
  "fullName": "John Doe",
  "email": "invalid-email",
  "mobileNumber": "1234567890",
  "panNumber": "INVALID123",
  "aadharNumber": "012345678901"
}
```

**Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Validation failed",
  "timestamp": "2024-01-15T10:30:00",
  "error": {
    "code": "VALIDATION_ERROR",
    "detail": "Input validation failed",
    "validationErrors": {
      "email": "Invalid email format",
      "mobileNumber": "Invalid Indian mobile number. Must be 10 digits starting with 6, 7, 8, or 9",
      "panNumber": "Invalid PAN number. Format should be: AAAAA9999A (e.g., ABCDE1234F)",
      "aadharNumber": "Invalid Aadhaar number. Must be 12 digits and pass checksum validation"
    }
  }
}
```

---

## Testing Examples

### Valid Test Cases
```java
@Test
void testValidPhoneNumbers() {
    assertTrue(isValid("9876543210"));      // Standard format
    assertTrue(isValid("+91 9876543210"));  // With country code
    assertTrue(isValid("91-9876543210"));   // With dash
    assertTrue(isValid("09876543210"));     // Old format
}

@Test
void testValidPAN() {
    assertTrue(isValid("ABCDE1234F"));      // Person
    assertTrue(isValid("AABCP1234C"));      // Company
    assertTrue(isValid("AABCT1234T"));      // Trust
}

@Test
void testValidGSTIN() {
    assertTrue(isValid("29ABCDE1234F1Z5"));
    assertTrue(isValid("07AABCP1234C1Z8"));
}
```

### Invalid Test Cases
```java
@Test
void testInvalidPhoneNumbers() {
    assertFalse(isValid("5123456789"));     // Starts with 5
    assertFalse(isValid("98765"));          // Too short
    assertFalse(isValid("abcdefghij"));     // Not numeric
}

@Test
void testInvalidPAN() {
    assertFalse(isValid("ABC1234567"));     // Wrong format
    assertFalse(isValid("abcde1234f"));     // Lowercase
    assertFalse(isValid("ABCDE12345"));     // Wrong length
}
```

---

## Configuration Options

All validators support the following options:

### allowNull
Allow null or empty values to pass validation.

```java
@ValidPhoneIndian(allowNull = true)
private String optionalPhone;
```

### PAN-specific Options

**validateEntityType:** Validate the 4th character is a valid entity type.

```java
@ValidPAN(validateEntityType = false)
private String panNumber;  // Skips entity type validation
```

### Aadhaar-specific Options

**validateChecksum:** Validate using Verhoeff algorithm.

```java
@ValidAadhar(validateChecksum = false)
private String aadharNumber;  // Skips checksum validation (not recommended)
```

---

## Best Practices

1. **Always use @Valid in controllers** to enable automatic validation
2. **Use allowNull = true** for optional fields instead of making the annotation optional
3. **Combine with other validators** like `@NotBlank`, `@Size`, etc.
4. **Handle validation errors gracefully** - GlobalExceptionHandler does this automatically
5. **Test edge cases** - use spaces, dashes, country codes in phone numbers
6. **Keep checksum validation enabled** for Aadhaar (security best practice)

---

## Real-World Integration

### Registration Form
```java
@PostMapping("/register")
public ResponseEntity<BaseResponse<AuthResponse>> register(
        @Valid @RequestBody UserRegistrationDto dto) {
    
    // All validations pass if we reach here
    AuthResponse response = authService.register(dto);
    return ResponseEntity.ok(BaseResponse.success(response));
}
```

### Update Profile
```java
@PutMapping("/profile")
public ResponseEntity<BaseResponse<UserDto>> updateProfile(
        @Valid @RequestBody UserProfileDto dto,
        Authentication authentication) {
    
    String username = authentication.getName();
    UserDto updated = userService.updateProfile(username, dto);
    return ResponseEntity.ok(BaseResponse.success(updated));
}
```

---

## Dependencies

These validators use:
- **Bean Validation 3.0** (Jakarta Validation)
- **Spring Boot Starter Validation** (already in pom.xml)
- Java 21 Pattern matching and regex

No additional dependencies required!

---

## Support

For issues or questions about validators:
1. Check the validator source code for detailed comments
2. Review the examples in this document
3. Test with the provided test cases
4. Refer to the package-info.java for API documentation

