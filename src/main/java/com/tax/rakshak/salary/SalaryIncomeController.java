package com.tax.rakshak.salary;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.salary.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for salary income calculations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/salary")
@RequiredArgsConstructor
public class SalaryIncomeController {

    private final SalaryIncomeService salaryIncomeService;
    private final HraCalculationService hraCalculationService;
    private final Section10AllowancesService section10AllowancesService;

    /**
     * Calculate complete salary income
     * POST /api/v1/salary/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<SalaryIncomeResult>> calculateSalaryIncome(
            @Valid @RequestBody SalaryIncomeInput input) {

        log.info("Salary income calculation request for FY: {}", input.getFinancialYear());

        SalaryIncomeResult result = salaryIncomeService.calculateSalaryIncome(input);

        String message = String.format(
                "Salary income calculated. Net taxable: ₹%,d (saved ₹%,d through exemptions)",
                result.getNetTaxableSalary().longValue(),
                result.getTotalExemptions().add(result.getStandardDeduction()).longValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }

    /**
     * Calculate HRA exemption only
     * POST /api/v1/salary/hra-exemption
     */
    @PostMapping("/hra-exemption")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<HraCalculationResult>> calculateHraExemption(
            @Valid @RequestBody HraCalculationInput input) {

        log.info("HRA exemption calculation request for city type: {}", input.getCityType());

        // Validate input
        hraCalculationService.validateHraInput(input);

        HraCalculationResult result = hraCalculationService.calculateHraExemption(input);

        String message = String.format(
                "HRA exemption: ₹%,d (%.1f%% of HRA received)",
                result.getExemptHra().longValue(),
                result.getExemptionPercentage().doubleValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }

    /**
     * Calculate Section 10 allowances
     * POST /api/v1/salary/allowances
     */
    @PostMapping("/allowances")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Section10AllowancesResult>> calculateAllowances(
            @Valid @RequestBody Section10AllowancesInput input) {

        log.info("Section 10 allowances calculation request");

        Section10AllowancesResult result = section10AllowancesService.calculateAllowances(input);

        String message = String.format(
                "Section 10 allowances calculated. Total exempt: ₹%,d (%.1f%% of received)",
                result.getTotalExempt().longValue(),
                result.getExemptionPercentage().doubleValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }
}

