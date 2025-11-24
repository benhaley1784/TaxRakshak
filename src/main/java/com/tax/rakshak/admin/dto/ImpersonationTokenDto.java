package com.tax.rakshak.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for user impersonation token
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpersonationTokenDto {

    private String impersonationToken;
    private Long targetUserId;
    private String targetUserEmail;
    private Long adminUserId;
    private String adminUserEmail;
    private LocalDateTime expiresAt;
    private String message;
}

