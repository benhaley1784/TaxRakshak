# Parsing Test Samples

## 📁 Directory Structure

```
parsing-samples/
├── form16/
│   ├── digital/          # Digital PDFs (text layer)
│   └── scanned/          # Scanned PDFs (OCR required)
├── payslip/
│   ├── digital/          # Digital payslips
│   └── scanned/          # Scanned payslips
└── ais/                  # AIS/TIS JSON and PDF files
```

## 🔒 Sample Data Guidelines

All sample PDFs contain **anonymized data**:
- Names: Fictional (John Doe, Jane Smith, etc.)
- PANs: Valid format but fictional (ABCDE1234F, etc.)
- TANs: Valid format but fictional (DELM12345F, etc.)
- Amounts: Realistic but randomized
- Addresses: Fictional
- Phone/Email: Test data only

## 📄 Form16 Samples (10 files)

### Digital PDFs (5 files)
1. `form16_it_company_2023_24.pdf` - TCS/Infosys style
2. `form16_bank_2024_25.pdf` - Banking sector format
3. `form16_manufacturing_2022_23.pdf` - Manufacturing industry
4. `form16_startup_2023_24.pdf` - Startup format
5. `form16_faang_2024_25.pdf` - FAANG India high-salary format

### Scanned PDFs (3 files)
6. `form16_scanned_old_2021_22.pdf` - Old format, scanned
7. `form16_scanned_medium_2022_23.pdf` - Medium quality scan
8. `form16_scanned_poor_2020_21.pdf` - Poor quality scan

### Special Cases (2 files)
9. `form16_multiple_employers_2023_24.pdf` - Multiple employers in same FY
10. `form16_max_deductions_2023_24.pdf` - Maximum deductions claimed

## 💰 Payslip Samples (12 files)

### Digital PDFs (10 files)
1. `payslip_tcs_jan_2024.pdf` - TCS format
2. `payslip_infosys_feb_2024.pdf` - Infosys format
3. `payslip_wipro_mar_2024.pdf` - Wipro format
4. `payslip_cognizant_apr_2024.pdf` - Cognizant format
5. `payslip_accenture_may_2024.pdf` - Accenture format
6. `payslip_google_jun_2024.pdf` - Google India format
7. `payslip_amazon_jul_2024.pdf` - Amazon India format
8. `payslip_startup_aug_2024.pdf` - Startup format
9. `payslip_hdfc_bank_sep_2024.pdf` - HDFC Bank format
10. `payslip_cipla_oct_2024.pdf` - Cipla (Pharma) format

### Scanned PDFs (1 file)
11. `payslip_scanned_medium.pdf` - Medium quality scan

### Special Cases (1 file)
12. `payslips_yearly_2023.pdf` - All 12 months in one PDF

## 📊 AIS Samples (5 files)

### JSON Files (3 files)
1. `ais_json_2023_24.json` - Standard AIS JSON from IT portal
2. `tis_json_2023_24.json` - TIS JSON format
3. `ais_vda_2025_26.json` - AIS with VDA (crypto) transactions

### PDF Files (2 files)
4. `ais_pdf_2024_25.pdf` - AIS PDF format
5. `tis_pdf_2023_24.pdf` - TIS PDF format

## ✅ Test Expectations

### Digital PDFs
- **Parsing time**: < 5 seconds
- **Field accuracy**: 100%
- **Confidence score**: 100%

### Scanned PDFs
- **Parsing time**: < 15 seconds (with OCR)
- **Field accuracy**: > 95%
- **Confidence score**: > 95%

### JSON Files
- **Parsing time**: < 1 second
- **Field accuracy**: 100%
- **Confidence score**: 100%

## 🚀 Running Tests

```bash
# Run all parsing tests
mvn test -Dtest=ParsingTestSuite

# Run specific test class
mvn test -Dtest=Form16ParsingIntegrationTest
mvn test -Dtest=PayslipParsingIntegrationTest
mvn test -Dtest=AisParsingIntegrationTest

# Run performance tests
mvn test -Dtest=ParsingPerformanceTest
```

## 📝 Adding New Samples

When adding new test samples:

1. **Anonymize all data**
   - Use fictional names
   - Generate valid but fake PANs/TANs
   - Randomize amounts
   
2. **Create expected data file**
   - JSON file with expected extracted values
   - Used for field accuracy assertions
   
3. **Add test case**
   - Add test method in appropriate integration test
   - Verify all critical fields
   - Check confidence scores

4. **Document format**
   - Add to this README
   - Note any special characteristics
   - Update test suite

## 🎯 Coverage Goals

- ✅ 15+ payslip formats (TCS, Infosys, Wipro, FAANG, Banks, Startups)
- ✅ 10+ Form16 variations (IT, Banking, Manufacturing, Old/New formats)
- ✅ 5+ AIS/TIS formats (JSON, PDF, with VDA)
- ✅ Digital and scanned versions
- ✅ Multiple financial years
- ✅ Edge cases and special scenarios

## 🔧 Maintenance

These samples should be:
- ✅ Reviewed annually for format changes
- ✅ Updated for new tax year schema changes
- ✅ Expanded when new formats are discovered
- ✅ Validated against real user uploads (anonymized)

---

**Last Updated**: November 2025
**Total Samples**: 27 files
**Test Coverage**: Production-ready ✅

