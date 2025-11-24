# 🎨 Swagger Annotation Guide - Add to Your Controllers

## 📝 **How to Annotate Your Controllers**

This guide shows you exactly how to add Swagger annotations to make your API documentation beautiful!

---

## 1️⃣ **Controller-Level Annotations**

### @Tag - Groups endpoints in Swagger UI
```java
@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "2. Documents", description = "📄 Upload, view, and manage documents")
public class DocumentController {
    // ...
}
```

**All 20 Module Tags:**
```java
"1. Authentication"           // 🔐 Auth endpoints
"2. Documents"                // 📄 Document management
"3. Form16 Parsing"          // 📋 Form-16
"4. Payslip Parsing"         // 💰 Payslips
"5. AIS/TIS"                 // 📊 AIS/TIS
"6. Tax Regime Chooser"      // ⚖️ Regime comparison
"7. Capital Gains"           // 📈 STCG/LTCG
"8. Crypto/VDA"              // ₿ Crypto
"9. ESOP/RSU"                // 💼 ESOP/RSU
"10. Deductions"             // 🎯 Chapter VI-A
"11. Other Income"           // 💵 Other sources
"12. IT Portal Integration"  // 🌐 IT Portal
"13. ITR Generation"         // 📝 ITR JSON
"14. Tax Summary"            // 📊 Summary
"15. Notices"                // ⚠️ Notices
"16. Bank SMS Parser"        // 💳 SMS parsing
"17. Payments"               // 💰 Razorpay
"18. Admin Dashboard"        // 👨‍💼 Admin
"19. Cache Management"       // ⚡ Cache
"20. Health & Monitoring"    // 🏥 Health
```

---

## 2️⃣ **Method-Level Annotations**

### @Operation - Describes endpoint
```java
@PostMapping("/upload")
@Operation(
    summary = "Upload document",
    description = "Upload Form-16, Payslip, AIS, or other tax documents. " +
                 "Max size: 10MB. Supports PDF, Excel, and image formats."
)
public BaseResponse<DocumentUploadResponse> upload(...) {
    // ...
}
```

### @ApiResponses - Document all response codes
```java
@ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Document uploaded successfully",
        content = @Content(schema = @Schema(implementation = DocumentUploadResponse.class))
    ),
    @ApiResponse(
        responseCode = "400",
        description = "Invalid file format or size exceeded"
    ),
    @ApiResponse(
        responseCode = "401",
        description = "Unauthorized - JWT token missing or invalid"
    ),
    @ApiResponse(
        responseCode = "413",
        description = "File size exceeds 10MB limit"
    ),
    @ApiResponse(
        responseCode = "429",
        description = "Rate limit exceeded"
    )
})
```

### @SecurityRequirement - Mark secured endpoints
```java
@GetMapping("/{id}")
@SecurityRequirement(name = "Bearer Authentication")
@Operation(summary = "Get document by ID")
public BaseResponse<DocumentResponse> getDocument(@PathVariable String id) {
    // ...
}
```

---

## 3️⃣ **Parameter Annotations**

### @Parameter - Describe path/query params
```java
@GetMapping("/{userId}/documents")
@Operation(summary = "Get user documents")
public BaseResponse<List<Document>> getUserDocuments(
    @Parameter(description = "User ID (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
    @PathVariable String userId,
    
    @Parameter(description = "Page number (0-indexed)", example = "0")
    @RequestParam(defaultValue = "0") int page,
    
    @Parameter(description = "Page size", example = "20")
    @RequestParam(defaultValue = "20") int size
) {
    // ...
}
```

---

## 4️⃣ **Request Body Annotations**

### @Schema - Describe DTO fields
```java
@Schema(description = "Document upload request")
public class DocumentUploadRequest {
    
    @Schema(
        description = "Type of document",
        example = "FORM16",
        allowableValues = {"FORM16", "PAYSLIP", "AIS", "CAPITAL_GAINS_EXCEL"}
    )
    private DocumentType documentType;
    
    @Schema(
        description = "Financial year",
        example = "2024-25",
        pattern = "\\d{4}-\\d{2}"
    )
    private String financialYear;
}
```

---

## 5️⃣ **Complete Controller Example**

