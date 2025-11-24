package com.tax.rakshak.notice;

/**
 * Types of Income Tax notices as per Indian IT Department
 */
public enum NoticeType {
    // Intimation notices
    SECTION_143_1("143(1)", "Intimation u/s 143(1)", "Processing of ITR with adjustments", "LOW"),
    
    // Scrutiny notices
    SECTION_143_2("143(2)", "Notice for Scrutiny u/s 143(2)", "Selection for detailed scrutiny", "HIGH"),
    SECTION_142_1("142(1)", "Notice for Information u/s 142(1)", "Request for additional information/documents", "MEDIUM"),
    
    // Defective return
    SECTION_139_9("139(9)", "Defective Return Notice u/s 139(9)", "ITR filed has defects that need correction", "MEDIUM"),
    
    // Demand notices
    SECTION_156("156", "Demand Notice u/s 156", "Outstanding tax demand", "HIGH"),
    SECTION_245("245", "Notice for Refund Adjustment u/s 245", "Refund adjusted against pending demand", "MEDIUM"),
    
    // Penalty notices
    SECTION_271_1_C("271(1)(c)", "Penalty Notice u/s 271(1)(c)", "Penalty for concealment of income/furnishing inaccurate particulars", "HIGH"),
    SECTION_271F("271F", "Penalty Notice u/s 271F", "Penalty for not filing ITR", "MEDIUM"),
    SECTION_271H("271H", "Penalty Notice u/s 271H", "Penalty for not getting accounts audited", "MEDIUM"),
    SECTION_270A("270A", "Penalty Notice u/s 270A", "Penalty for under-reporting/misreporting income", "HIGH"),
    
    // Prosecution notices
    SECTION_276_CC("276(CC)", "Prosecution Notice u/s 276(CC)", "Prosecution for willful tax evasion", "CRITICAL"),
    
    // Reassessment notices
    SECTION_148("148", "Reassessment Notice u/s 148", "Income escaped assessment", "HIGH"),
    SECTION_148A_B("148A(b)", "Show Cause Notice u/s 148A(b)", "Opportunity before reassessment", "HIGH"),
    
    // Rectification
    SECTION_154("154", "Rectification Order u/s 154", "Correction of mistakes apparent from record", "LOW"),
    
    // Transfer pricing
    SECTION_92CA("92CA", "Transfer Pricing Notice u/s 92CA", "Reference to TPO for international transactions", "HIGH"),
    SECTION_92E("92E", "Transfer Pricing Notice u/s 92E", "Filing of Form 3CEB", "MEDIUM"),
    
    // TDS/TCS related
    SECTION_200A("200A", "TDS Intimation u/s 200A", "TDS return processing", "MEDIUM"),
    SECTION_201_1("201(1)", "TDS Demand Notice u/s 201(1)", "TDS not deducted/deposited", "HIGH"),
    SECTION_271C("271C", "TDS Penalty Notice u/s 271C", "Penalty for failure to deduct TDS", "HIGH"),
    
    // Other important notices
    SECTION_133_6("133(6)", "Information Notice u/s 133(6)", "Call for information", "LOW"),
    SECTION_131("131", "Summons u/s 131", "Attendance required for examination", "HIGH"),
    SECTION_282("282", "Service of Notice u/s 282", "General notice service provision", "MEDIUM"),
    
    // Unknown/Other
    UNKNOWN("UNKNOWN", "Unknown Notice Type", "Unable to determine notice type", "MEDIUM");

    private final String section;
    private final String description;
    private final String purpose;
    private final String severity; // LOW, MEDIUM, HIGH, CRITICAL

    NoticeType(String section, String description, String purpose, String severity) {
        this.section = section;
        this.description = description;
        this.purpose = purpose;
        this.severity = severity;
    }

    public String getSection() {
        return section;
    }

    public String getDescription() {
        return description;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getSeverity() {
        return severity;
    }

    public static NoticeType fromSection(String section) {
        if (section == null) return UNKNOWN;
        
        String normalized = section.replaceAll("[\\s()]", "").toUpperCase();
        
        for (NoticeType type : values()) {
            String typeSection = type.section.replaceAll("[\\s()]", "").toUpperCase();
            if (normalized.contains(typeSection) || typeSection.contains(normalized)) {
                return type;
            }
        }
        
        return UNKNOWN;
    }
}

