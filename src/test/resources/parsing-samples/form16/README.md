# Form-16 Sample PDFs for Testing

This directory contains **anonymized** Form-16 PDFs from various Indian companies for testing the parsing service.

## ⚠️ IMPORTANT - Privacy & Legal

- **All PDFs must be anonymized** before adding
- Remove all PII: Names, PANs, TANs, Addresses, Account Numbers
- Replace with dummy values: ABCDE1234F, DELM12345E, etc.
- Only use public samples or create mock PDFs

## 📁 Expected Files

Place the following **anonymized** Form-16 PDFs here:

### Digital Form-16 PDFs (Text Layer Present)
1. `form16_tcs_digital.pdf` - TCS employee Form-16
2. `form16_infosys_digital.pdf` - Infosys employee Form-16
3. `form16_wipro_digital.pdf` - Wipro employee Form-16
4. `form16_cognizant_digital.pdf` - Cognizant employee Form-16
5. `form16_hcl_digital.pdf` - HCL Technologies Form-16
6. `form16_techmahindra_digital.pdf` - Tech Mahindra Form-16
7. `form16_accenture_digital.pdf` - Accenture employee Form-16
8. `form16_capgemini_digital.pdf` - Capgemini employee Form-16
9. `form16_amazon_digital.pdf` - Amazon India employee Form-16
10. `form16_google_digital.pdf` - Google India employee Form-16

### Scanned Form-16 PDFs (OCR Required)
11. `form16_scanned_sample.pdf` - Scanned Form-16 for OCR testing

### Edge Cases
12. `form16_high_income.pdf` - Form-16 with income >₹50L (surcharge applicable)
13. `form16_no_deductions.pdf` - Form-16 with no Chapter VI-A deductions
14. `form16_max_deductions.pdf` - Form-16 with maximum deductions
15. `form16_part_a_only.pdf` - Only Part A available

## 🔧 How to Generate Mock Form-16 PDFs

If you don't have real samples, you can:

1. Use **IT Department's Form-16 Template**
2. Fill with **dummy data**:
   - Employee PAN: ABCDE1234F
   - Employer TAN: DELM12345E
   - Name: JOHN DOE
   - Address: 123 Test Street, Bangalore 560001
   - Random but realistic amounts

3. Tools to create PDFs:
   - Adobe Acrobat
   - Google Docs → PDF
   - Excel Form-16 Generator (various online tools)

## 📊 Test Coverage

The integration tests expect:
- ✅ At least 10 different company formats
- ✅ Mix of digital and scanned PDFs
- ✅ Various income levels (₹5L to ₹1Cr+)
- ✅ Different deduction scenarios
- ✅ Edge cases (high income, no deductions, etc.)

## 🚀 Running Tests

```bash
# Run all Form-16 tests
mvn test -Dtest=Form16ParsingIntegrationTest

# Run specific test
mvn test -Dtest=Form16ParsingIntegrationTest#shouldParseDigitalForm16_TCS
```

## 📝 Adding New Samples

1. Anonymize the PDF completely
2. Name it descriptively: `form16_<company>_<type>.pdf`
3. Add corresponding test in `Form16ParsingIntegrationTest.java`
4. Verify 100% field extraction for digital PDFs
5. Verify >95% for scanned PDFs

## 🎯 Validation Criteria

Each Form-16 should extract:
- ✅ Employee PAN (10 chars, format: AAAAA9999A)
- ✅ Employer TAN (10 chars, format: AAAA99999A)
- ✅ Financial Year & Assessment Year
- ✅ Gross Salary (>0)
- ✅ Total TDS Deducted
- ✅ Section 80C deductions
- ✅ Other Chapter VI-A deductions
- ✅ Confidence score ≥75% (digital) or ≥60% (scanned)

---

**Status**: ⚠️ Sample PDFs need to be added manually by the developer.

For legal and privacy reasons, this repository does not include actual Form-16 PDFs.

