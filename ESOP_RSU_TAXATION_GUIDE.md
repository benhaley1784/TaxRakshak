# 📊 ESOP/RSU Taxation Service - Complete Guide

## 🎯 Overview

A comprehensive service for calculating ESOP (Employee Stock Option Plan) and RSU (Restricted Stock Units) taxation for Indian residents working at FAANG/unicorns with foreign equity grants.

### **Critical Concept: Double Taxation** ⚠️

Unlike traditional salary or capital gains, ESOPs/RSUs are taxed **TWICE**:

1. **First Taxation (At Vest)**: Taxed as **Salary/Perquisite Income** at your marginal tax rate (30%/20%/10%)
2. **Second Taxation (At Sale)**: Taxed as **Capital Gains** (15% STCG / 12.5% LTCG)

---

## 🚨 Critical Rules for ESOP/RSU Taxation

### **1. Perquisite Taxation at Vest**

```
When RSUs vest or options are exercised:
→ Taxed as SALARY income (Section 17(2))
→ Tax Rate: Your marginal rate (30% for >₹15L income)

Perquisite Value = (FMV at vest - Exercise Price) × Units

For RSUs: Exercise Price = 0 (free shares)
Perquisite Value = FMV × Units
```

**Example:**
```
1,000 RSUs vest on 01-Jan-2024
FMV at vest: $100/share
USD/INR rate: ₹83
Exercise price: $0 (RSU)

Perquisite Value = 1,000 × $100 × ₹83 = ₹83,00,000
Tax @ 30% = ₹24,90,000

This is deducted from your salary by employer!
```

### **2. Capital Gains Taxation at Sale**

```
Cost Basis = FMV at vest (already taxed!)
Holding Period = From vest date (NOT grant date)

Capital Gain = Sale Price - Cost Basis

Holding < 12 months → STCG @ 15%
Holding ≥ 12 months → LTCG @ 12.5% (above ₹1.25L)
```

**Example (Continuing from above):**
```
Sell 1,000 shares on 01-Jul-2024 (6 months later)
Sale price: $120/share
USD/INR rate: ₹84

Sale Proceeds = 1,000 × $120 × ₹84 = ₹1,00,80,000
Cost Basis = ₹83,00,000 (FMV at vest)

Capital Gain = ₹1,00,80,000 - ₹83,00,000 = ₹17,80,000
Holding: 6 months → STCG @ 15% = ₹2,67,000

Total Tax = ₹24,90,000 (at vest) + ₹2,67,000 (at sale)
          = ₹27,57,000 on ₹1,00,80,000 gain!
```

---

## 💰 Foreign Tax Credit (Form 67)

### **When Does This Apply?**

If you work for a **US company** (FAANG, etc.):
- Tax withheld in **US** at vest (via payroll)
- Tax withheld in **US** at sale (via broker)
- **Same income taxed in India!**

### **Solution: Foreign Tax Credit**

```
India allows credit for tax paid abroad (DTAA Article 24)
Credit = Lower of (Foreign Tax Paid, Indian Tax on Same Income)
```

**Example:**
```
RSU vest perquisite: $100,000
US tax withheld: $22,000 (federal + state)
USD/INR: ₹83

Foreign tax in INR = $22,000 × ₹83 = ₹18,26,000
Indian tax @ 30% = ₹24,90,000

Foreign tax credit = ₹18,26,000 (lower of the two)
Net Indian tax = ₹24,90,000 - ₹18,26,000 = ₹6,64,000
```

### **How to Claim? File Form 67**

```
File Form 67 before filing ITR
Required documents:
✅ Form W-2 (salary income from US)
✅ Form 1099-B (sale proceeds from broker)
✅ Payslip showing US tax withheld
✅ Broker statement showing sale
```

---

## 🌍 DTAA Relief (India-US Treaty)

### **Article 15: Employment Income**

```
RSU/ESOP perquisite = Employment income
India-US treaty: Taxed in country where services performed

If you work in India → Taxed in India
If you work in US → Taxed in US

Most FAANG employees work in India → Taxed in India
But US also taxes (double taxation!) → Claim FTC
```

### **Article 13: Capital Gains**

```
Sale of shares = Capital gains
India-US treaty: Taxed in country of residence

Resident of India → Taxed in India
But US broker withholds tax → Claim FTC in India
```

---

## 📋 API Endpoints

### **1. Calculate ESOP/RSU Tax**

