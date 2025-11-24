package com.tax.rakshak.admin.dto;

import com.tax.rakshak.user.User;
import com.tax.rakshak.user.User.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for user summary in admin dashboard
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {

    private Long id;
    private String phone;
    private String email;
    private Set<User.Role> roles;
    private UserStatus status;
    
    // Activity metrics
    private Integer documentsUploaded;
    private Integer noticesProcessed;
    private Integer itrsFiled;
    
    // Dates
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime blockedAt;
    private String blockedReason;
    
    // Flags
    private Boolean isBlocked;
    private Boolean isPremium;
    
    public static UserSummaryDto fromUser(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .email(user.getEmail())
                .roles(user.getRoles())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .blockedAt(user.getBlockedUntil())
                .isBlocked(user.getStatus() == UserStatus.BLOCKED)
                .build();
    }
}

