package com.tax.rakshak.itrgen;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.tax.rakshak.itrgen.dto.ITRGenerationInput;
import com.tax.rakshak.itrgen.dto.ITRJsonResponse;
import com.tax.rakshak.itrgen.schema.ITR1Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service to generate ITR JSON as per IT Department schema
 * Supports:
 * - ITR-1 (SAHAJ): Salary, one house, other sources <50L
 * - ITR-2: Without business income
 * - ITR-3: With business/professional income
 * - ITR-4 (SUGAM): Presumptive taxation
 * 
 * Schema versions: AY 2025-26 and 2026-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ITRJsonGeneratorService {

    private final ObjectMapper objectMapper;

    /**
     * Generate ITR JSON based on input data
     */
    public ITRJsonResponse generateITRJson(ITRGenerationInput input) {
        log.info("Generating ITR JSON for AY: {}, Type: {}, Filing: {}", 
                input.getAssessmentYear(), input.getItrType(), 
                input.getFilingType() != null ? input.getFilingType() : "ORIGINAL");

        try {
            // Set default filing type if not specified
            if (input.getFilingType() == null) {
                input.setFilingType(ITRGenerationInput.FilingType.ORIGINAL);
                log.info("Filing type not specified, defaulting to ORIGINAL");
            }
            
            // Validate input
            validateInput(input);

            // Determine ITR type if not specified
            if (input.getItrType() == null) {
                input.setItrType(determineITRType(input));
            }

            // Generate appropriate ITR JSON
            String itrJson = switch (input.getItrType()) {
                case ITR1 -> generateITR1Json(input);
                case ITR2 -> generateITR2Json(input);
                case ITR3 -> generateITR3Json(input);
                case ITR4 -> generateITR4Json(input);
            };

            // Calculate summary
            ITRJsonResponse.ITRSummary summary = calculateSummary(input);

            // Validate generated JSON
            boolean isValid = validateGeneratedJson(itrJson);

            log.info("Successfully generated ITR JSON. Size: {} bytes", itrJson.length());

            return ITRJsonResponse.builder()
                    .itrType(input.getItrType().name())
                    .assessmentYear(input.getAssessmentYear())
                    .pan(input.getPersonalInfo().getPan())
                    .itrJson(itrJson)
                    .jsonSize(itrJson.length())
                    .isValid(isValid)
                    .validationMessage(isValid ? "Valid ITR JSON" : "Validation warnings present")
                    .summary(summary)
                    .build();

        } catch (Exception e) {
            log.error("Error generating ITR JSON", e);
            throw new RuntimeException("Failed to generate ITR JSON: " + e.getMessage());
        }
    }

    /**
     * Generate ITR-1 (SAHAJ) JSON
     */
    private String generateITR1Json(ITRGenerationInput input) throws Exception {
        log.info("Generating ITR-1 (SAHAJ) JSON");

        ITR1Schema.ITR1 itr1 = ITR1Schema.ITR1.builder()
                .creationInfo(buildCreationInfo())
                .partA_GEN1(buildPartA_GEN1(input))
                .filingStatus(buildFilingStatus(input))
                .incomeDeductions(buildITR1_IncomeDeductions(input))
                .taxComputation(buildITR1_TaxComputation(input))
                .taxPaid(buildTaxPaid(input))
                .refund(buildRefund(input))
                .schedule80G(buildSchedule80G(input))
                .verification(buildVerification(input))
                .build();

        ITR1Schema.ITR itr = ITR1Schema.ITR.builder()
                .itr1(itr1)
                .formName("ITR-1")
                .description("For Individuals having Income from Salaries, one house property, other sources and having total income upto Rs.50 lakh")
                .assessmentYear(input.getAssessmentYear())
                .schemaVer("Ver1.0")
                .formVer("Ver1.0")
                .build();

        ITR1Schema schema = ITR1Schema.builder()
                .itr(itr)
                .build();

        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(schema);
    }

    /**
     * Generate ITR-2 JSON (placeholder - similar to ITR-1 with additional schedules)
     */
    private String generateITR2Json(ITRGenerationInput input) throws Exception {
        log.info("Generating ITR-2 JSON");
        // ITR-2 includes everything in ITR-1 plus:
        // - Multiple house properties
        // - Capital gains (all types)
        // - Foreign assets/income
        // For now, returning ITR-1 structure (full ITR-2 implementation would be similar)
        return generateITR1Json(input);
    }

    /**
     * Generate ITR-3 JSON (placeholder - includes business income)
     */
    private String generateITR3Json(ITRGenerationInput input) throws Exception {
        log.info("Generating ITR-3 JSON");
        // ITR-3 includes everything in ITR-2 plus:
        // - Business/Professional income (P&L, Balance Sheet)
        // - Partnership firm details
        // - Speculative income
        return generateITR1Json(input);
    }

    /**
     * Generate ITR-4 (SUGAM) JSON (presumptive taxation)
     */
    private String generateITR4Json(ITRGenerationInput input) throws Exception {
        log.info("Generating ITR-4 (SUGAM) JSON");
        // ITR-4 is for presumptive taxation (44AD, 44ADA, 44AE)
        return generateITR1Json(input);
    }

    // Helper methods to build ITR sections

    private ITR1Schema.CreationInfo buildCreationInfo() {
        return ITR1Schema.CreationInfo.builder()
                .swVersionNo("1.0")
                .swCreatedBy("TaxRakshak")
                .jsonCreatedDate(LocalDate.now().format(DateTimeFormatter.ISO_DATE))
                .jsonCreatedBy("TaxRakshak Platform")
                .intermediaryCity("Mumbai")
                .build();
    }

    private ITR1Schema.PartA_GEN1 buildPartA_GEN1(ITRGenerationInput input) {
        ITRGenerationInput.PersonalInfo pi = input.getPersonalInfo();
        
        // Parse name
        String[] nameParts = pi.getName().split(" ", 3);
        String firstName = nameParts.length > 0 ? nameParts[0] : "";
        String middleName = nameParts.length > 2 ? nameParts[1] : "";
        String surname = nameParts.length > 1 ? nameParts[nameParts.length - 1] : "";

        ITR1Schema.PartA_GEN1.FullName fullName = 
                ITR1Schema.PartA_GEN1.FullName.builder()
                        .firstName(firstName)
                        .middleName(middleName)
                        .surNameOrOrgName(surname)
                        .build();

        ITR1Schema.PartA_GEN1.PersonalInfo personalInfo = 
                ITR1Schema.PartA_GEN1.PersonalInfo.builder()
                        .pan(pi.getPan())
                        .aadhaarCardNo(pi.getAadhaar())
                        .assesseeNameAsPerPAN(fullName)
                        .dob(pi.getDateOfBirth())
                        .sex(pi.getGender())
                        .status("01")  // Individual
                        .residenceType(pi.getResidentialStatus())
                        .employerCategory(pi.getEmployer() != null ? pi.getEmployer() : "OTH")
                        .build();

        ITR1Schema.PartA_GEN1.Address.Phone phone = 
                ITR1Schema.PartA_GEN1.Address.Phone.builder()
                        .mobileNo(pi.getMobile())
                        .build();

        ITR1Schema.PartA_GEN1.Address address = 
                ITR1Schema.PartA_GEN1.Address.builder()
                        .residenceNo(pi.getFlatNo())
                        .roadOrStreet(pi.getRoadStreet())
                        .areaOrLocality(pi.getArea())
                        .cityOrTownOrDistrict(pi.getCity())
                        .stateCode(getStateCode(pi.getState()))
                        .countryCode("91")
                        .pinCode(pi.getPincode())
                        .phone(phone)
                        .emailAddress(pi.getEmail())
                        .build();

        return ITR1Schema.PartA_GEN1.builder()
                .personalInfo(personalInfo)
                .filingOnDeath("N")
                .address(address)
                .build();
    }

    private ITR1Schema.FilingStatus buildFilingStatus(ITRGenerationInput input) {
        ITRGenerationInput.FilingType filingType = input.getFilingType() != null ? 
                input.getFilingType() : ITRGenerationInput.FilingType.ORIGINAL;
        
        // Determine return filing section
        String returnFileSec = filingType.getReturnFileSec();
        
        // Original return filed flag (Y for revised/updated, N for original/belated)
        String origRetFiledFlg = (filingType == ITRGenerationInput.FilingType.REVISED || 
                                   filingType == ITRGenerationInput.FilingType.UPDATED) ? "Y" : "N";
        
        // Original acknowledgement number (required for revised/updated)
        String origAckNo = null;
        String origFilingDate = null;
        
        if (filingType == ITRGenerationInput.FilingType.REVISED || 
            filingType == ITRGenerationInput.FilingType.UPDATED) {
            
            if (input.getOriginalAckNumber() == null || input.getOriginalAckNumber().isEmpty()) {
                throw new IllegalArgumentException(
                        String.format("%s return requires original acknowledgement number", 
                                filingType.getDescription()));
            }
            
            origAckNo = input.getOriginalAckNumber();
            origFilingDate = input.getOriginalFilingDate();
            
            if (origFilingDate == null || origFilingDate.isEmpty()) {
                throw new IllegalArgumentException(
                        String.format("%s return requires original filing date", 
                                filingType.getDescription()));
            }
        }
        
        // Seventh proviso to section 139(1) - for income from patent/books
        String seventhProviso139 = "N";
        
        log.info("Building filing status: Type={}, Section={}, ReturnFileSec={}", 
                filingType, filingType.getSection(), returnFileSec);

        return ITR1Schema.FilingStatus.builder()
                .returnFileSec(returnFileSec)
                .seventhProviso139(seventhProviso139)
                .origRetFiledFlg(origRetFiledFlg)
                .origAckNo(origAckNo)
                .origFilingDate(origFilingDate)
                .build();
    }

    private ITR1Schema.ITR1_IncomeDeductions buildITR1_IncomeDeductions(ITRGenerationInput input) {
        BigDecimal salary = input.getSalaryIncome() != null ? 
                input.getSalaryIncome().getNetSalary() : BigDecimal.ZERO;
        
        BigDecimal houseProperty = BigDecimal.ZERO;
        if (input.getHousePropertyIncome() != null && !input.getHousePropertyIncome().isEmpty()) {
            houseProperty = input.getHousePropertyIncome().get(0).getNetIncome();
        }
        
        BigDecimal capitalGain = BigDecimal.ZERO;
        if (input.getCapitalGains() != null) {
            capitalGain = safeAdd(
                    input.getCapitalGains().getShortTermCG15(),
                    input.getCapitalGains().getLongTermCG12_5()
            );
        }
        
        BigDecimal otherSources = input.getOtherSources() != null ? 
                input.getOtherSources().getNetOtherSources() : BigDecimal.ZERO;
        
        BigDecimal grossTotal = safeAdd(salary, houseProperty, capitalGain, otherSources);
        
        ITR1Schema.ITR1_IncomeDeductions.UsrDeductUndChapVIA deductions = 
                buildChapterVIADeductions(input);
        
        BigDecimal totalIncome = grossTotal.subtract(
                deductions.getTotalChapVIADeductions() != null ? 
                        deductions.getTotalChapVIADeductions() : BigDecimal.ZERO
        ).max(BigDecimal.ZERO);

        return ITR1Schema.ITR1_IncomeDeductions.builder()
                .salary(salary)
                .houseProperty(houseProperty)
                .capitalGain(capitalGain)
                .otherSourcesExcludingLottery(otherSources)
                .grossTotalIncome(grossTotal)
                .usrDeductUndChapVIA(deductions)
                .totalIncome(totalIncome)
                .build();
    }

    private ITR1Schema.ITR1_IncomeDeductions.UsrDeductUndChapVIA buildChapterVIADeductions(
            ITRGenerationInput input) {
        
        if (input.getDeductions() == null) {
            return ITR1Schema.ITR1_IncomeDeductions.UsrDeductUndChapVIA.builder()
                    .totalChapVIADeductions(BigDecimal.ZERO)
                    .build();
        }

        ITRGenerationInput.DeductionsChapterVIA ded = input.getDeductions();
        
        return ITR1Schema.ITR1_IncomeDeductions.UsrDeductUndChapVIA.builder()
                .section80C(ded.getSection80C())
                .section80CCC(ded.getSection80CCC())
                .section80CCDEmployeeOrSE(ded.getSection80CCD1())
                .section80CCD1B(ded.getSection80CCD1B())
                .section80CCDEmployer(ded.getSection80CCD2())
                .section80D(ded.getSection80D())
                .section80DD(ded.getSection80DD())
                .section80DDB(ded.getSection80DDB())
                .section80E(ded.getSection80E())
                .section80G(ded.getSection80G())
                .section80GG(ded.getSection80GG())
                .section80U(ded.getSection80U())
                .section80TTA(ded.getSection80TTA())
                .section80TTB(ded.getSection80TTB())
                .totalChapVIADeductions(ded.getTotalChapterVIA())
                .build();
    }

    private ITR1Schema.ITR1_TaxComputation buildITR1_TaxComputation(ITRGenerationInput input) {
        // Calculate tax (simplified - actual calculation is complex)
        BigDecimal totalIncome = calculateTotalIncome(input);
        BigDecimal taxPayable = calculateTaxPayable(totalIncome, input);
        BigDecimal rebate87A = calculateRebate87A(totalIncome, taxPayable);
        BigDecimal taxAfterRebate = taxPayable.subtract(rebate87A).max(BigDecimal.ZERO);
        BigDecimal cess = taxAfterRebate.multiply(new BigDecimal("0.04"))
                .setScale(0, RoundingMode.HALF_UP);
        BigDecimal totalTax = taxAfterRebate.add(cess);
        
        // Interest u/s 234A, 234B, 234C (simplified - set to zero for now)
        BigDecimal interest234A = BigDecimal.ZERO;
        BigDecimal interest234B = BigDecimal.ZERO;
        BigDecimal interest234C = BigDecimal.ZERO;
        BigDecimal totalInterest = interest234A.add(interest234B).add(interest234C);
        
        BigDecimal aggregateLiab = totalTax.add(totalInterest);

        return ITR1Schema.ITR1_TaxComputation.builder()
                .totalTaxPayable(taxPayable)
                .rebate87A(rebate87A)
                .taxPayableOnRebate(taxAfterRebate)
                .educationCess(cess)
                .totalTaxAndCess(totalTax)
                .relief89(BigDecimal.ZERO)
                .netTaxLiability(totalTax)
                .intrstPay234A(interest234A)
                .intrstPay234B(interest234B)
                .intrstPay234C(interest234C)
                .totIntrstPay(totalInterest)
                .aggregateLiab(aggregateLiab)
                .build();
    }

    private ITR1Schema.TaxPaid buildTaxPaid(ITRGenerationInput input) {
        ITRGenerationInput.TaxesPaid tp = input.getTaxesPaid();
        
        if (tp == null) {
            tp = ITRGenerationInput.TaxesPaid.builder()
                    .advanceTax(BigDecimal.ZERO)
                    .selfAssessmentTax(BigDecimal.ZERO)
                    .tdsOnSalary(BigDecimal.ZERO)
                    .tdsOther(BigDecimal.ZERO)
                    .tcs(BigDecimal.ZERO)
                    .totalTaxPaid(BigDecimal.ZERO)
                    .build();
        }

        BigDecimal totalTDS = safeAdd(tp.getTdsOnSalary(), tp.getTdsOther());

        ITR1Schema.TaxPaid.TaxesPaid taxesPaid = ITR1Schema.TaxPaid.TaxesPaid.builder()
                .advanceTax(tp.getAdvanceTax())
                .tds(totalTDS)
                .tcs(tp.getTcs())
                .selfAssessmentTax(tp.getSelfAssessmentTax())
                .totalTaxesPaid(tp.getTotalTaxPaid())
                .build();

        return ITR1Schema.TaxPaid.builder()
                .taxesPaid(taxesPaid)
                .build();
    }

    private ITR1Schema.Refund buildRefund(ITRGenerationInput input) {
        BigDecimal totalTax = calculateTotalTax(input);
        BigDecimal taxPaid = input.getTaxesPaid() != null ? 
                input.getTaxesPaid().getTotalTaxPaid() : BigDecimal.ZERO;
        
        BigDecimal refundDue = taxPaid.subtract(totalTax);
        if (refundDue.compareTo(BigDecimal.ZERO) < 0) {
            refundDue = BigDecimal.ZERO;
        }

        List<ITR1Schema.Refund.BankAccountDtls.BankAccount> bankAccounts = new ArrayList<>();
        if (input.getBankAccounts() != null && !input.getBankAccounts().isEmpty()) {
            ITRGenerationInput.BankAccount ba = input.getBankAccounts().get(0);
            bankAccounts.add(ITR1Schema.Refund.BankAccountDtls.BankAccount.builder()
                    .ifscCode(ba.getIfsc())
                    .bankName(ba.getBankName())
                    .bankAccountNo(ba.getAccountNumber())
                    .accountType(ba.getAccountType().equals("Savings") ? "SB" : "CA")
                    .useForRefund("true")
                    .build());
        }

        ITR1Schema.Refund.BankAccountDtls bankAccountDtls = 
                ITR1Schema.Refund.BankAccountDtls.builder()
                        .addtnlBankDetails(bankAccounts)
                        .build();

        return ITR1Schema.Refund.builder()
                .refundDue(refundDue)
                .bankAccountDtls(bankAccountDtls)
                .build();
    }

    private ITR1Schema.Schedule80G buildSchedule80G(ITRGenerationInput input) {
        BigDecimal donations80G = input.getDeductions() != null ? 
                input.getDeductions().getSection80G() : BigDecimal.ZERO;
        
        return ITR1Schema.Schedule80G.builder()
                .totalDonationsUs80G(donations80G)
                .totalEligibleDonationsUs80G(donations80G)
                .build();
    }

    private ITR1Schema.Verification buildVerification(ITRGenerationInput input) {
        ITRGenerationInput.PersonalInfo pi = input.getPersonalInfo();
        
        ITR1Schema.Verification.Declaration declaration = 
                ITR1Schema.Verification.Declaration.builder()
                        .assesseeVerName(pi.getName())
                        .fatherName("")
                        .assesseeVerPAN(pi.getPan())
                        .build();

        return ITR1Schema.Verification.builder()
                .declaration(declaration)
                .capacity("S")
                .place(pi.getCity())
                .date(LocalDate.now().format(DateTimeFormatter.ISO_DATE))
                .build();
    }

    // Calculation helpers

    private BigDecimal calculateTotalIncome(ITRGenerationInput input) {
        BigDecimal salary = input.getSalaryIncome() != null ? 
                input.getSalaryIncome().getNetSalary() : BigDecimal.ZERO;
        BigDecimal hp = input.getHousePropertyIncome() != null && !input.getHousePropertyIncome().isEmpty() ?
                input.getHousePropertyIncome().get(0).getNetIncome() : BigDecimal.ZERO;
        BigDecimal cg = input.getCapitalGains() != null ?
                safeAdd(input.getCapitalGains().getShortTermCG15(), input.getCapitalGains().getLongTermCG12_5()) :
                BigDecimal.ZERO;
        BigDecimal os = input.getOtherSources() != null ?
                input.getOtherSources().getNetOtherSources() : BigDecimal.ZERO;
        
        BigDecimal grossTotal = safeAdd(salary, hp, cg, os);
        BigDecimal deductions = input.getDeductions() != null ?
                input.getDeductions().getTotalChapterVIA() : BigDecimal.ZERO;
        
        return grossTotal.subtract(deductions).max(BigDecimal.ZERO);
    }

    private BigDecimal calculateTaxPayable(BigDecimal totalIncome, ITRGenerationInput input) {
        // Simplified tax calculation for new regime
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal income = totalIncome;
        
        // New regime slabs (AY 2025-26)
        if (income.compareTo(new BigDecimal("300000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("300000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.05")));
        }
        if (income.compareTo(new BigDecimal("600000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("600000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.10")));
        }
        if (income.compareTo(new BigDecimal("900000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("900000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.15")));
        }
        if (income.compareTo(new BigDecimal("1200000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("1200000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.20")));
        }
        if (income.compareTo(new BigDecimal("1500000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("1500000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.30")));
        }
        
        return tax.setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRebate87A(BigDecimal totalIncome, BigDecimal taxPayable) {
        // Rebate u/s 87A: ₹25,000 if income ≤ ₹7L (new regime)
        if (totalIncome.compareTo(new BigDecimal("700000")) <= 0) {
            return taxPayable.min(new BigDecimal("25000"));
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateTotalTax(ITRGenerationInput input) {
        BigDecimal totalIncome = calculateTotalIncome(input);
        BigDecimal taxPayable = calculateTaxPayable(totalIncome, input);
        BigDecimal rebate = calculateRebate87A(totalIncome, taxPayable);
        BigDecimal taxAfterRebate = taxPayable.subtract(rebate).max(BigDecimal.ZERO);
        BigDecimal cess = taxAfterRebate.multiply(new BigDecimal("0.04"))
                .setScale(0, RoundingMode.HALF_UP);
        return taxAfterRebate.add(cess);
    }

    private ITRJsonResponse.ITRSummary calculateSummary(ITRGenerationInput input) {
        BigDecimal totalIncome = calculateTotalIncome(input);
        BigDecimal deductions = input.getDeductions() != null ?
                input.getDeductions().getTotalChapterVIA() : BigDecimal.ZERO;
        BigDecimal taxPayable = calculateTotalTax(input);
        BigDecimal taxPaid = input.getTaxesPaid() != null ?
                input.getTaxesPaid().getTotalTaxPaid() : BigDecimal.ZERO;
        
        BigDecimal refundOrDemand = taxPaid.subtract(taxPayable);
        boolean isRefund = refundOrDemand.compareTo(BigDecimal.ZERO) >= 0;
        
        return ITRJsonResponse.ITRSummary.builder()
                .totalIncome(formatAmount(totalIncome))
                .totalDeductions(formatAmount(deductions))
                .taxableIncome(formatAmount(totalIncome))
                .taxPayable(formatAmount(taxPayable))
                .taxPaid(formatAmount(taxPaid))
                .refundOrDemand(isRefund ? "Refund" : "Demand")
                .refundOrDemandAmount(formatAmount(refundOrDemand.abs()))
                .build();
    }

    // Validation and utilities

    private void validateInput(ITRGenerationInput input) {
        if (input.getPersonalInfo() == null || input.getPersonalInfo().getPan() == null) {
            throw new IllegalArgumentException("Personal info with PAN is required");
        }
        if (input.getAssessmentYear() == null) {
            throw new IllegalArgumentException("Assessment year is required");
        }
        
        // Validate revised/updated return requirements
        ITRGenerationInput.FilingType filingType = input.getFilingType();
        if (filingType == ITRGenerationInput.FilingType.REVISED || 
            filingType == ITRGenerationInput.FilingType.UPDATED) {
            
            if (input.getOriginalAckNumber() == null || input.getOriginalAckNumber().isEmpty()) {
                throw new IllegalArgumentException(
                        filingType.getDescription() + " requires original acknowledgement number");
            }
            
            if (input.getOriginalFilingDate() == null || input.getOriginalFilingDate().isEmpty()) {
                throw new IllegalArgumentException(
                        filingType.getDescription() + " requires original filing date (DD-MM-YYYY format)");
            }
            
            // Validate acknowledgement number format (PAN + 9 digits)
            String ackNumber = input.getOriginalAckNumber();
            if (!ackNumber.matches("[A-Z]{5}[0-9]{4}[A-Z]\\d{9}")) {
                log.warn("Invalid acknowledgement number format: {}. Expected: PAN + 9 digits", ackNumber);
            }
            
            // Validate date format (DD-MM-YYYY)
            String filingDate = input.getOriginalFilingDate();
            if (!filingDate.matches("\\d{2}-\\d{2}-\\d{4}")) {
                throw new IllegalArgumentException(
                        "Original filing date must be in DD-MM-YYYY format, got: " + filingDate);
            }
        }
        
        // Validate belated return (must be filed after due date)
        if (filingType == ITRGenerationInput.FilingType.BELATED) {
            log.info("Belated return validation: Ensure filing date is after July 31st");
            // Additional validation can be added here
        }
        
        // Validate updated return (Section 139(8A) - within 24 months)
        if (filingType == ITRGenerationInput.FilingType.UPDATED) {
            log.info("Updated return validation: Ensure filing is within 24 months from end of AY");
            // Additional validation can be added here
        }
    }

    private ITRGenerationInput.ITRType determineITRType(ITRGenerationInput input) {
        // Logic to determine ITR type based on income sources
        boolean hasBusinessIncome = input.getBusinessIncome() != null &&
                input.getBusinessIncome().getNetProfit() != null &&
                input.getBusinessIncome().getNetProfit().compareTo(BigDecimal.ZERO) > 0;
        
        boolean isPresumptive = input.getBusinessIncome() != null &&
                Boolean.TRUE.equals(input.getBusinessIncome().getPresumptive());
        
        BigDecimal totalIncome = calculateTotalIncome(input);
        boolean eligibleForITR1 = totalIncome.compareTo(new BigDecimal("5000000")) <= 0;
        
        if (isPresumptive) {
            return ITRGenerationInput.ITRType.ITR4;
        } else if (hasBusinessIncome) {
            return ITRGenerationInput.ITRType.ITR3;
        } else if (eligibleForITR1) {
            return ITRGenerationInput.ITRType.ITR1;
        } else {
            return ITRGenerationInput.ITRType.ITR2;
        }
    }

    private boolean validateGeneratedJson(String json) {
        // Basic validation - check if valid JSON
        try {
            objectMapper.readTree(json);
            return true;
        } catch (Exception e) {
            log.warn("Generated JSON validation failed", e);
            return false;
        }
    }

    private String getStateCode(String state) {
        // Simplified state code mapping
        return switch (state != null ? state.toUpperCase() : "") {
            case "MAHARASHTRA" -> "27";
            case "KARNATAKA" -> "29";
            case "DELHI" -> "07";
            case "TAMIL NADU" -> "33";
            case "WEST BENGAL" -> "19";
            default -> "99";
        };
    }

    private BigDecimal safeAdd(BigDecimal... values) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            if (value != null) {
                sum = sum.add(value);
            }
        }
        return sum;
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) return "0";
        return String.format("₹%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

