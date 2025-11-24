package com.tax.rakshak.salary;

import com.tax.rakshak.salary.dto.HraCalculationInput;
import com.tax.rakshak.salary.dto.HraCalculationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for HRA exemption calculation as per Section 10(13A)
 * 
 * HRA exemption is the MINIMUM of:
 * 1. Actual HRA received
 * 2. Rent paid minus 10% of basic salary
 * 3. 50% of basic salary (metro) or 40% (non-metro)
 */
@Slf4j
@Service
public class HraCalculationService {

    /**
     * Calculate HRA exemption
     */
    public HraCalculationResult calculateHraExemption(HraCalculationInput input) {
        log.info("Calculating HRA exemption for city type: {}", input.getCityType());

        List<String> calculationSteps = new ArrayList<>();

        // Step 1: Get basic salary (+ DA if applicable)
        BigDecimal basicSalary = input.getBasicSalary();
        if (input.getDearnessAllowance() != null) {
            basicSalary = basicSalary.add(input.getDearnessAllowance());
            calculationSteps.add(String.format(
                    "Basic Salary + DA = ₹%s + ₹%s = ₹%s",
                    formatAmount(input.getBasicSalary()),
                    formatAmount(input.getDearnessAllowance()),
                    formatAmount(basicSalary)
            ));
        }

        // Step 2: Calculate three conditions
        
        // Condition 1: Actual HRA received
        BigDecimal actualHraReceived = input.getHraReceived();
        calculationSteps.add(String.format(
                "Condition 1 - Actual HRA received: ₹%s",
                formatAmount(actualHraReceived)
        ));

        // Condition 2: Rent paid minus 10% of basic salary
        BigDecimal tenPercentOfBasic = basicSalary
                .multiply(new BigDecimal("10"))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        
        BigDecimal rentPaidMinus10Percent = input.getRentPaid()
                .subtract(tenPercentOfBasic)
                .max(BigDecimal.ZERO);
        
        calculationSteps.add(String.format(
                "Condition 2 - Rent paid minus 10%% of basic: ₹%s - ₹%s (10%% of ₹%s) = ₹%s",
                formatAmount(input.getRentPaid()),
                formatAmount(tenPercentOfBasic),
                formatAmount(basicSalary),
                formatAmount(rentPaidMinus10Percent)
        ));

        // Condition 3: Percentage of basic salary (50% metro, 40% non-metro)
        int hraPercentage = input.getCityType().getHraPercentage();
        BigDecimal percentageOfBasic = basicSalary
                .multiply(new BigDecimal(hraPercentage))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        
        calculationSteps.add(String.format(
                "Condition 3 - %d%% of basic salary (%s): %d%% of ₹%s = ₹%s",
                hraPercentage,
                input.getCityType().getDescription().split(" - ")[0],
                hraPercentage,
                formatAmount(basicSalary),
                formatAmount(percentageOfBasic)
        ));

        // Step 3: Exempt HRA is the MINIMUM of the three conditions
        BigDecimal exemptHra = actualHraReceived
                .min(rentPaidMinus10Percent)
                .min(percentageOfBasic);

        calculationSteps.add(String.format(
                "Exempt HRA = Minimum of (₹%s, ₹%s, ₹%s) = ₹%s",
                formatAmount(actualHraReceived),
                formatAmount(rentPaidMinus10Percent),
                formatAmount(percentageOfBasic),
                formatAmount(exemptHra)
        ));

        // Step 4: Taxable HRA
        BigDecimal taxableHra = input.getHraReceived().subtract(exemptHra);

        calculationSteps.add(String.format(
                "Taxable HRA = ₹%s - ₹%s = ₹%s",
                formatAmount(input.getHraReceived()),
                formatAmount(exemptHra),
                formatAmount(taxableHra)
        ));

        // Generate explanation
        String explanation = generateExplanation(input, exemptHra, actualHraReceived, 
                rentPaidMinus10Percent, percentageOfBasic);

        HraCalculationResult result = HraCalculationResult.builder()
                .hraReceived(input.getHraReceived())
                .exemptHra(exemptHra)
                .taxableHra(taxableHra)
                .actualHraReceived(actualHraReceived)
                .rentPaidMinus10Percent(rentPaidMinus10Percent)
                .percentageOfBasic(percentageOfBasic)
                .cityType(input.getCityType().getDescription())
                .explanation(explanation)
                .calculationSteps(calculationSteps)
                .build();

        log.info("HRA calculation complete. Exempt: ₹{}, Taxable: ₹{}", exemptHra, taxableHra);

        return result;
    }

    /**
     * Generate explanation for HRA exemption
     */
    private String generateExplanation(HraCalculationInput input, BigDecimal exemptHra,
                                       BigDecimal condition1, BigDecimal condition2, 
                                       BigDecimal condition3) {
        StringBuilder sb = new StringBuilder();

        sb.append("HRA Exemption Calculation (Section 10(13A)):\n\n");
        sb.append("As per Income Tax rules, HRA exemption is the MINIMUM of:\n");
        sb.append(String.format("1. Actual HRA received: ₹%s\n", formatAmount(condition1)));
        sb.append(String.format("2. Rent paid minus 10%% of basic: ₹%s\n", formatAmount(condition2)));
        sb.append(String.format("3. %d%% of basic salary: ₹%s\n\n", 
                input.getCityType().getHraPercentage(), formatAmount(condition3)));

        // Identify limiting factor
        if (exemptHra.compareTo(condition1) == 0 && exemptHra.compareTo(condition2) < 0) {
            sb.append("💡 Limiting factor: Your HRA exemption is limited by the actual HRA received.\n");
        } else if (exemptHra.compareTo(condition2) == 0 && exemptHra.compareTo(condition1) < 0) {
            sb.append("💡 Limiting factor: Your rent payment (after 10% reduction) is the limiting factor.\n");
            sb.append("Tip: Increase your rent payment to claim more HRA exemption.\n");
        } else if (exemptHra.compareTo(condition3) == 0) {
            sb.append(String.format("💡 Limiting factor: Your exemption is capped at %d%% of basic salary (%s).\n",
                    input.getCityType().getHraPercentage(),
                    input.getCityType() == HraCalculationInput.CityType.METRO ? "Metro" : "Non-Metro"));
        }

        sb.append(String.format("\n✅ Final Result: ₹%s is exempt, ₹%s is taxable.",
                formatAmount(exemptHra),
                formatAmount(input.getHraReceived().subtract(exemptHra))));

        return sb.toString();
    }

    /**
     * Validate HRA input
     */
    public void validateHraInput(HraCalculationInput input) {
        if (input.getRentPaid().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("No HRA exemption allowed when rent paid is zero");
        }

        if (input.getHraReceived().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("No HRA exemption when HRA received is zero");
        }

        // Warning: Rent should be at least 10% of basic to claim exemption
        BigDecimal tenPercentOfBasic = input.getBasicSalary()
                .multiply(new BigDecimal("10"))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        if (input.getRentPaid().compareTo(tenPercentOfBasic) <= 0) {
            log.warn("Rent paid (₹{}) is not more than 10% of basic (₹{}). HRA exemption will be zero.",
                    input.getRentPaid(), tenPercentOfBasic);
        }
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

