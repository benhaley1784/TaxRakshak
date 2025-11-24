package com.tax.rakshak.form16.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Form16 parsing response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Form16ParseResponse {
    
    private Long form16Id;
    private Long documentId;
    private String parsingStatus;
    private String parsingMethod;
    private BigDecimal confidenceScore;
    private Integer fieldsExtracted;
    private Integer fieldsFailed;
    private LocalDateTime parsedAt;
    private String message;
    
    // Quick summary
    private String employeeName;
    private String employeePan;
    private String assessmentYear;
    private BigDecimal grossSalary;
    private BigDecimal totalDeductions;
    private BigDecimal taxableSalary;
    private BigDecimal tdsDeducted;
}

