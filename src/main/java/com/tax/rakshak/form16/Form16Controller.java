package com.tax.rakshak.form16;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.form16.dto.Form16DetailResponse;
import com.tax.rakshak.form16.dto.Form16ParseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for Form16 parsing operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/form16")
@RequiredArgsConstructor
public class Form16Controller {

    private final Form16ParsingService form16ParsingService;
    private final Form16DataRepository form16DataRepository;
    private final DocumentRepository documentRepository;

    /**
     * Parse Form16 from uploaded document
     */
    @PostMapping("/parse/{documentId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Form16ParseResponse>> parseForm16(
            @PathVariable Long documentId,
            Authentication authentication) {

        log.info("Form16 parse request for document ID: {}", documentId);

        try {
            // Get document
            Document document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

            // Parse Form16
            Form16Data form16Data = form16ParsingService.parseForm16(document, authentication.getName());

            // Build response
            Form16ParseResponse response = Form16ParseResponse.builder()
                    .form16Id(form16Data.getId())
                    .documentId(document.getId())
                    .parsingStatus(form16Data.getParsingStatus())
                    .parsingMethod(form16Data.getParsingMethod())
                    .confidenceScore(form16Data.getConfidenceScore())
                    .fieldsExtracted(form16Data.getFieldsExtracted())
                    .fieldsFailed(form16Data.getFieldsFailed())
                    .parsedAt(form16Data.getParsedAt())
                    .employeeName(form16Data.getEmployeeName())
                    .employeePan(form16Data.getEmployeePan())
                    .assessmentYear(form16Data.getAssessmentYear())
                    .grossSalary(form16Data.getGrossSalary())
                    .totalDeductions(form16Data.getTotalDeductionsChapterVia())
                    .taxableSalary(form16Data.getTaxableSalary())
                    .tdsDeducted(form16Data.getTdsDeductedYearly())
                    .message(getParsingMessage(form16Data))
                    .build();

            return ResponseEntity.ok(BaseResponse.success(response, "Form16 parsing completed"));

        } catch (Exception e) {
            log.error("Form16 parsing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Form16 parsing failed", e);
        }
    }

