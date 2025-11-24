package com.tax.rakshak.payslip;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.payslip.dto.PayslipDetailResponse;
import com.tax.rakshak.payslip.dto.PayslipParseResponse;
import com.tax.rakshak.payslip.dto.YearlySalarySummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for Payslip parsing operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payslip")
@RequiredArgsConstructor
public class PayslipController {

    private final PayslipParsingService payslipParsingService;
    private final MonthlySalarySlipRepository salarySlipRepository;
    private final DocumentRepository documentRepository;
    private final ObjectMapper objectMapper;

    /**
     * Parse Payslip from uploaded document
     */
    @PostMapping("/parse/{documentId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<List<PayslipParseResponse>>> parsePayslip(
            @PathVariable Long documentId,
            Authentication authentication) {

        log.info("Payslip parse request for document ID: {}", documentId);

        try {
            Document document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

            List<MonthlySalarySlip> salarySlips = payslipParsingService.parsePayslip(document, authentication.getName());

            List<PayslipParseResponse> responses = salarySlips.stream()
                    .map(this::mapToParseResponse)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(BaseResponse.success(responses, "Payslip parsing completed"));

        } catch (Exception e) {
            log.error("Payslip parsing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Payslip parsing failed", e);
        }
    }

    /**
     * Get parsed Payslip details
     */
    @GetMapping("/{salarySlipId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<PayslipDetailResponse>> getPayslipDetails(
            @PathVariable Long salarySlipId,
            Authentication authentication) {

        log.info("Get Payslip details request. ID: {}", salarySlipId);

        MonthlySalarySlip salarySlip = salarySlipRepository.findById(salarySlipId)
                .orElseThrow(() -> new ResourceNotFoundException("MonthlySalarySlip", "id", salarySlipId));

        PayslipDetailResponse response = mapToDetailResponse(salarySlip);

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    /**
     * Get all Payslips for user
     */
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<List<PayslipParseResponse>>> getUserPayslips(
            Authentication authentication) {

        log.info("Get user Payslips request. User: {}", authentication.getName());

        List<MonthlySalarySlip> salarySlips = salarySlipRepository.findAll().stream()
                .filter(s -> s.getUser().getUsername().equals(authentication.getName()))
                .collect(Collectors.toList());

        List<PayslipParseResponse> responses = salarySlips.stream()
                .map(this::mapToParseResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    /**
     * Get Payslips for specific year
     */
    @GetMapping("/user/year/{year}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<List<PayslipParseResponse>>> getUserPayslipsByYear(
            @PathVariable Integer year,
            Authentication authentication) {

        log.info("Get user Payslips for year {}. User: {}", year, authentication.getName());

        List<MonthlySalarySlip> salarySlips = salarySlipRepository.findAll().stream()
                .filter(s -> s.getUser().getUsername().equals(authentication.getName()) && year.equals(s.getYear()))
                .collect(Collectors.toList());

        List<PayslipParseResponse> responses = salarySlips.stream()
                .map(this::mapToParseResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    /**
     * Get yearly salary summary
     */
    @GetMapping("/user/year/{year}/summary")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<YearlySalarySummary>> getYearlySummary(
            @PathVariable Integer year,
            Authentication authentication) {

        log.info("Get yearly summary for year {}. User: {}", year, authentication.getName());

        List<MonthlySalarySlip> salarySlips = salarySlipRepository.findAll().stream()
                .filter(s -> s.getUser().getUsername().equals(authentication.getName()) &&
                        year.equals(s.getYear()) &&
                        "SUCCESS".equals(s.getParsingStatus()))
                .collect(Collectors.toList());

        YearlySalarySummary summary = calculateYearlySummary(salarySlips, year);

        return ResponseEntity.ok(BaseResponse.success(summary));
    }

    /**
     * Get parsing logs
     */
    @GetMapping("/{salarySlipId}/logs")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Map<String, String>>> getParsingLogs(
            @PathVariable Long salarySlipId,
            Authentication authentication) {

        log.info("Get parsing logs request. ID: {}", salarySlipId);

        MonthlySalarySlip salarySlip = salarySlipRepository.findById(salarySlipId)
                .orElseThrow(() -> new ResourceNotFoundException("MonthlySalarySlip", "id", salarySlipId));

        Map<String, String> logs = new HashMap<>();
        logs.put("parsingLogs", salarySlip.getParsingLogs());
        logs.put("parsingErrors", salarySlip.getParsingErrors());
        logs.put("parsingWarnings", salarySlip.getParsingWarnings());
        logs.put("parsingStatus", salarySlip.getParsingStatus());
        logs.put("parsingMethod", salarySlip.getParsingMethod());
        logs.put("fieldConfidenceScores", salarySlip.getFieldConfidenceScores());

        return ResponseEntity.ok(BaseResponse.success(logs));
    }

    /**
     * Re-parse Payslip
     */
    @PostMapping("/{salarySlipId}/reparse")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<PayslipParseResponse>> reparsePayslip(
            @PathVariable Long salarySlipId,
            Authentication authentication) {

        log.info("Re-parse Payslip request. ID: {}", salarySlipId);

        try {
            MonthlySalarySlip salarySlip = payslipParsingService.reparsePayslip(salarySlipId, authentication.getName());
            PayslipParseResponse response = mapToParseResponse(salarySlip);

            return ResponseEntity.ok(BaseResponse.success(response, "Payslip re-parsed successfully"));

        } catch (Exception e) {
            log.error("Payslip re-parsing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Payslip re-parsing failed", e);
        }
    }

    /**
     * Verify Payslip data
     */
    @PostMapping("/{salarySlipId}/verify")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> verifyPayslip(
            @PathVariable Long salarySlipId,
            Authentication authentication) {

        log.info("Verify Payslip request. ID: {}", salarySlipId);

        try {
            payslipParsingService.verifyPayslipData(salarySlipId, authentication.getName());
            return ResponseEntity.ok(BaseResponse.success("Payslip data verified successfully"));

        } catch (Exception e) {
            log.error("Payslip verification failed: {}", e.getMessage(), e);
            throw new RuntimeException("Payslip verification failed", e);
        }
    }

    /**
     * Map MonthlySalarySlip to ParseResponse
     */
    private PayslipParseResponse mapToParseResponse(MonthlySalarySlip slip) {
        Map<String, Double> confidenceScores = null;
        try {
            if (slip.getFieldConfidenceScores() != null) {
                confidenceScores = objectMapper.readValue(slip.getFieldConfidenceScores(), Map.class);
            }
        } catch (Exception e) {
            log.warn("Failed to deserialize field confidence scores", e);
        }

        return PayslipParseResponse.builder()
                .salarySlipId(slip.getId())
                .documentId(slip.getDocument().getId())
                .month(slip.getMonth())
                .year(slip.getYear())
                .monthYearString(slip.getMonthYearString())
                .employeeId(slip.getEmployeeId())
                .employeeName(slip.getEmployeeName())
                .companyName(slip.getCompanyName())
                .companyTemplate(slip.getCompanyTemplate() != null ? slip.getCompanyTemplate().name() : null)
                .basicSalary(slip.getBasicSalary())
                .hra(slip.getHra())
                .specialAllowance(slip.getSpecialAllowance())
                .grossEarnings(slip.getGrossEarnings())
                .epfEmployee(slip.getEpfEmployee())
                .professionalTax(slip.getProfessionalTax())
                .tds(slip.getTds())
                .totalDeductions(slip.getTotalDeductions())
                .netPay(slip.getNetPay())
                .parsingStatus(slip.getParsingStatus())
                .parsingMethod(slip.getParsingMethod())
                .overallConfidence(slip.getOverallConfidence())
                .fieldsExtracted(slip.getFieldsExtracted())
                .fieldsFailed(slip.getFieldsFailed())
                .parsedAt(slip.getParsedAt())
                .message(getParsingMessage(slip))
                .fieldConfidenceScores(confidenceScores)
                .build();
    }

    /**
     * Map MonthlySalarySlip to DetailResponse
     */
    private PayslipDetailResponse mapToDetailResponse(MonthlySalarySlip slip) {
        Map<String, Double> confidenceScores = null;
        try {
            if (slip.getFieldConfidenceScores() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Double> scores = objectMapper.readValue(slip.getFieldConfidenceScores(), Map.class);
                confidenceScores = scores;
            }
        } catch (Exception e) {
            log.warn("Failed to deserialize field confidence scores", e);
        }

        return PayslipDetailResponse.builder()
                .id(slip.getId())
                .documentId(slip.getDocument().getId())
                .month(slip.getMonth())
                .year(slip.getYear())
                .monthYearString(slip.getMonthYearString())
                .payPeriodStart(slip.getPayPeriodStart())
                .payPeriodEnd(slip.getPayPeriodEnd())
                .paymentDate(slip.getPaymentDate())
                .employeeId(slip.getEmployeeId())
                .employeeName(slip.getEmployeeName())
                .employeePan(slip.getEmployeePan())
                .designation(slip.getDesignation())
                .department(slip.getDepartment())
                .uan(slip.getUan())
                .companyName(slip.getCompanyName())
                .companyTemplate(slip.getCompanyTemplate() != null ? slip.getCompanyTemplate().name() : null)
                .basicSalary(slip.getBasicSalary())
                .hra(slip.getHra())
                .specialAllowance(slip.getSpecialAllowance())
                .conveyanceAllowance(slip.getConveyanceAllowance())
                .medicalAllowance(slip.getMedicalAllowance())
                .lta(slip.getLta())
                .otherAllowances(slip.getOtherAllowances())
                .bonus(slip.getBonus())
                .performanceBonus(slip.getPerformanceBonus())
                .overtime(slip.getOvertime())
                .arrears(slip.getArrears())
                .reimbursements(slip.getReimbursements())
                .grossEarnings(slip.getGrossEarnings())
                .epfEmployee(slip.getEpfEmployee())
                .epfEmployer(slip.getEpfEmployer())
                .eps(slip.getEps())
                .professionalTax(slip.getProfessionalTax())
                .tds(slip.getTds())
                .esi(slip.getEsi())
                .insurance(slip.getInsurance())
                .loanRecovery(slip.getLoanRecovery())
                .otherDeductions(slip.getOtherDeductions())
                .totalDeductions(slip.getTotalDeductions())
                .netPay(slip.getNetPay())
                .netPayWords(slip.getNetPayWords())
                .ytdGross(slip.getYtdGross())
                .ytdDeductions(slip.getYtdDeductions())
                .ytdNetPay(slip.getYtdNetPay())
                .ytdTds(slip.getYtdTds())
                .totalWorkingDays(slip.getTotalWorkingDays())
                .daysWorked(slip.getDaysWorked())
                .leaveDays(slip.getLeaveDays())
                .lopDays(slip.getLopDays())
                .parsingStatus(slip.getParsingStatus())
                .parsingMethod(slip.getParsingMethod())
                .overallConfidence(slip.getOverallConfidence())
                .fieldConfidenceScores(confidenceScores)
                .fieldsExtracted(slip.getFieldsExtracted())
                .fieldsFailed(slip.getFieldsFailed())
                .isVerified(slip.getIsVerified())
                .parsedAt(slip.getParsedAt())
                .createdDate(slip.getCreatedDate())
                .build();
    }

    /**
     * Calculate yearly summary
     */
    private YearlySalarySummary calculateYearlySummary(List<MonthlySalarySlip> slips, Integer year) {
        List<Integer> months = slips.stream().map(MonthlySalarySlip::getMonth).collect(Collectors.toList());

        BigDecimal totalGross = slips.stream()
                .map(MonthlySalarySlip::getGrossEarnings)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBasic = slips.stream()
                .map(MonthlySalarySlip::getBasicSalary)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalHra = slips.stream()
                .map(MonthlySalarySlip::getHra)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDeductions = slips.stream()
                .map(MonthlySalarySlip::getTotalDeductions)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalNet = slips.stream()
                .map(MonthlySalarySlip::getNetPay)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTds = slips.stream()
                .map(MonthlySalarySlip::getTds)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalMonths = slips.size();
        BigDecimal avgGross = totalMonths > 0 ?
                totalGross.divide(BigDecimal.valueOf(totalMonths), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal avgNet = totalMonths > 0 ?
                totalNet.divide(BigDecimal.valueOf(totalMonths), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        return YearlySalarySummary.builder()
                .year(year)
                .totalMonths(totalMonths)
                .monthsAvailable(months)
                .totalGrossEarnings(totalGross)
                .totalBasicSalary(totalBasic)
                .totalHra(totalHra)
                .totalTds(totalTds)
                .totalDeductions(totalDeductions)
                .totalNetPay(totalNet)
                .avgMonthlyGross(avgGross)
                .avgMonthlyNet(avgNet)
                .successfulMonths((int) slips.stream().filter(s -> "SUCCESS".equals(s.getParsingStatus())).count())
                .partialMonths((int) slips.stream().filter(s -> "PARTIAL".equals(s.getParsingStatus())).count())
                .failedMonths((int) slips.stream().filter(s -> "FAILED".equals(s.getParsingStatus())).count())
                .build();
    }

    /**
     * Get parsing message
     */
    private String getParsingMessage(MonthlySalarySlip slip) {
        if ("SUCCESS".equals(slip.getParsingStatus())) {
            return String.format("Parsing successful! %d/%d fields extracted (%.0f%% confidence)",
                    slip.getFieldsExtracted(),
                    slip.getFieldsExtracted() + slip.getFieldsFailed(),
                    slip.getOverallConfidence().doubleValue() * 100);
        } else if ("PARTIAL".equals(slip.getParsingStatus())) {
            return String.format("Partial parsing: %d/%d fields extracted. Please verify data.",
                    slip.getFieldsExtracted(),
                    slip.getFieldsExtracted() + slip.getFieldsFailed());
        } else {
            return "Parsing failed. Check logs for details.";
        }
    }
}

