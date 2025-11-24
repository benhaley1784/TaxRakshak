package com.tax.rakshak.itportal;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive mapper for IT Portal error codes
 * Maps cryptic portal errors to user-friendly Hindi + English messages with suggested fixes
 */
public class ITRPortalErrorMapper {

    public static final Map<String, ErrorDetail> ERROR_MAP = new HashMap<>();

    static {
        // Authentication & Login Errors (ITR-AUTH-xxx)
        ERROR_MAP.put("ITR-AUTH-001", new ErrorDetail(
                "Invalid PAN or Password",
                "अमान्य पैन या पासवर्ड",
                "Please check your PAN and password. Ensure CAPS LOCK is off."
        ));

        ERROR_MAP.put("ITR-AUTH-002", new ErrorDetail(
                "Account locked due to multiple failed login attempts",
                "कई असफल लॉगिन प्रयासों के कारण खाता लॉक हो गया",
                "Wait for 30 minutes or reset password using 'Forgot Password' option."
        ));

        ERROR_MAP.put("ITR-AUTH-003", new ErrorDetail(
                "OTP expired or invalid",
                "ओटीपी समाप्त हो गया या अमान्य है",
                "Request a new OTP and enter within 10 minutes."
        ));

        ERROR_MAP.put("ITR-AUTH-004", new ErrorDetail(
                "Session expired. Please login again",
                "सत्र समाप्त हो गया। कृपया फिर से लॉगिन करें",
                "Your session timed out. Click 'Refresh Token' or login again."
        ));

        ERROR_MAP.put("ITR-AUTH-005", new ErrorDetail(
                "PAN is not registered on e-filing portal",
                "पैन ई-फाइलिंग पोर्टल पर पंजीकृत नहीं है",
                "Register your PAN at https://eportal.incometax.gov.in/iec/foservices/#/pre-login/register"
        ));

        // Validation Errors (ITR-VAL-xxx)
        ERROR_MAP.put("ITR-VAL-001", new ErrorDetail(
                "Invalid PAN format",
                "अमान्य पैन प्रारूप",
                "PAN must be in format: ABCDE1234F (5 letters + 4 digits + 1 letter)"
        ));

        ERROR_MAP.put("ITR-VAL-002", new ErrorDetail(
                "Invalid Aadhaar number",
                "अमान्य आधार संख्या",
                "Aadhaar must be 12 digits. Ensure it's linked with your PAN."
        ));

        ERROR_MAP.put("ITR-VAL-003", new ErrorDetail(
                "Date of Birth mismatch with PAN records",
                "जन्मतिथि पैन रिकॉर्ड से मेल नहीं खाती",
                "DOB must match PAN card. Update PAN if incorrect: https://www.tin-nsdl.com"
        ));

        ERROR_MAP.put("ITR-VAL-004", new ErrorDetail(
                "Mobile number not registered or mismatch",
                "मोबाइल नंबर पंजीकृत नहीं है या मेल नहीं खाता",
                "Update mobile in IT portal profile settings before filing."
        ));

        ERROR_MAP.put("ITR-VAL-005", new ErrorDetail(
                "Email ID not registered or mismatch",
                "ईमेल आईडी पंजीकृत नहीं है या मेल नहीं खाती",
                "Update email in IT portal profile settings before filing."
        ));

        ERROR_MAP.put("ITR-VAL-006", new ErrorDetail(
                "Invalid bank account number or IFSC code",
                "अमान्य बैंक खाता संख्या या आईएफएससी कोड",
                "Verify IFSC code at https://ifsc.bankifsccode.com and check account number."
        ));

        ERROR_MAP.put("ITR-VAL-007", new ErrorDetail(
                "Bank account not pre-validated",
                "बैंक खाता पूर्व-सत्यापित नहीं है",
                "Pre-validate bank account in 'My Bank Accounts' section before filing."
        ));

        ERROR_MAP.put("ITR-VAL-008", new ErrorDetail(
                "Invalid assessment year",
                "अमान्य निर्धारण वर्ष",
                "Assessment year must be in format YYYY-YY (e.g., 2025-26)"
        ));

        ERROR_MAP.put("ITR-VAL-009", new ErrorDetail(
                "Filing due date has passed",
                "फाइलिंग की नियत तारीख बीत चुकी है",
                "For belated return, select filing type as 'Belated u/s 139(4)'"
        ));

        ERROR_MAP.put("ITR-VAL-010", new ErrorDetail(
                "ITR type mismatch with income sources",
                "आईटीआर प्रकार आय स्रोतों से मेल नहीं खाता",
                "Use ITR-2 if you have capital gains or multiple properties. Use ITR-3 for business income."
        ));

        // TDS/26AS Errors (ITR-TDS-xxx)
        ERROR_MAP.put("ITR-TDS-001", new ErrorDetail(
                "TDS amount mismatch with Form 26AS",
                "टीडीएस राशि फॉर्म 26एएस से मेल नहीं खाती",
                "Download latest Form 26AS from portal and update TDS amounts. Wait 24 hours if recently deducted."
        ));

        ERROR_MAP.put("ITR-TDS-002", new ErrorDetail(
                "TAN not found in Form 26AS",
                "फॉर्म 26एएस में टैन नहीं मिला",
                "Verify TAN number with employer/deductor. TDS may not be deposited yet."
        ));

        ERROR_MAP.put("ITR-TDS-003", new ErrorDetail(
                "Salary TDS mismatch with employer's filing",
                "वेतन टीडीएस नियोक्ता की फाइलिंग से मेल नहीं खाता",
                "Contact employer for correct Form 16. Ensure employer filed TDS return (Form 24Q)."
        ));

        ERROR_MAP.put("ITR-TDS-004", new ErrorDetail(
                "Professional fees TDS not reflecting in 26AS",
                "व्यावसायिक शुल्क टीडीएस 26एएस में नहीं दिख रहा",
                "Wait 7-10 days after TDS deduction. Ask client for TDS certificate (Form 16A)."
        ));

        ERROR_MAP.put("ITR-TDS-005", new ErrorDetail(
                "TDS credit claimed exceeds available credit in 26AS",
                "दावा किया गया टीडीएस क्रेडिट 26एएस में उपलब्ध क्रेडिट से अधिक है",
                "Cross-verify TDS amounts in Form 26AS. Remove excess TDS claims."
        ));

        ERROR_MAP.put("ITR-TDS-006", new ErrorDetail(
                "Duplicate TDS entry detected",
                "डुप्लिकेट टीडीएस एंट्री का पता चला",
                "Check for duplicate TDS entries from same deductor. Keep only unique entries."
        ));

        // Income Calculation Errors (ITR-INC-xxx)
        ERROR_MAP.put("ITR-INC-001", new ErrorDetail(
                "Gross total income calculation error",
                "सकल कुल आय गणना त्रुटि",
                "Verify sum of all income heads. Ensure no negative values except house property loss."
        ));

        ERROR_MAP.put("ITR-INC-002", new ErrorDetail(
                "Salary income exceeds reported in Form 16",
                "वेतन आय फॉर्म 16 में रिपोर्ट की गई आय से अधिक है",
                "Match salary with Form 16. Include all exemptions and deductions."
        ));

        ERROR_MAP.put("ITR-INC-003", new ErrorDetail(
                "House property income calculation incorrect",
                "गृह संपत्ति आय गणना गलत है",
                "Verify: Rent - Municipal tax - 30% standard deduction - Interest on loan."
        ));

        ERROR_MAP.put("ITR-INC-004", new ErrorDetail(
                "Capital gains computation error",
                "पूंजीगत लाभ गणना त्रुटि",
                "Verify: Sale value - Purchase value - Expenses. Check if LTCG/STCG classification correct."
        ));

        ERROR_MAP.put("ITR-INC-005", new ErrorDetail(
                "Business income turnover mismatch with GST",
                "व्यापार आय का टर्नओवर जीएसटी से मेल नहीं खाता",
                "Ensure turnover matches GST returns. Small differences acceptable due to accounting methods."
        ));

        ERROR_MAP.put("ITR-INC-006", new ErrorDetail(
                "Presumptive income calculation incorrect",
                "अनुमानित आय गणना गलत है",
                "For 44AD: 8% of turnover (6% if digital). For 44ADA: 50% of receipts."
        ));

        ERROR_MAP.put("ITR-INC-007", new ErrorDetail(
                "Interest income not matching with AIS/TIS",
                "ब्याज आय एआईएस/टीआईएस से मेल नहीं खाती",
                "Download AIS/TIS and include all interest. Banks report interest annually."
        ));

        ERROR_MAP.put("ITR-INC-008", new ErrorDetail(
                "Dividend income mismatch with AIS",
                "लाभांश आय एआईएस से मेल नहीं खाती",
                "Check AIS for all dividend entries. Include from all companies and mutual funds."
        ));

        // Deduction Errors (ITR-DED-xxx)
        ERROR_MAP.put("ITR-DED-001", new ErrorDetail(
                "80C deduction exceeds limit of ₹1,50,000",
                "80सी कटौती ₹1,50,000 की सीमा से अधिक है",
                "Maximum 80C deduction is ₹1,50,000. Check your calculations."
        ));

        ERROR_MAP.put("ITR-DED-002", new ErrorDetail(
                "80D health insurance deduction exceeds limit",
                "80डी स्वास्थ्य बीमा कटौती सीमा से अधिक है",
                "Limit: ₹25K (self) + ₹25K (parents) or ₹50K (senior) + ₹50K (senior parents)"
        ));

        ERROR_MAP.put("ITR-DED-003", new ErrorDetail(
                "80CCD(1B) NPS deduction exceeds ₹50,000",
                "80सीसीडी(1बी) एनपीएस कटौती ₹50,000 से अधिक है",
                "Maximum 80CCD(1B) deduction is ₹50,000 (additional to 80C)."
        ));

        ERROR_MAP.put("ITR-DED-004", new ErrorDetail(
                "Standard deduction claimed incorrectly",
                "मानक कटौती गलत तरीके से दावा की गई",
                "Standard deduction is ₹50,000 (automatically allowed). Don't add separately."
        ));

        ERROR_MAP.put("ITR-DED-005", new ErrorDetail(
                "Professional tax exceeds state limit",
                "व्यावसायिक कर राज्य की सीमा से अधिक है",
                "Professional tax varies by state. Check your state's limit (usually ₹2,500/year)."
        ));

        ERROR_MAP.put("ITR-DED-006", new ErrorDetail(
                "80E interest on education loan - certificate required",
                "80ई शिक्षा ऋण पर ब्याज - प्रमाण पत्र आवश्यक",
                "Attach interest certificate from bank. Loan must be for higher education."
        ));

        ERROR_MAP.put("ITR-DED-007", new ErrorDetail(
                "80G donation - invalid institution",
                "80जी दान - अमान्य संस्थान",
                "Verify donation to approved institution. Check 80G certificate from recipient."
        ));

        ERROR_MAP.put("ITR-DED-008", new ErrorDetail(
                "HRA exemption calculation error",
                "एचआरए छूट गणना त्रुटि",
                "HRA exemption = Min of: Actual HRA, Rent-10% of salary, 50%/40% of salary (metro/non-metro)"
        ));

        ERROR_MAP.put("ITR-DED-009", new ErrorDetail(
                "LTA claim without supporting documents",
                "सहायक दस्तावेजों के बिना एलटीए दावा",
                "LTA exemption requires travel tickets and bills. Keep for 6 years."
        ));

        ERROR_MAP.put("ITR-DED-010", new ErrorDetail(
                "Chapter VI-A total deduction calculation mismatch",
                "अध्याय VI-A कुल कटौती गणना बेमेल",
                "Verify sum of all 80C, 80D, 80CCD(1B), 80E, 80G, etc. Check individual limits."
        ));

        // E-Verification Errors (ITR-EVERIFY-xxx)
        ERROR_MAP.put("ITR-EVERIFY-001", new ErrorDetail(
                "Aadhaar OTP verification failed",
                "आधार ओटीपी सत्यापन विफल",
                "Ensure Aadhaar is linked with PAN. Use registered mobile number with Aadhaar."
        ));

        ERROR_MAP.put("ITR-EVERIFY-002", new ErrorDetail(
                "EVC generation failed",
                "ईवीसी जनरेशन विफल",
                "Try different e-verification method: Netbanking, Demat account, or Bank account."
        ));

        ERROR_MAP.put("ITR-EVERIFY-003", new ErrorDetail(
                "Netbanking e-verification failed",
                "नेटबैंकिंग ई-सत्यापन विफल",
                "Use registered netbanking account. Try Aadhaar OTP or send signed ITR-V within 30 days."
        ));

        ERROR_MAP.put("ITR-EVERIFY-004", new ErrorDetail(
                "E-verification time expired (30 days)",
                "ई-सत्यापन समय समाप्त हो गया (30 दिन)",
                "Return not verified within 30 days is deemed invalid. File revised return."
        ));

        ERROR_MAP.put("ITR-EVERIFY-005", new ErrorDetail(
                "ITR-V already verified",
                "आईटीआर-वी पहले ही सत्यापित हो चुका है",
                "Your return is already e-verified. Check status in 'View Returns' section."
        ));

        ERROR_MAP.put("ITR-EVERIFY-006", new ErrorDetail(
                "Demat account not found or inactive",
                "डीमैट खाता नहीं मिला या निष्क्रिय",
                "Verify demat account details. Try alternative e-verification method."
        ));

        // Schema/XML Errors (ITR-XML-xxx)
        ERROR_MAP.put("ITR-XML-001", new ErrorDetail(
                "Invalid JSON/XML schema",
                "अमान्य JSON/XML स्कीमा",
                "JSON doesn't match IT department schema. Regenerate ITR using latest schema version."
        ));

        ERROR_MAP.put("ITR-XML-002", new ErrorDetail(
                "Mandatory field missing",
                "अनिवार्य फ़ील्ड गुम है",
                "Required fields missing in JSON. Ensure all mandatory fields are filled."
        ));

        ERROR_MAP.put("ITR-XML-003", new ErrorDetail(
                "Data type mismatch in JSON",
                "JSON में डेटा प्रकार बेमेल",
                "Field has wrong data type. Amounts should be numbers, dates in DD-MM-YYYY format."
        ));

        ERROR_MAP.put("ITR-XML-004", new ErrorDetail(
                "Schema version mismatch",
                "स्कीमा संस्करण बेमेल",
                "Update to latest ITR utility/schema. Download from https://www.incometax.gov.in"
        ));

        ERROR_MAP.put("ITR-XML-005", new ErrorDetail(
                "Invalid characters in fields",
                "फ़ील्ड में अमान्य वर्ण",
                "Remove special characters from name/address. Use only alphanumeric and basic punctuation."
        ));

        ERROR_MAP.put("ITR-XML-006", new ErrorDetail(
                "JSON size exceeds limit",
                "JSON आकार सीमा से अधिक है",
                "JSON file too large. Remove unnecessary schedules or split data."
        ));

        // Refund Errors (ITR-REFUND-xxx)
        ERROR_MAP.put("ITR-REFUND-001", new ErrorDetail(
                "Refund amount calculation mismatch",
                "रिफंड राशि गणना बेमेल",
                "Verify: Total tax paid - Tax liability. Include TDS, advance tax, self-assessment tax."
        ));

        ERROR_MAP.put("ITR-REFUND-002", new ErrorDetail(
                "Bank account details missing for refund",
                "रिफंड के लिए बैंक खाता विवरण गुम है",
                "Add bank details in 'Refund' section. Pre-validate account before filing."
        ));

        ERROR_MAP.put("ITR-REFUND-003", new ErrorDetail(
                "Refund re-issue request rejected",
                "रिफंड पुनः जारी करने का अनुरोध अस्वीकृत",
                "Contact CPC Bangalore if refund not received in 60 days: cpcitrrefund@incometax.gov.in"
        ));

        ERROR_MAP.put("ITR-REFUND-004", new ErrorDetail(
                "Pre-validated bank account not found",
                "पूर्व-सत्यापित बैंक खाता नहीं मिला",
                "Bank account must be pre-validated. Go to 'My Bank Accounts' → Add/Verify account."
        ));

        ERROR_MAP.put("ITR-REFUND-005", new ErrorDetail(
                "Refund held pending verification",
                "रिफंड सत्यापन लंबित है",
                "E-verify your return within 30 days to process refund."
        ));

        // Revised Return Errors (ITR-REV-xxx)
        ERROR_MAP.put("ITR-REV-001", new ErrorDetail(
                "Original acknowledgement number not found",
                "मूल पावती संख्या नहीं मिली",
                "Enter correct acknowledgement number of original return. Format: PAN + 9 digits."
        ));

        ERROR_MAP.put("ITR-REV-002", new ErrorDetail(
                "Original return not filed, cannot revise",
                "मूल रिटर्न दाखिल नहीं किया गया, संशोधित नहीं कर सकते",
                "You can only revise an already filed return. File belated return instead."
        ));

        ERROR_MAP.put("ITR-REV-003", new ErrorDetail(
                "Revision period expired (Assessment year ended)",
                "संशोधन अवधि समाप्त हो गई (निर्धारण वर्ष समाप्त)",
                "Cannot revise after Dec 31st of AY. File updated return u/s 139(8A) if eligible."
        ));

        ERROR_MAP.put("ITR-REV-004", new ErrorDetail(
                "Assessment already completed, cannot revise",
                "निर्धारण पहले ही पूरा हो चुका है, संशोधित नहीं किया जा सकता",
                "File updated return u/s 139(8A) within 24 months from end of AY."
        ));

        ERROR_MAP.put("ITR-REV-005", new ErrorDetail(
                "Original filing date format incorrect",
                "मूल फाइलिंग तिथि प्रारूप गलत है",
                "Date must be in DD-MM-YYYY format (e.g., 20-07-2025)."
        ));

        // Updated Return Errors (ITR-UPD-xxx)
        ERROR_MAP.put("ITR-UPD-001", new ErrorDetail(
                "Updated return window closed (24 months expired)",
                "अद्यतन रिटर्न विंडो बंद (24 महीने समाप्त)",
                "Updated return can only be filed within 24 months from end of AY."
        ));

        ERROR_MAP.put("ITR-UPD-002", new ErrorDetail(
                "Cannot reduce income in updated return",
                "अद्यतन रिटर्न में आय कम नहीं की जा सकती",
                "Updated return cannot show lower income than assessed amount."
        ));

        ERROR_MAP.put("ITR-UPD-003", new ErrorDetail(
                "Additional tax payment pending",
                "अतिरिक्त कर भुगतान लंबित है",
                "Pay additional tax (25% or 50%) + interest before filing updated return."
        ));

        ERROR_MAP.put("ITR-UPD-004", new ErrorDetail(
                "Prosecution proceedings initiated, cannot file updated return",
                "अभियोजन कार्यवाही शुरू, अद्यतन रिटर्न दाखिल नहीं किया जा सकता",
                "Updated return not allowed if prosecution started. Consult CA/tax lawyer."
        ));

        // Common Technical Errors (ITR-SYS-xxx)
        ERROR_MAP.put("ITR-SYS-001", new ErrorDetail(
                "Portal under maintenance",
                "पोर्टल रखरखाव के तहत",
                "IT portal down for maintenance. Try after 2-3 hours or check portal status."
        ));

        ERROR_MAP.put("ITR-SYS-002", new ErrorDetail(
                "Network timeout error",
                "नेटवर्क टाइमआउट त्रुटि",
                "Slow internet connection. Try again with stable connection."
        ));

        ERROR_MAP.put("ITR-SYS-003", new ErrorDetail(
                "Server error (500)",
                "सर्वर त्रुटि (500)",
                "Portal server issue. Wait 30 minutes and retry."
        ));

        ERROR_MAP.put("ITR-SYS-004", new ErrorDetail(
                "File upload failed",
                "फ़ाइल अपलोड विफल",
                "Ensure JSON file size < 5MB and format is correct. Retry upload."
        ));

        ERROR_MAP.put("ITR-SYS-005", new ErrorDetail(
                "Rate limit exceeded",
                "दर सीमा पार हो गई",
                "Too many requests. Wait 15 minutes before trying again."
        ));

        // AIS/TIS Errors (ITR-AIS-xxx)
        ERROR_MAP.put("ITR-AIS-001", new ErrorDetail(
                "AIS data not available",
                "एआईएस डेटा उपलब्ध नहीं है",
                "AIS data may not be updated yet. Wait 24 hours or file without AIS pre-fill."
        ));

        ERROR_MAP.put("ITR-AIS-002", new ErrorDetail(
                "TIS-26AS mismatch",
                "टीआईएस-26एएस बेमेल",
                "Discrepancies between TIS and 26AS. Use 26AS data as primary source."
        ));

        ERROR_MAP.put("ITR-AIS-003", new ErrorDetail(
                "Unreconciled entries in AIS",
                "एआईएस में असंगत प्रविष्टियां",
                "Review AIS and mark incorrect entries as 'Not belonging to me'. Provide feedback."
        ));

        ERROR_MAP.put("ITR-AIS-004", new ErrorDetail(
                "High-value transaction not explained",
                "उच्च मूल्य लेनदेन की व्याख्या नहीं की गई",
                "SFT (Statement of Financial Transaction) requires explanation. Add source of funds."
        ));

        // Form 16 Errors (ITR-F16-xxx)
        ERROR_MAP.put("ITR-F16-001", new ErrorDetail(
                "Form 16 not uploaded by employer",
                "नियोक्ता द्वारा फॉर्म 16 अपलोड नहीं किया गया",
                "Download Form 16 from TRACES portal using your PAN. Contact employer if missing."
        ));

        ERROR_MAP.put("ITR-F16-002", new ErrorDetail(
                "Form 16 Part A and Part B mismatch",
                "फॉर्म 16 भाग ए और भाग बी बेमेल",
                "Verify TAN, salary breakup, and TDS. Contact employer for corrected Form 16."
        ));

        ERROR_MAP.put("ITR-F16-003", new ErrorDetail(
                "Multiple Form 16 from different employers",
                "विभिन्न नियोक्ताओं से एकाधिक फॉर्म 16",
                "Add all Form 16 separately. Combine salary and TDS from all employers."
        ));

        ERROR_MAP.put("ITR-F16-004", new ErrorDetail(
                "Form 16 TDS not reflecting in 26AS",
                "फॉर्म 16 टीडीएस 26एएस में नहीं दिख रहा",
                "Employer may not have deposited TDS. Check with employer or wait for quarterly update."
        ));

        // Capital Gains Errors (ITR-CG-xxx)
        ERROR_MAP.put("ITR-CG-001", new ErrorDetail(
                "LTCG exemption u/s 54/54EC/54F not properly claimed",
                "धारा 54/54EC/54F के तहत एलटीसीजी छूट ठीक से दावा नहीं की गई",
                "For exemption, invest in new house (54), NHAI/REC bonds (54EC), or meet 54F conditions."
        ));

        ERROR_MAP.put("ITR-CG-002", new ErrorDetail(
                "STT not paid, cannot claim beneficial LTCG rate",
                "एसटीटी का भुगतान नहीं किया गया, लाभकारी एलटीसीजी दर का दावा नहीं कर सकते",
                "10%/12.5% LTCG rate only for STT-paid transactions. Use 20% with indexation otherwise."
        ));

        ERROR_MAP.put("ITR-CG-003", new ErrorDetail(
                "Grandfathering calculation incorrect",
                "ग्रैंडफादरिंग गणना गलत है",
                "For shares bought before 31-Jan-2018, use higher of: Purchase price or FMV on 31-Jan-2018."
        ));

        ERROR_MAP.put("ITR-CG-004", new ErrorDetail(
                "LTCG exemption of ₹1.25L already exceeded",
                "₹1.25एल की एलटीसीजी छूट पहले ही पार हो गई",
                "LTCG exemption of ₹1.25L (earlier ₹1L) is lifetime limit, not per transaction."
        ));

        ERROR_MAP.put("ITR-CG-005", new ErrorDetail(
                "Capital gains schedule not filled correctly",
                "पूंजीगत लाभ अनुसूची सही ढंग से नहीं भरी गई",
                "Use Schedule CG for STCG/LTCG. Use Schedule 112A for equity LTCG. Attach broker statement."
        ));

        // Business Income Errors (ITR-BUS-xxx)
        ERROR_MAP.put("ITR-BUS-001", new ErrorDetail(
                "Books of account not maintained for turnover > ₹25L",
                "₹25एल से अधिक टर्नओवर के लिए खातों की किताबें नहीं रखी गई",
                "Mandatory for turnover >₹25L. File ITR-3 with Balance Sheet and P&L."
        ));

        ERROR_MAP.put("ITR-BUS-002", new ErrorDetail(
                "Tax audit report not uploaded (turnover > ₹1Cr)",
                "कर लेखापरीक्षा रिपोर्ट अपलोड नहीं की गई (टर्नओवर > ₹1करोड़)",
                "Mandatory audit if turnover >₹1Cr. Upload Form 3CB-3CD before filing ITR."
        ));

        ERROR_MAP.put("ITR-BUS-003", new ErrorDetail(
                "Presumptive taxation opted but turnover exceeds ₹2Cr",
                "अनुमानित कराधान का विकल्प चुना गया लेकिन टर्नओवर ₹2करोड़ से अधिक है",
                "Presumptive taxation (44AD) only for turnover ≤₹2Cr. File regular ITR-3."
        ));

        ERROR_MAP.put("ITR-BUS-004", new ErrorDetail(
                "GST returns not filed, ITR may be rejected",
                "जीएसटी रिटर्न दाखिल नहीं किया गया, आईटीआर खारिज किया जा सकता है",
                "File pending GST returns. IT department cross-checks with GST data."
        ));

        ERROR_MAP.put("ITR-BUS-005", new ErrorDetail(
                "44ADA not applicable for goods business",
                "44एडीए माल व्यापार के लिए लागू नहीं है",
                "44ADA only for professionals (CA, doctor, lawyer, etc.). Use 44AD for goods."
        ));

        // Salary Errors (ITR-SAL-xxx)
        ERROR_MAP.put("ITR-SAL-001", new ErrorDetail(
                "Standard deduction of ₹50,000 not auto-populated",
                "₹50,000 की मानक कटौती स्वतः भरी नहीं गई",
                "Standard deduction is automatic for salary. Check ITR utility version."
        ));

        ERROR_MAP.put("ITR-SAL-002", new ErrorDetail(
                "Professional tax deduction exceeds ₹2,500",
                "व्यावसायिक कर कटौती ₹2,500 से अधिक है",
                "Annual professional tax usually ₹2,000-₹2,500. Check Form 16."
        ));

        ERROR_MAP.put("ITR-SAL-003", new ErrorDetail(
                "Entertainment allowance claimed (not applicable post 2018)",
                "मनोरंजन भत्ता दावा किया गया (2018 के बाद लागू नहीं)",
                "Entertainment allowance abolished from 2018-19. Don't claim."
        ));

        ERROR_MAP.put("ITR-SAL-004", new ErrorDetail(
                "Salary from multiple employers not combined correctly",
                "कई नियोक्ताओं से वेतन सही ढंग से संयुक्त नहीं किया गया",
                "Add salary from all employers separately. Combine total for tax calculation."
        ));

        // Crypto/VDA Errors (ITR-VDA-xxx)
        ERROR_MAP.put("ITR-VDA-001", new ErrorDetail(
                "VDA income not reported (AIS shows crypto transactions)",
                "वीडीए आय रिपोर्ट नहीं की गई (एआईएस में क्रिप्टो लेनदेन दिखाई देता है)",
                "Crypto/VDA income taxable @ 30% flat. Report in Schedule VDA. Cannot set off losses."
        ));

        ERROR_MAP.put("ITR-VDA-002", new ErrorDetail(
                "VDA loss claimed as offset (not allowed)",
                "वीडीए हानि को समायोजन के रूप में दावा किया गया (अनुमति नहीं है)",
                "VDA losses CANNOT be set off against any income. Section 115BBH is strict."
        ));

        ERROR_MAP.put("ITR-VDA-003", new ErrorDetail(
                "VDA deduction claimed incorrectly",
                "वीडीए कटौती गलत तरीके से दावा की गई",
                "Only cost of acquisition allowed. No other deduction (80C, 80D, etc.) on VDA income."
        ));

        ERROR_MAP.put("ITR-VDA-004", new ErrorDetail(
                "1% TDS on VDA not accounted",
                "वीडीए पर 1% टीडीएस का हिसाब नहीं",
                "1% TDS u/s 194S deducted by exchanges. Include in TDS credit. Check Form 26AS."
        ));

        // Foreign Income/Asset Errors (ITR-FA-xxx)
        ERROR_MAP.put("ITR-FA-001", new ErrorDetail(
                "Schedule FA (Foreign Assets) not filled",
                "अनुसूची एफए (विदेशी संपत्ति) नहीं भरी गई",
                "Mandatory to disclose foreign assets/income. Even if nil, mark 'Not Applicable'."
        ));

        ERROR_MAP.put("ITR-FA-002", new ErrorDetail(
                "Foreign income not reported (DTAA required)",
                "विदेशी आय रिपोर्ट नहीं की गई (डीटीएए आवश्यक)",
                "Report foreign income. Claim relief u/s 90/91 or DTAA. File Form 67 for FTC."
        ));

        ERROR_MAP.put("ITR-FA-003", new ErrorDetail(
                "ESOP/RSU from foreign company - perquisite not reported",
                "विदेशी कंपनी से ईएसओपी/आरएसयू - परिलब्धि रिपोर्ट नहीं की गई",
                "ESOP/RSU taxed at vest (perquisite) and at sale (capital gains). Report both."
        ));

        ERROR_MAP.put("ITR-FA-004", new ErrorDetail(
                "Form 67 not filed for foreign tax credit",
                "विदेशी कर क्रेडिट के लिए फॉर्म 67 दाखिल नहीं किया गया",
                "File Form 67 BEFORE ITR to claim foreign tax credit. Attach W-2, 1099, etc."
        ));

        // Penalty/Notice Errors (ITR-NOTICE-xxx)
        ERROR_MAP.put("ITR-NOTICE-001", new ErrorDetail(
                "Defective return notice u/s 139(9)",
                "धारा 139(9) के तहत दोषपूर्ण रिटर्न नोटिस",
                "Respond within 15 days with corrections. Check e-Proceeding section in portal."
        ));

        ERROR_MAP.put("ITR-NOTICE-002", new ErrorDetail(
                "Notice u/s 143(1) - Income tax refund adjustment",
                "धारा 143(1) के तहत नोटिस - आयकर रिफंड समायोजन",
                "Minor adjustments by CPC. Check intimation for refund/demand. File rectification if incorrect."
        ));

        ERROR_MAP.put("ITR-NOTICE-003", new ErrorDetail(
                "Notice u/s 148 - Income escaped assessment",
                "धारा 148 के तहत नोटिस - आय निर्धारण से बच गई",
                "Department found unreported income. Respond within 30 days. Consult CA immediately."
        ));

        ERROR_MAP.put("ITR-NOTICE-004", new ErrorDetail(
                "Advance tax short payment - Interest u/s 234C",
                "अग्रिम कर कम भुगतान - धारा 234सी के तहत ब्याज",
                "Interest @ 1% per month on shortfall. Pay remaining advance tax before year-end."
        ));

        // Generic/Utility Errors
        ERROR_MAP.put("ITR-UTIL-111", new ErrorDetail(
                "TDS mismatch in salary - 26AS vs Form 16",
                "वेतन में टीडीएस बेमेल - 26एएस बनाम फॉर्म 16",
                "Download latest Form 26AS and update TDS amounts. Contact employer if mismatch persists."
        ));

        ERROR_MAP.put("ITR-UTIL-222", new ErrorDetail(
                "Return processing delayed - intimation pending",
                "रिटर्न प्रसंस्करण में देरी - सूचना लंबित",
                "CPC takes 60-90 days to process. Check status at: https://www.incometax.gov.in → View Returns"
        ));

        ERROR_MAP.put("ITR-UTIL-333", new ErrorDetail(
                "DSC (Digital Signature Certificate) expired or invalid",
                "डीएससी (डिजिटल हस्ताक्षर प्रमाणपत्र) समाप्त हो गया या अमान्य है",
                "Renew DSC if expired. For individuals, use Aadhaar OTP instead of DSC."
        ));

        ERROR_MAP.put("ITR-UTIL-444", new ErrorDetail(
                "Income mismatch: AIS vs ITR",
                "आय बेमेल: एआईएस बनाम आईटीआर",
                "Download AIS and compare with your ITR. Explain discrepancies or revise return."
        ));

        ERROR_MAP.put("ITR-UTIL-555", new ErrorDetail(
                "Multiple PAN cards detected - deactivation required",
                "कई पैन कार्ड का पता चला - निष्क्रियकरण आवश्यक",
                "Surrender duplicate PAN immediately at https://www.tin-nsdl.com"
        ));

        ERROR_MAP.put("ITR-UTIL-666", new ErrorDetail(
                "PAN-Aadhaar linking pending (deadline passed)",
                "पैन-आधार लिंकिंग लंबित (समय सीमा बीत चुकी)",
                "Link immediately at: https://eportal.incometax.gov.in/iec/foservices/#/pre-login/link-aadhaar"
        ));

        ERROR_MAP.put("ITR-UTIL-777", new ErrorDetail(
                "Return filed but not e-verified",
                "रिटर्न दाखिल किया गया लेकिन ई-सत्यापित नहीं",
                "E-verify within 30 days using Aadhaar OTP, Netbanking, or send signed ITR-V to CPC."
        ));

        ERROR_MAP.put("ITR-UTIL-888", new ErrorDetail(
                "Challan 280 payment not reflecting in portal",
                "चालान 280 भुगतान पोर्टल में नहीं दिख रहा",
                "Wait 24-48 hours. If not reflected, contact TIN-NSDL with BSR code and challan serial no."
        ));

        ERROR_MAP.put("ITR-UTIL-999", new ErrorDetail(
                "Unable to file - Previous year return not filed",
                "दाखिल करने में असमर्थ - पिछले वर्ष का रिटर्न दाखिल नहीं किया गया",
                "File pending returns for all previous years first. Belated returns can be filed."
        ));

        // Additional specific errors
        ERROR_MAP.put("INVALID_JSON", new ErrorDetail(
                "Invalid ITR JSON structure",
                "अमान्य आईटीआर JSON संरचना",
                "JSON malformed or corrupted. Regenerate ITR using TaxRakshak or official utility."
        ));

        ERROR_MAP.put("DUPLICATE_FILING", new ErrorDetail(
                "Duplicate ITR filing detected",
                "डुप्लिकेट आईटीआर फाइलिंग का पता चला",
                "You already filed ITR for this AY. File revised return instead."
        ));

        ERROR_MAP.put("SERVER_BUSY", new ErrorDetail(
                "IT portal server busy - high traffic",
                "आईटी पोर्टल सर्वर व्यस्त - उच्च ट्रैफ़िक",
                "Try during off-peak hours (early morning or late evening). Avoid last-minute filing."
        ));

        ERROR_MAP.put("UNAUTHORIZED_ACCESS", new ErrorDetail(
                "Unauthorized access - Invalid authentication token",
                "अनधिकृत पहुंच - अमान्य प्रमाणीकरण टोकन",
                "Your session expired or token invalid. Logout and login again."
        ));
    }

