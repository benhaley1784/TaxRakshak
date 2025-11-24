package com.tax.rakshak.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin actions (block, unblock, etc.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminActionRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
    
    private Integer durationDays; // For temporary blocks
}

