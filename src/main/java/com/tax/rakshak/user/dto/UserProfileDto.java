package com.tax.rakshak.user.dto;

import com.tax.rakshak.validation.ValidAadhar;
import com.tax.rakshak.validation.ValidGSTIN;
import com.tax.rakshak.validation.ValidPAN;
import com.tax.rakshak.validation.ValidPhoneIndian;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO demonstrating usage of custom Indian validators
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @ValidPhoneIndian(message = "Invalid Indian mobile number")
    private String mobileNumber;

    @ValidPAN(message = "Invalid PAN number")
    private String panNumber;

    @ValidAadhar(allowNull = true, message = "Invalid Aadhaar number")
    private String aadharNumber;

    @ValidGSTIN(allowNull = true, message = "Invalid GSTIN")
    private String gstin;

    private String address;
}

