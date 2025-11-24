package com.tax.rakshak.auth.dto;

import com.tax.rakshak.validation.ValidPhoneIndian;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for phone-based login
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneLoginRequest {

    @ValidPhoneIndian(message = "Invalid Indian mobile number")
    private String phoneNumber;

    private String password;
}