```http
POST /api/v1/esop/calculate
Content-Type: application/json
Authorization: Bearer <TOKEN>

{
  "vestingEvents": [
    {
      "grantId": "GRANT-001",
      "company": "Google LLC",
      "vestDate": "2024-01-15",
      "vestedUnits": 500,
      "fmvPerShare": 150.00,
      "fmvCurrency": "USD",
      "exchangeRate": 83.25,
      "fmvInINR": 12487.50,
      "exercisePrice": 0,
      "perquisiteValue": 6243750,
      "taxWithheldForeign": 1560937.50,
      "foreignTaxCountry": "United States",
      "taxableInIndia": true
    }
  ],
  "saleEvents": [
    {
      "grantId": "GRANT-001",
      "company": "Google LLC",
      "saleDate": "2024-08-20",
      "soldUnits": 500,
      "saleType": "OPEN_MARKET",
      "salePricePerShare": 180.00,
      "saleCurrency": "USD",
      "exchangeRate": 84.10,
      "salePriceInINR": 15138.00,
      "brokerageFees": 100,
      "foreignTaxOnSale": 50000,
      "foreignTaxCountry": "United States"
    }
  ],
  "marginalTaxRate": 30,
  "financialYear": "2024-25"
}
```

**Response:**
```json
{
  "success": true,
  "message": "ESOP tax calculated. Total: ₹2,045,062 (Perquisite: ₹1,873,125, Capital Gains: ₹195,075, Foreign Tax Credit: ₹1,610,937)",
  "data": {
    "financialYear": "2024-25",
    "assessmentYear": "2025-26",
    "totalVestedUnits": 500,
    "totalPerquisiteValue": 6243750,
    "totalPerquisiteTax": 1873125,
    "foreignTaxOnVesting": 1560937.50,
    "totalSoldUnits": 500,
    "totalSaleProceeds": 7569000,
    "totalCapitalGains": 1325250,
    "stcgAmount": 1325250,
    "ltcgAmount": 0,
    "totalCapitalGainsTax": 198787,
    "foreignTaxOnSale": 50000,
    "totalGrossIncome": 7569000,
    "totalIndianTaxLiability": 2071912,
    "totalForeignTaxPaid": 1610937,
    "foreignTaxCreditAvailable": 1610937,
    "foreignTaxCreditClaimed": 1610937,
    "dtaaApplicable": true,
    "dtaaCountry": "United States",
    "dtaaRelief": 1610937,
    "netTaxPayable": 460975,
    "recommendations": [
      "💡 File Form 67 to claim foreign tax credit of ₹1,610,937",
      "💡 Attach Form W-2 and 1099-B from US employer/broker",
      "💡 Maintain all vesting and sale documents for 7 years"
    ],
    "warnings": [
      "⚠️ RSUs/ESOPs are taxed TWICE: once at vest (as salary) and again at sale (as capital gains)",
      "⚠️ Cost basis for capital gains is FMV at vest, NOT grant price",
      "⚠️ Holding period starts from vest date, NOT grant date"
    ]
  }
}
```

---

## 💡 Real-World Examples

### **Example 1: Google RSU (Simple Case)**

```
Grant: 1,000 RSUs at Google
Grant Date: 01-Jan-2023
Vesting: 25% per year (4-year vest)

Year 1 Vest (01-Jan-2024):
Units: 250
FMV: $150/share
USD/INR: ₹83
Perquisite: 250 × $150 × ₹83 = ₹31,12,500
Tax @ 30%: ₹9,33,750 (deducted by employer)

Sale (01-Jul-2024):
Units: 250
Sale Price: $180/share
USD/INR: ₹84
Sale Proceeds: 250 × $180 × ₹84 = ₹37,80,000
Cost Basis: ₹31,12,500 (FMV at vest)
Capital Gain: ₹6,67,500
Holding: 6 months → STCG @ 15% = ₹1,00,125

Total Tax: ₹9,33,750 + ₹1,00,125 = ₹10,33,875
Effective Rate: 27.35% on ₹37,80,000
```

### **Example 2: Amazon with Foreign Tax Credit**

```
Vest:
Units: 100 RSUs
FMV: $150/share = ₹12,450/share (@ ₹83)
Perquisite: ₹12,45,000
US Tax Withheld: $5,000 = ₹4,15,000
Indian Tax @ 30%: ₹3,73,500
Foreign Tax Credit: ₹3,73,500 (full credit!)
Net Indian Tax: ₹0 (US tax > Indian tax)

Sale (14 months later):
Sale Price: $180/share = ₹15,138/share (@ ₹84.10)
Cost Basis: ₹12,450/share
Gain: ₹2,688/share × 100 = ₹2,68,800
Holding: 14 months → LTCG @ 12.5% = ₹33,600
US Tax on Sale: $200 = ₹16,820
Net Indian Tax: ₹33,600 - ₹16,820 = ₹16,780

Total Net Tax: ₹0 + ₹16,780 = ₹16,780
(Saved ₹3,73,500 via FTC!)
```

