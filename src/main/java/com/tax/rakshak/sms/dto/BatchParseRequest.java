package com.tax.rakshak.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for batch SMS/Email parse request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchParseRequest {
    private List<String> messages;
    private String source;
}

