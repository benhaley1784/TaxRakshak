package com.tax.rakshak.notice;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service to generate suggested responses and pre-filled reply JSON for IT notices
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeResponseGenerator {

    private final ObjectMapper objectMapper;

    /**
     * Generate suggested response based on notice type
     */
    public String generateSuggestedResponse(Notice notice) {
        NoticeType type = notice.getNoticeType();
        
        return switch (type) {
            case SECTION_143_1 -> generateResponse143_1(notice);
            case SECTION_143_2 -> generateResponse143_2(notice);
            case SECTION_142_1 -> generateResponse142_1(notice);
            case SECTION_139_9 -> generateResponse139_9(notice);
            case SECTION_156 -> generateResponse156(notice);
            case SECTION_148 -> generateResponse148(notice);
            case SECTION_148A_B -> generateResponse148A(notice);
            case SECTION_271_1_C -> generateResponse271(notice);
            case SECTION_154 -> generateResponse154(notice);
            case SECTION_245 -> generateResponse245(notice);
            default -> generateGenericResponse(notice);
        };
    }

    /**
     * Generate response guidelines
     */
    public String generateResponseGuidelines(Notice notice) {
        NoticeType type = notice.getNoticeType();
        StringBuilder guidelines = new StringBuilder();

        guidelines.append("📋 RESPONSE GUIDELINES\n\n");
        guidelines.append(String.format("Notice Type: %s\n", type.getDescription()));
        guidelines.append(String.format("Severity: %s\n", type.getSeverity()));
        guidelines.append(String.format("Days to Respond: %d days\n\n", notice.getDaysToRespond()));

        guidelines.append("⚠️ IMPORTANT POINTS:\n");
        guidelines.append(getImportantPoints(type));

        guidelines.append("\n\n📝 SUGGESTED ACTION:\n");
        guidelines.append(getSuggestedAction(type));

        guidelines.append("\n\n⏰ TIMELINE:\n");
        guidelines.append(getTimeline(notice));

        return guidelines.toString();
    }

    /**
     * Generate list of required documents
     */
    public String generateRequiredDocuments(Notice notice) {
        NoticeType type = notice.getNoticeType();

        List<String> docs = switch (type) {
            case SECTION_143_2, SECTION_142_1 -> List.of(
                "1. Copy of filed ITR with acknowledgement",
                "2. Form 26AS (Tax Credit Statement)",
                "3. AIS/TIS (Annual Information Statement)",
                "4. Bank statements for the financial year",
                "5. Salary slips and Form-16",
                "6. Investment proofs (80C, 80D, etc.)",
                "7. Capital gains statements (if applicable)",
                "8. Property documents (if rental income)",
                "9. Business books (if applicable)",
                "10. Any other supporting documents"
            );
            case SECTION_139_9 -> List.of(
                "1. Revised/rectified ITR",
                "2. Supporting documents for corrections",
                "3. Explanation letter",
                "4. Original ITR acknowledgement"
            );
            case SECTION_156, SECTION_245 -> List.of(
                "1. Copy of demand notice",
                "2. ITR and computation",
                "3. Form 26AS",
                "4. Payment proof (if demand paid)",
                "5. Bank statements",
                "6. Representation letter explaining discrepancy"
            );
            case SECTION_148, SECTION_148A_B -> List.of(
                "1. Books of accounts",
                "2. All relevant documents for escaped income",
                "3. Form 26AS",
                "4. ITR copies",
                "5. Detailed explanation/reply",
                "6. Supporting evidence"
            );
            case SECTION_271_1_C, SECTION_270A -> List.of(
                "1. All assessment records",
                "2. Evidence of bona fide belief",
                "3. Supporting case laws",
                "4. Detailed written submissions",
                "5. CA certificate (if applicable)"
            );
            default -> List.of(
                "1. Copy of the notice received",
                "2. Relevant ITR and supporting documents",
                "3. Explanation/reply letter",
                "4. Any supporting evidence"
            );
        };

        return String.join("\n", docs);
    }

    /**
     * Generate pre-filled reply JSON
     */
    public String generatePreFilledReplyJson(Notice notice) {
        try {
            Map<String, Object> reply = new HashMap<>();

            // Basic details
            reply.put("din", notice.getDin());
            reply.put("noticeNumber", notice.getNoticeNumber());
            reply.put("assessmentYear", notice.getAssessmentYear());
            reply.put("section", notice.getSection());
            reply.put("noticeType", notice.getNoticeType().toString());

            // Taxpayer details (to be filled by user)
            Map<String, String> taxpayer = new HashMap<>();
            taxpayer.put("pan", "[TO BE FILLED]");
            taxpayer.put("name", "[TO BE FILLED]");
            taxpayer.put("address", "[TO BE FILLED]");
            taxpayer.put("email", "[TO BE FILLED]");
            taxpayer.put("mobile", "[TO BE FILLED]");
            reply.put("taxpayer", taxpayer);

            // Response details
            Map<String, Object> response = new HashMap<>();
            response.put("responseDate", java.time.LocalDate.now().toString());
            response.put("responseType", getResponseType(notice.getNoticeType()));
            response.put("explanation", "[PROVIDE DETAILED EXPLANATION]");
            response.put("supporting Documents", generateDocumentsList(notice));
            reply.put("response", response);

            // Type-specific fields
            addTypeSpecificFields(reply, notice);

            // Generate JSON
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(reply);

        } catch (Exception e) {
            log.error("Error generating pre-filled JSON", e);
            return "{}";
        }
    }

    // Private helper methods

    private String generateResponse143_1(Notice notice) {
        return String.format(
                "**Response to Section 143(1) Intimation**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Intimation u/s 143(1) for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in reference to the intimation received under Section 143(1) for Assessment Year %s.\n\n" +
                "**If you AGREE with the adjustments:**\n" +
                "I have reviewed the intimation and accept the adjustments made. I will pay the demand amount of Rs. %s promptly.\n\n" +
                "**If you DISAGREE with the adjustments:**\n" +
                "I respectfully submit that the adjustments made are not correct due to the following reasons:\n" +
                "1. [State your reason 1]\n" +
                "2. [State your reason 2]\n\n" +
                "I request you to kindly review the matter and rectify the intimation under Section 154 of the Income Tax Act.\n\n" +
                "Attached: [List of supporting documents]\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getAssessmentYear(),
                notice.getDemandAmount() != null ? notice.getDemandAmount().toString() : "[Amount]"
        );
    }

    private String generateResponse143_2(Notice notice) {
        return String.format(
                "**Response to Section 143(2) Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Notice u/s 143(2) for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the notice received under Section 143(2) dated %s for Assessment Year %s.\n\n" +
                "**Important:** This is a scrutiny notice. You must appear before the Assessing Officer.\n\n" +
                "I confirm my presence/authorize my CA to appear on [date/time mentioned in notice] with all relevant documents.\n\n" +
                "I am enclosing the following documents for your perusal:\n" +
                "1. Copy of ITR filed\n" +
                "2. Form 26AS\n" +
                "3. Supporting documents\n" +
                "[Add complete list]\n\n" +
                "I request you to conduct the hearing via video conference due to [state reason if needed].\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]\nMobile: [Your Mobile]\nEmail: [Your Email]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate(),
                notice.getAssessmentYear()
        );
    }

    private String generateResponse142_1(Notice notice) {
        return String.format(
                "**Response to Section 142(1) Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Notice u/s 142(1) for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the notice under Section 142(1) dated %s.\n\n" +
                "I am furnishing the information/documents as requested:\n\n" +
                "[List each query from notice and provide detailed response]\n\n" +
                "Query 1: [State the query]\n" +
                "Response: [Provide detailed response with references]\n\n" +
                "Query 2: [State the query]\n" +
                "Response: [Provide detailed response]\n\n" +
                "I am also enclosing the following documents:\n" +
                "1. [Document 1]\n" +
                "2. [Document 2]\n\n" +
                "If any further information is required, I shall be happy to furnish the same.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String generateResponse139_9(Notice notice) {
        return String.format(
                "**Response to Section 139(9) Defective Return Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Rectification of defects in ITR for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in reference to the defective return notice under Section 139(9) dated %s.\n\n" +
                "I have noted the defects pointed out in the ITR filed. I am hereby submitting the rectified return/documents to remove the defects:\n\n" +
                "Defect 1: [State defect]\n" +
                "Rectification: [How you fixed it]\n\n" +
                "Defect 2: [State defect]\n" +
                "Rectification: [How you fixed it]\n\n" +
                "I request you to kindly treat the ITR as valid return.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String generateResponse156(Notice notice) {
        return String.format(
                "**Response to Section 156 Demand Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Request for rectification/stay of demand u/s 156 for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in reference to the demand notice under Section 156 dated %s for demand amount of Rs. %s.\n\n" +
                "**Option 1: If demand is correct**\n" +
                "I have paid/will pay the demanded amount. Please find the payment details:\n" +
                "BSR Code: []\nChallan Serial Number: []\nDate of Payment: []\n\n" +
                "**Option 2: If demand is incorrect**\n" +
                "I submit that the demand raised is not correct due to the following reasons:\n" +
                "1. [Reason 1 - e.g., TDS credit not given]\n" +
                "2. [Reason 2 - e.g., Wrong calculation]\n\n" +
                "I request you to:\n" +
                "a) Rectify the order under Section 154\n" +
                "b) Grant stay of the demand until rectification\n\n" +
                "Supporting documents enclosed.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate(),
                notice.getDemandAmount() != null ? notice.getDemandAmount().toString() : "[Amount]"
        );
    }

    private String generateResponse148(Notice notice) {
        return String.format(
                "**Response to Section 148 Reassessment Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Notice u/s 148 for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the notice under Section 148 dated %s.\n\n" +
                "**IMPORTANT:** This is a reassessment notice for escaped income.\n\n" +
                "**Option 1: If you have information to share**\n" +
                "I submit that all income for the AY %s was correctly disclosed in the original return. However, if there is any specific information that needs to be provided, kindly share the details and I shall furnish the same.\n\n" +
                "**Option 2: If you believe there's no escaped income**\n" +
                "I humbly submit that there is no income that has escaped assessment. All income was duly disclosed. I request you to kindly drop the reassessment proceedings.\n\n" +
                "Reasons:\n" +
                "1. [State reason 1]\n" +
                "2. [State reason 2]\n\n" +
                "**Note:** You can challenge jurisdiction if notice is time-barred or without proper reasons.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate(),
                notice.getAssessmentYear()
        );
    }

    private String generateResponse148A(Notice notice) {
        return String.format(
                "**Response to Section 148A(b) Show Cause Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Show Cause Notice u/s 148A(b) for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the show cause notice under Section 148A(b) dated %s.\n\n" +
                "I have carefully perused the information/material provided by your office. My response is as follows:\n\n" +
                "[Respond to each point raised]\n\n" +
                "Point 1: [State the allegation/query]\n" +
                "Response: [Provide detailed explanation with evidence]\n\n" +
                "I submit that:\n" +
                "1. All income was correctly disclosed\n" +
                "2. There is no case of escaped income\n" +
                "3. [Any other submission]\n\n" +
                "I request you to kindly drop the proposed reassessment proceedings.\n\n" +
                "Documents enclosed: [List]\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String generateResponse271(Notice notice) {
        return String.format(
                "**Response to Penalty Notice u/s 271(1)(c)**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to Penalty Notice u/s 271(1)(c) for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the penalty notice dated %s for concealment of income.\n\n" +
                "**CRITICAL:** This is a penalty proceeding. Consider hiring a CA/lawyer.\n\n" +
                "I submit that:\n" +
                "1. There was no concealment of income or furnishing of inaccurate particulars\n" +
                "2. The difference in income, if any, was due to genuine/bona fide reasons\n" +
                "3. I had made full and true disclosure of all material facts\n\n" +
                "Detailed Explanation:\n" +
                "[Provide detailed explanation]\n\n" +
                "I request you to kindly drop the penalty proceedings as there was no mens rea (guilty intention).\n\n" +
                "Case laws supporting my case:\n" +
                "1. [Cite relevant case law]\n" +
                "2. [Cite relevant case law]\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String generateResponse154(Notice notice) {
        return String.format(
                "**Response/Request for Rectification u/s 154**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Request for rectification u/s 154 for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "I have received the rectification order dated %s.\n\n" +
                "**If you agree:**\n" +
                "I thank you for rectifying the mistake.\n\n" +
                "**If you disagree or want further rectification:**\n" +
                "The following mistakes are still apparent from record:\n" +
                "1. [Mistake 1]\n" +
                "2. [Mistake 2]\n\n" +
                "I request you to kindly rectify the same.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String generateResponse245(Notice notice) {
        return String.format(
                "**Response to Refund Adjustment Notice u/s 245**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Regarding adjustment of refund u/s 245 for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is regarding the notice for adjustment of refund dated %s.\n\n" +
                "**If adjustment is correct:**\n" +
                "I acknowledge the adjustment of refund of Rs. %s against the outstanding demand.\n\n" +
                "**If adjustment is incorrect:**\n" +
                "I submit that the adjustment is not correct as:\n" +
                "1. [Reason - e.g., demand was already paid]\n" +
                "2. [Reason - e.g., demand notice is under appeal]\n\n" +
                "I request you to release the refund and rectify the records.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate(),
                notice.getTotalAmount() != null ? notice.getTotalAmount().toString() : "[Amount]"
        );
    }

    private String generateGenericResponse(Notice notice) {
        return String.format(
                "**Response to Income Tax Notice**\n\n" +
                "To,\nThe Assessing Officer,\n\n" +
                "Sub: Response to notice for AY %s\n" +
                "DIN: %s\n\n" +
                "Dear Sir/Madam,\n\n" +
                "This is in response to the notice dated %s.\n\n" +
                "[Provide your detailed response here]\n\n" +
                "I am enclosing the following documents:\n" +
                "1. [Document 1]\n" +
                "2. [Document 2]\n\n" +
                "If any further information is required, please let me know.\n\n" +
                "Thanking you,\n[Your Name]\nPAN: [Your PAN]",
                notice.getAssessmentYear(),
                notice.getDin(),
                notice.getNoticeDate()
        );
    }

    private String getImportantPoints(NoticeType type) {
        return switch (type) {
            case SECTION_143_2 -> "- Appears for scrutiny assessment\n- Maintain all records\n- Can request adjournment if needed\n- Consider hiring a CA";
            case SECTION_148 -> "- Can challenge jurisdiction if time-barred\n- Request for reasons\n- File proper objections";
            case SECTION_271_1_C -> "- Very serious - can lead to 100%-300% penalty\n- Strongly recommend hiring tax lawyer\n- Gather all evidence of bona fide belief";
            case SECTION_156 -> "- Pay demand to avoid interest\n- File rectification if incorrect\n- Can request stay of demand";
            default -> "- Respond within timeline\n- Provide complete information\n- Keep copies of all submissions";
        };
    }

    private String getSuggestedAction(NoticeType type) {
        return switch (type) {
            case SECTION_143_1 -> "1. Review the adjustments\n2. If correct, pay demand\n3. If incorrect, file rectification u/s 154";
            case SECTION_143_2 -> "1. Gather all documents\n2. Hire a CA immediately\n3. Appear on scheduled date\n4. Be ready for detailed scrutiny";
            case SECTION_156 -> "1. Verify demand is correct\n2. Pay or file rectification\n3. Request stay if needed";
            default -> "1. Read notice carefully\n2. Gather required documents\n3. Respond within timeline\n4. Seek professional help if needed";
        };
    }

    private String getTimeline(Notice notice) {
        StringBuilder timeline = new StringBuilder();
        
        if (notice.getNoticeDate() != null) {
            timeline.append(String.format("Notice Date: %s\n", notice.getNoticeDate()));
        }
        
        if (notice.getDueDate() != null) {
            timeline.append(String.format("Due Date: %s\n", notice.getDueDate()));
            timeline.append(String.format("Days Remaining: %d days\n", notice.getDaysToRespond()));
            
            if (notice.getDaysToRespond() < 7) {
                timeline.append("⚠️ URGENT: Less than 1 week remaining!\n");
            } else if (notice.getDaysToRespond() < 15) {
                timeline.append("⏰ Action needed soon!\n");
            }
        }
        
        return timeline.toString();
    }

    private String getResponseType(NoticeType type) {
        return switch (type) {
            case SECTION_143_2 -> "APPEARANCE_REQUIRED";
            case SECTION_139_9 -> "RECTIFICATION";
            case SECTION_156 -> "PAYMENT_OR_RECTIFICATION";
            case SECTION_154 -> "ACKNOWLEDGEMENT";
            default -> "INFORMATION_SUBMISSION";
        };
    }

    private List<String> generateDocumentsList(Notice notice) {
        List<String> docs = new ArrayList<>();
        docs.add("ITR Acknowledgement");
        docs.add("Form 26AS");
        
        if (notice.getNoticeType().toString().contains("143") || 
            notice.getNoticeType().toString().contains("142")) {
            docs.add("Bank Statements");
            docs.add("Investment Proofs");
            docs.add("Salary Documents");
        }
        
        return docs;
    }

    private void addTypeSpecificFields(Map<String, Object> reply, Notice notice) {
        NoticeType type = notice.getNoticeType();
        
        if (type == NoticeType.SECTION_156 && notice.getDemandAmount() != null) {
            Map<String, Object> payment = new HashMap<>();
            payment.put("demandAmount", notice.getDemandAmount());
            payment.put("paid", false);
            payment.put("challanDetails", "[IF PAID - PROVIDE BSR CODE AND CHALLAN NUMBER]");
            reply.put("payment", payment);
        }
        
        if (type == NoticeType.SECTION_148 || type == NoticeType.SECTION_148A_B) {
            Map<String, String> reassessment = new HashMap<>();
            reassessment.put("escapedIncome", "[PROVIDE DETAILS IF ANY]");
            reassessment.put("reasons", "[REASONS FOR DISCLOSURE/NON-DISCLOSURE]");
            reply.put("reassessmentDetails", reassessment);
        }
    }
}