    /**
     * Get parsed Form16 details
     */
    @GetMapping("/{form16Id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Form16DetailResponse>> getForm16Details(
            @PathVariable Long form16Id,
            Authentication authentication) {

        log.info("Get Form16 details request. ID: {}", form16Id);

        Form16Data form16Data = form16DataRepository.findById(form16Id)
                .orElseThrow(() -> new ResourceNotFoundException("Form16Data", "id", form16Id));

        Form16DetailResponse response = mapToDetailResponse(form16Data);

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    /**
     * Get all Form16 data for user
     */
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<List<Form16ParseResponse>>> getUserForm16Data(
            Authentication authentication) {

        log.info("Get user Form16 data request. User: {}", authentication.getName());

        // This would need user retrieval logic
        List<Form16Data> form16DataList = form16DataRepository.findAll().stream()
                .filter(f -> f.getUser().getUsername().equals(authentication.getName()))
                .collect(Collectors.toList());

        List<Form16ParseResponse> responses = form16DataList.stream()
                .map(this::mapToParseResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    /**
     * Get parsing logs
     */
    @GetMapping("/{form16Id}/logs")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Map<String, String>>> getParsingLogs(
            @PathVariable Long form16Id,
            Authentication authentication) {

        log.info("Get parsing logs request. ID: {}", form16Id);

        Form16Data form16Data = form16DataRepository.findById(form16Id)
                .orElseThrow(() -> new ResourceNotFoundException("Form16Data", "id", form16Id));

        Map<String, String> logs = new HashMap<>();
        logs.put("parsingLogs", form16Data.getParsingLogs());
        logs.put("parsingErrors", form16Data.getParsingErrors());
        logs.put("parsingWarnings", form16Data.getParsingWarnings());
        logs.put("parsingStatus", form16Data.getParsingStatus());
        logs.put("parsingMethod", form16Data.getParsingMethod());

        return ResponseEntity.ok(BaseResponse.success(logs));
    }

    /**
     * Re-parse Form16
     */
    @PostMapping("/{form16Id}/reparse")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Form16ParseResponse>> reparseForm16(
            @PathVariable Long form16Id,
            Authentication authentication) {

        log.info("Re-parse Form16 request. ID: {}", form16Id);

        try {
            Form16Data form16Data = form16ParsingService.reparseForm16(form16Id, authentication.getName());
            Form16ParseResponse response = mapToParseResponse(form16Data);

            return ResponseEntity.ok(BaseResponse.success(response, "Form16 re-parsed successfully"));

        } catch (Exception e) {
            log.error("Form16 re-parsing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Form16 re-parsing failed", e);
        }
    }

    /**
     * Verify Form16 data
     */
    @PostMapping("/{form16Id}/verify")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> verifyForm16(
            @PathVariable Long form16Id,
            Authentication authentication) {

        log.info("Verify Form16 request. ID: {}", form16Id);

        try {
            form16ParsingService.verifyForm16Data(form16Id, authentication.getName());
            return ResponseEntity.ok(BaseResponse.success("Form16 data verified successfully"));

        } catch (Exception e) {
            log.error("Form16 verification failed: {}", e.getMessage(), e);
            throw new RuntimeException("Form16 verification failed", e);
        }
    }

    /**
     * Map Form16Data to ParseResponse
     */
    private Form16ParseResponse mapToParseResponse(Form16Data data) {
        return Form16ParseResponse.builder()
                .form16Id(data.getId())
                .documentId(data.getDocument().getId())
                .parsingStatus(data.getParsingStatus())
                .parsingMethod(data.getParsingMethod())
                .confidenceScore(data.getConfidenceScore())
                .fieldsExtracted(data.getFieldsExtracted())
                .fieldsFailed(data.getFieldsFailed())
                .parsedAt(data.getParsedAt())
                .employeeName(data.getEmployeeName())
                .employeePan(data.getEmployeePan())
                .assessmentYear(data.getAssessmentYear())
                .grossSalary(data.getGrossSalary())
                .totalDeductions(data.getTotalDeductionsChapterVia())
                .taxableSalary(data.getTaxableSalary())
                .tdsDeducted(data.getTdsDeductedYearly())
                .message(getParsingMessage(data))
                .build();
    }

    /**
     * Map Form16Data to DetailResponse
     */
    private Form16DetailResponse mapToDetailResponse(Form16Data data) {
        // Build deductions map
        Map<String, BigDecimal> deductions = new HashMap<>();
        if (data.getDeduction80c() != null) deductions.put("80C", data.getDeduction80c());
        if (data.getDeduction80ccd1b() != null) deductions.put("80CCD(1B)", data.getDeduction80ccd1b());
        if (data.getDeduction80d() != null) deductions.put("80D", data.getDeduction80d());
        if (data.getDeduction80e() != null) deductions.put("80E", data.getDeduction80e());
        if (data.getDeduction80g() != null) deductions.put("80G", data.getDeduction80g());

        // Build quarterly TDS map
        Map<Integer, BigDecimal> tdsQuarterly = new HashMap<>();
        if (data.getTdsQuarter1() != null) tdsQuarterly.put(1, data.getTdsQuarter1());
        if (data.getTdsQuarter2() != null) tdsQuarterly.put(2, data.getTdsQuarter2());
        if (data.getTdsQuarter3() != null) tdsQuarterly.put(3, data.getTdsQuarter3());
        if (data.getTdsQuarter4() != null) tdsQuarterly.put(4, data.getTdsQuarter4());

        return Form16DetailResponse.builder()
                .id(data.getId())
                .documentId(data.getDocument().getId())
                .employerTan(data.getEmployerTan())
                .employerName(data.getEmployerName())
                .employerPan(data.getEmployerPan())
                .employeePan(data.getEmployeePan())
                .employeeName(data.getEmployeeName())
                .assessmentYear(data.getAssessmentYear())
                .financialYear(data.getFinancialYear())
                .grossSalary(data.getGrossSalary())
                .standardDeduction(data.getStandardDeduction())
                .professionalTax(data.getProfessionalTax())
                .exemption10Hra(data.getExemption10Hra())
                .exemption10Lta(data.getExemption10Lta())
                .totalExemptions10(data.getTotalExemptions10())
                .deductionsChapterVia(deductions)
                .totalDeductionsChapterVia(data.getTotalDeductionsChapterVia())
                .taxableSalary(data.getTaxableSalary())
                .taxOnTotalIncome(data.getTaxOnTotalIncome())
                .surcharge(data.getSurcharge())
                .healthEducationCess(data.getHealthEducationCess())
                .totalTaxPayable(data.getTotalTaxPayable())
                .tdsDeductedYearly(data.getTdsDeductedYearly())
                .tdsQuarterly(tdsQuarterly)
                .parsingStatus(data.getParsingStatus())
                .parsingMethod(data.getParsingMethod())
                .confidenceScore(data.getConfidenceScore())
                .fieldsExtracted(data.getFieldsExtracted())
                .fieldsFailed(data.getFieldsFailed())
                .isVerified(data.getIsVerified())
                .parsedAt(data.getParsedAt())
                .createdDate(data.getCreatedDate())
                .build();
    }

    /**
     * Get parsing message
     */
    private String getParsingMessage(Form16Data data) {
        if ("SUCCESS".equals(data.getParsingStatus())) {
            return String.format("Parsing successful! %d/%d fields extracted (%.0f%% confidence)",
                    data.getFieldsExtracted(),
                    data.getFieldsExtracted() + data.getFieldsFailed(),
                    data.getConfidenceScore().doubleValue() * 100);
        } else if ("PARTIAL".equals(data.getParsingStatus())) {
            return String.format("Partial parsing: %d/%d fields extracted. Please verify data.",
                    data.getFieldsExtracted(),
                    data.getFieldsExtracted() + data.getFieldsFailed());
        } else {
            return "Parsing failed. Check logs for details.";
        }
    }
}