    /**
     * Get user-friendly error message
     */
    public static ErrorDetail getErrorDetail(String errorCode) {
        if (errorCode == null) {
            return getDefaultError();
        }

        return ERROR_MAP.getOrDefault(errorCode.toUpperCase(), getDefaultError());
    }

    /**
     * Default error for unknown codes
     */
    private static ErrorDetail getDefaultError() {
        return new ErrorDetail(
                "An error occurred while processing your request",
                "आपका अनुरोध संसाधित करते समय एक त्रुटि हुई",
                "Please try again later or contact support at https://www.incometax.gov.in/iec/foportal/"
        );
    }

    /**
     * Check if error code exists
     */
    public static boolean hasErrorCode(String errorCode) {
        return errorCode != null && ERROR_MAP.containsKey(errorCode.toUpperCase());
    }

    /**
     * Get all error codes
     */
    public static java.util.Set<String> getAllErrorCodes() {
        return ERROR_MAP.keySet();
    }

    /**
     * Error detail DTO
     */
    @Data
    @AllArgsConstructor
    public static class ErrorDetail {
        private String messageEnglish;
        private String messageHindi;
        private String suggestedFix;

        public String getFormattedMessage() {
            return String.format("%s | %s\n\n💡 Suggested Fix: %s",
                    messageEnglish, messageHindi, suggestedFix);
        }

        public String getFormattedMessageShort() {
            return String.format("%s\n%s",
                    messageEnglish, suggestedFix);
        }
    }
}

