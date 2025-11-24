package com.tax.rakshak.itrgen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Filing type information and validation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilingTypeInfo {

    private String filingType;
    private String section;
    private String description;
    private String dueDateInfo;
    private String timeLimitInfo;
    private Boolean requiresOriginalAck;
    private Boolean requiresOriginalDate;
    private String penaltyInfo;
    
    /**
     * Get filing type information
     */
    public static FilingTypeInfo getInfo(ITRGenerationInput.FilingType type) {
        return switch (type) {
            case ORIGINAL -> FilingTypeInfo.builder()
                    .filingType("ORIGINAL")
                    .section("Section 139(1)")
                    .description("Original Return")
                    .dueDateInfo("July 31st for individuals (non-audit)")
                    .timeLimitInfo("Must be filed on or before due date")
                    .requiresOriginalAck(false)
                    .requiresOriginalDate(false)
                    .penaltyInfo("Late fee u/s 234F: ₹5,000 (₹1,000 if income < ₹5L)")
                    .build();
            
            case REVISED -> FilingTypeInfo.builder()
                    .filingType("REVISED")
                    .section("Section 139(5)")
                    .description("Revised Return")
                    .dueDateInfo("Before end of assessment year or before completion of assessment, whichever is earlier")
                    .timeLimitInfo("Can revise anytime before Dec 31st of relevant AY or before assessment completion")
                    .requiresOriginalAck(true)
                    .requiresOriginalDate(true)
                    .penaltyInfo("No additional penalty if original return was filed on time")
                    .build();
            
            case BELATED -> FilingTypeInfo.builder()
                    .filingType("BELATED")
                    .section("Section 139(4)")
                    .description("Belated Return")
                    .dueDateInfo("Can be filed after due date but before Dec 31st of relevant AY")
                    .timeLimitInfo("Must be filed before end of assessment year (Dec 31st)")
                    .requiresOriginalAck(false)
                    .requiresOriginalDate(false)
                    .penaltyInfo("Late fee u/s 234F: ₹5,000 (₹1,000 if income < ₹5L) + Interest u/s 234A")
                    .build();
            
            case UPDATED -> FilingTypeInfo.builder()
                    .filingType("UPDATED")
                    .section("Section 139(8A)")
                    .description("Updated Return")
                    .dueDateInfo("Within 24 months from end of relevant assessment year")
                    .timeLimitInfo("Can be filed even after assessment is completed")
                    .requiresOriginalAck(true)
                    .requiresOriginalDate(true)
                    .penaltyInfo("Additional tax: 25% if filed within 12 months, 50% if filed between 12-24 months")
                    .build();
        };
    }
    
    /**
     * Check if filing is still possible
     */
    public static boolean canFile(ITRGenerationInput.FilingType type, String assessmentYear, 
                                  LocalDate currentDate) {
        // Parse AY (e.g., "2025-26")
        String[] parts = assessmentYear.split("-");
        int ayStartYear = Integer.parseInt("20" + parts[0]);
        
        return switch (type) {
            case ORIGINAL -> {
                // Can file till July 31st of AY start year
                LocalDate dueDate = LocalDate.of(ayStartYear, 7, 31);
                yield currentDate.isBefore(dueDate) || currentDate.isEqual(dueDate);
            }
            
            case REVISED, BELATED -> {
                // Can file till Dec 31st of AY start year
                LocalDate endDate = LocalDate.of(ayStartYear, 12, 31);
                yield currentDate.isBefore(endDate) || currentDate.isEqual(endDate);
            }
            
            case UPDATED -> {
                // Can file within 24 months from end of AY
                LocalDate endOfAY = LocalDate.of(ayStartYear + 1, 3, 31);
                LocalDate lastDate = endOfAY.plusMonths(24);
                yield currentDate.isBefore(lastDate) || currentDate.isEqual(lastDate);
            }
        };
    }
}

