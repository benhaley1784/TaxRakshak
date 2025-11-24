package com.tax.rakshak.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for SMS/Email parse request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParseRequest {
    private String content;
    private String source;
}