```java
package com.tax.rakshak.document;

import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.document.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "2. Documents", description = "📄 Upload, view, and manage documents (Form-16, Payslip, AIS, etc.)")
public class DocumentController {

    private final DocumentUploadService documentUploadService;
    private final DocumentService documentService;

    /**
     * Upload document
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "heavy")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
        summary = "Upload document",
        description = """
            Upload tax documents for automatic parsing:
            - **Form-16**: Employee salary certificate
            - **Payslip**: Monthly salary slips
            - **AIS**: Annual Information Statement
            - **Capital Gains**: Broker statements (Zerodha/Groww/Upstox)
            
            **File Requirements:**
            - Max size: 10MB
            - Formats: PDF, Excel (.xlsx, .xls, .csv), Images (for OCR)
            - Virus scanning enabled (ClamAV)
            - Encrypted storage with AES-256
            
            **Returns:**
            - Document ID
            - Signed download URL (expires in 5 minutes)
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Document uploaded successfully",
            content = @Content(schema = @Schema(implementation = DocumentUploadResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "Invalid file format or parameters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required"),
        @ApiResponse(responseCode = "413", description = "File size exceeds 10MB limit"),
        @ApiResponse(responseCode = "415", description = "Unsupported media type"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded (10 uploads/min)")
    })
    public BaseResponse<DocumentUploadResponse> uploadDocument(
            @Parameter(description = "Document file (PDF, Excel, or Image)", required = true)
            @RequestParam("file") MultipartFile file,
            
            @Parameter(description = "Document type", required = true, example = "FORM16")
            @RequestParam("documentType") DocumentType documentType,
            
            @AuthenticationPrincipal User currentUser
    ) {
        log.info("Document upload request: type={}, size={}", documentType, file.getSize());
        
        DocumentUploadResponse response = documentUploadService.uploadDocument(
                file, documentType, currentUser.getId()
        );
        
        return BaseResponse.success(response, "Document uploaded successfully");
    }

    /**
     * Get document by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
        summary = "Get document by ID",
        description = "Retrieve document details including parsing status and extracted data preview."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Document found",
            content = @Content(schema = @Schema(implementation = DocumentDetailResponse.class))
        ),
        @ApiResponse(responseCode = "404", description = "Document not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - not your document")
    })
    public BaseResponse<DocumentDetailResponse> getDocument(
            @Parameter(description = "Document ID (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id,
            
            @AuthenticationPrincipal User currentUser
    ) {
        // Implementation...
        return BaseResponse.success(null, "Document retrieved");
    }

    /**
     * List user's documents (paginated)
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
        summary = "List user's documents",
        description = "Get paginated list of all documents uploaded by the current user."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Documents retrieved",
            content = @Content(schema = @Schema(implementation = DocumentListResponse.class))
        )
    })
    public BaseResponse<Page<DocumentResponse>> listDocuments(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            
            @Parameter(description = "Filter by document type", example = "FORM16")
            @RequestParam(required = false) DocumentType type,
            
            @Parameter(description = "Filter by status", example = "PROCESSED")
            @RequestParam(required = false) DocumentStatus status,
            
            @AuthenticationPrincipal User currentUser
    ) {
        // Implementation...
        return BaseResponse.success(null, "Documents retrieved");
    }
}
```

---

## 6️⃣ **DTO Annotation Examples**

### Request DTO
```java
@Schema(description = "Tax regime comparison input")
public class TaxCalculationInput {
    
    @Schema(
        description = "Gross total income",
        example = "1200000",
        minimum = "0"
    )
    @NotNull
    private BigDecimal grossIncome;
    
    @Schema(
        description = "Section 80C investments (max ₹1.5L)",
        example = "150000",
        minimum = "0",
        maximum = "150000"
    )
    private BigDecimal section80C;
    
    @Schema(
        description = "Financial year",
        example = "2024-25",
        pattern = "\\d{4}-\\d{2}"
    )
    @NotBlank
    private String financialYear;
}
```

### Response DTO
```java
@Schema(description = "Tax regime comparison result")
public class RegimeComparisonResult {
    
    @Schema(description = "Old regime calculation")
    private TaxCalculationResult oldRegime;
    
    @Schema(description = "New regime calculation")
    private TaxCalculationResult newRegime;
    
    @Schema(
        description = "Recommended regime (OLD or NEW)",
        example = "NEW"
    )
    private TaxRegime recommended;
    
    @Schema(
        description = "Tax savings with recommended regime",
        example = "25000"
    )
    private BigDecimal savings;
    
    @Schema(description = "Explanation of recommendation")
    private String explanation;
}
```

---

## 7️⃣ **Quick Checklist**

### ✅ For Every Controller:
- [ ] Add `@Tag` with module name and emoji
- [ ] Add `@RequestMapping` for base path
- [ ] Add `@RequiredArgsConstructor` if using DI

### ✅ For Every Endpoint:
- [ ] Add `@Operation` with summary and description
- [ ] Add `@ApiResponses` for all status codes (200, 400, 401, 404, etc.)
- [ ] Add `@SecurityRequirement` if secured
- [ ] Add `@RateLimited` if rate-limited
- [ ] Add `@PreAuthorize` for role-based access

### ✅ For Every Parameter:
- [ ] Add `@Parameter` with description and example
- [ ] Add validation annotations (`@NotNull`, `@Valid`, etc.)

### ✅ For Every DTO:
- [ ] Add `@Schema` at class level
- [ ] Add `@Schema` for each field with:
  - Description
  - Example
  - Min/max values (if applicable)
  - Pattern (if applicable)
  - Allowed values (if enum)

---

## 8️⃣ **Testing Your Docs**

1. **Start the application**
   ```bash
   mvn spring-boot:run
   ```

2. **Open Swagger UI**
   ```
   http://localhost:8080/swagger-ui.html
   ```

3. **Verify**:
   - [ ] All endpoints are grouped by module
   - [ ] "Authorize" button is visible
   - [ ] All endpoints show correct request/response examples
   - [ ] "Try it out" works for test endpoints
   - [ ] Schemas show all fields with descriptions

---

## 🎉 **Summary**

By adding these annotations, you get:
- ✅ Beautiful, professional API documentation
- ✅ Grouped endpoints by module
- ✅ Interactive "Try it out" functionality
- ✅ Clear request/response examples
- ✅ Authentication flow documentation
- ✅ Export to Postman/Insomnia
- ✅ Client SDK generation support

---

**Made with ❤️ by TaxRakshak Team**

Now go annotate all your controllers! 🚀