### **Example 3: Multiple Grants (FIFO Matching)**

```
Grant 1: 100 RSUs vest 01-Jan-2024, FMV ₹10,000
Grant 2: 100 RSUs vest 01-Mar-2024, FMV ₹12,000

Sale: 150 RSUs on 01-Aug-2024

FIFO Matching:
- 100 shares from Grant 1 (cost ₹10,000)
- 50 shares from Grant 2 (cost ₹12,000)

Sale @ ₹15,000:
Lot 1: (₹15,000 - ₹10,000) × 100 = ₹5,00,000 gain
Lot 2: (₹15,000 - ₹12,000) × 50 = ₹1,50,000 gain
Total Gain: ₹6,50,000

Both STCG (< 12 months) @ 15% = ₹97,500
```

### **Example 4: Buyback Scenario**

```
Startup with buyback offer:
Vested: 1,000 shares at FMV ₹100
Perquisite Tax @ 30%: ₹30,000

Company buyback @ ₹500/share after 2 years:
Sale Proceeds: ₹5,00,000
Cost Basis: ₹1,00,000 (FMV at vest)
LTCG: ₹4,00,000
Tax: (₹4,00,000 - ₹1,25,000) × 12.5% = ₹34,375

Total Tax: ₹30,000 + ₹34,375 = ₹64,375
Net Proceeds: ₹5,00,000 - ₹64,375 = ₹4,35,625
```

---

## 📄 Form 67 - Foreign Tax Credit

### **What is Form 67?**

```
Form to claim relief under DTAA
Must be filed BEFORE ITR filing
Contains details of:
- Foreign income earned
- Foreign tax paid
- Tax credit claimed
```

### **How to Fill Form 67?**

```json
{
  "assessmentYear": "2025-26",
  "taxpayerPAN": "ABCDE1234F",
  "countryName": "United States",
  "countryCode": "US",
  "dtaaApplicable": true,
  "dtaaArticle": "Article 15 (Employment Income)",
  "foreignIncomes": [
    {
      "natureOfIncome": "Salary - ESOP/RSU Perquisite",
      "foreignIncomeAmount": 6243750,
      "foreignTaxPaid": 1560937,
      "taxPaymentProof": "Form W-2",
      "indianTaxOnIncome": 1873125,
      "reliefAllowed": 1560937
    },
    {
      "natureOfIncome": "Capital Gains - ESOP/RSU Sale",
      "foreignIncomeAmount": 1325250,
      "foreignTaxPaid": 50000,
      "taxPaymentProof": "Form 1099-B",
      "indianTaxOnIncome": 198787,
      "reliefAllowed": 50000
    }
  ],
  "foreignTaxCreditAllowed": 1610937
}
```

### **Documents Required**

```
✅ Form W-2 (US salary slip)
✅ Form 1099-B (Broker statement)
✅ RSU Vest confirmation emails
✅ Payslips showing US tax withheld
✅ Broker statements showing sale
✅ Currency conversion rates
```

---

## ⚙️ Service Architecture

### **Key Components**

1. **ESOPTaxationService** - Core calculation engine
2. **FIFO Matching** - Match sales with vesting events
3. **Foreign Tax Credit Calculator** - Form 67 generation
4. **DTAA Relief Calculator** - India-US treaty benefits

### **Calculation Flow**

```
1. Input: Vesting events + Sale events
2. FIFO Matching: Match sales with earliest vests
3. Per Transaction:
   a. Calculate perquisite tax (at vest)
   b. Calculate capital gains (at sale)
   c. Calculate foreign tax credit
   d. Calculate DTAA relief
4. Aggregate: Company-wise, year-wise summaries
5. Generate: Form 67 data
```

---

## 🚨 Common Mistakes to Avoid

### **1. Wrong Cost Basis** ❌

```
WRONG: Cost basis = Grant price
RIGHT: Cost basis = FMV at vest

Example:
Grant price: $10
FMV at vest: $100
Sale price: $120

WRONG: Gain = $120 - $10 = $110
RIGHT: Gain = $120 - $100 = $20

Why? $90 already taxed as perquisite!
```

### **2. Wrong Holding Period** ❌

