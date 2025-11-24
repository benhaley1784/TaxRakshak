package com.tax.rakshak.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for batch parse response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchParseResponse {
    private List<BankTransaction> transactions;
    private int totalParsed;
    private int taxSavingCount;
}

