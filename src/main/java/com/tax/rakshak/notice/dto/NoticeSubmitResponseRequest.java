package com.tax.rakshak.notice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for submitting user response to notice
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeSubmitResponseRequest {

    @NotBlank(message = "User response is required")
    private String userResponse;

    private String acknowledgementNumber;
}