```
WRONG: Holding from grant date
RIGHT: Holding from vest date

Example:
Grant: 01-Jan-2023
Vest: 01-Jan-2024 (1 year cliff)
Sale: 01-Jul-2024

WRONG: 18 months → LTCG
RIGHT: 6 months → STCG

Holding period starts at VEST, not grant!
```

### **3. Forgetting Form 67** ❌

```
If you don't file Form 67:
→ Foreign tax credit DENIED
→ Pay full Indian tax
→ Double taxation!

Example:
US tax: ₹18,00,000
Indian tax: ₹24,00,000

Without Form 67: Pay ₹24,00,000
With Form 67: Pay ₹6,00,000 only

Savings: ₹18,00,000! 🎉
```

### **4. Not Planning Advance Tax** ❌

```
ESOP tax is NOT deducted by Indian employer!
(If company is US-based)

You MUST pay quarterly advance tax:
15-Jun: 15%
15-Sep: 45%
15-Dec: 75%
15-Mar: 100%

Penalty: 1% per month for late payment
```

---

## 💡 Tax Optimization Strategies

### **1. Hold for LTCG**

```
Wait 12+ months from vest → 12.5% LTCG vs 15% STCG
Savings: 2.5% on capital gains

Example: ₹10L gain
STCG: ₹1,50,000
LTCG: ₹1,09,375 (after ₹1.25L exemption)
Savings: ₹40,625
```

### **2. Vest in Low Income Year**

```
If possible, time vesting for low-income year:
- Between jobs
- Sabbatical year
- Lower marginal rate → lower perquisite tax

Example:
₹50L perquisite:
@ 30% rate: ₹15L tax
@ 20% rate: ₹10L tax
Savings: ₹5L!
```

### **3. Offset with Tax-Loss Harvesting**

```
Sell losing stocks to offset capital gains:
LTCG can be offset with LTCL only
STCG can be offset with STCG + LTCL

Example:
ESOP STCG: ₹5L
Other stock STCL: ₹2L
Net STCG: ₹3L
Tax savings: ₹30,000 (15% of ₹2L)
```

### **4. Donate Before Sale**

```
Donate shares directly (avoid capital gains):
- Donate appreciated shares
- Get deduction under 80G
- No capital gains tax!

Example:
Shares worth ₹10L (cost ₹2L)
Donate to approved charity:
- Capital gain: ₹0 (no sale!)
- 80G deduction: ₹5L (50% of ₹10L)
- Tax saved: ₹1,50,000 @ 30%
```

---

## 📊 ITR Reporting

### **Where to Report?**

```
1. Perquisite (at vest):
   → Schedule S (Salary Income)
   → "Value of perquisites"

2. Capital Gains (at sale):
   → Schedule CG (Capital Gains)
   → STCG: A1 (listed equity)
   → LTCG: A2 (listed equity)

3. Foreign Tax Credit:
   → Schedule FSI (Foreign Source Income)
   → Schedule TR (Tax Relief)
   → Attach Form 67

4. TDS Credit:
   → Schedule TDS (if any TDS by Indian employer)
```

---

## ✅ Best Practices

1. **Maintain Records for 7 Years**
   - All vesting emails
   - Payslips with US tax
   - Broker statements
   - Currency rates

2. **File Form 67 Before ITR**
   - Mandatory for foreign tax credit
   - Can be revised if needed

3. **Plan Quarterly Advance Tax**
   - Calculate tax liability
   - Pay on time (avoid penalties)

4. **Consider Holding Period**
   - Wait for LTCG if marginal benefit

5. **Consult CA for Complex Cases**
   - Multiple countries
   - Stock options (not RSUs)
   - Employer in India, parent in US

---

## 🎯 Summary

| Feature | Details |
|---------|---------|
| **Double Taxation** | At vest (salary) + At sale (CG) |
| **Cost Basis** | FMV at vest (NOT grant price) |
| **Holding Period** | From vest date (NOT grant date) |
| **STCG Rate** | 15% (< 12 months) |
| **LTCG Rate** | 12.5% (≥ 12 months, above ₹1.25L) |
| **Foreign Tax Credit** | Form 67 mandatory |
| **DTAA** | India-US treaty (Articles 15 & 13) |
| **FIFO Matching** | Earliest vest matched first |
| **Advance Tax** | Quarterly (if not TDS) |

---

## 📞 Need Help?

For complex scenarios:
- Multiple countries
- Stock options (not RSUs)
- ISO, NSO, SAR
- Phantom stock
- Performance shares

**Consult a CA specialized in international taxation!**

---

**Built with ❤️ for Indian techies at FAANG/unicorns 🚀**

