package com.tax.rakshak.salary.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Input for HRA exemption calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HraCalculationInput {

    @NotNull(message = "Basic salary is required")
    @Min(value = 0, message = "Basic salary must be positive")
    private BigDecimal basicSalary;

    @NotNull(message = "HRA received is required")
    @Min(value = 0, message = "HRA received must be positive")
    private BigDecimal hraReceived;

    @NotNull(message = "Rent paid is required")
    @Min(value = 0, message = "Rent paid must be positive")
    private BigDecimal rentPaid;

    @NotNull(message = "City type is required")
    private CityType cityType;

    /**
     * Dearness Allowance (optional, used for government employees)
     */
    private BigDecimal dearnessAllowance;

    /**
     * City type for HRA calculation
     */
    public enum CityType {
        METRO("Metro City - Mumbai, Delhi, Kolkata, Chennai"),
        NON_METRO("Non-Metro City");

        private final String description;

        CityType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public int getHraPercentage() {
            return this == METRO ? 50 : 40;
        }
    }
}

