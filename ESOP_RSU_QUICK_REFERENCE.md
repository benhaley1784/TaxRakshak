# 🚀 ESOP/RSU Taxation - Quick Reference

## 🎯 Double Taxation at a Glance

```
VEST → Perquisite Tax (as salary @ marginal rate)
SELL → Capital Gains Tax (15% STCG / 12.5% LTCG)
```

---

## 📊 Tax Calculation Formula

### **At Vest (Perquisite)**
```
Perquisite = (FMV at vest - Exercise Price) × Units
Tax = Perquisite × Marginal Tax Rate (30%/20%/10%)

For RSUs: Exercise Price = 0
```

### **At Sale (Capital Gains)**
```
Cost Basis = FMV at vest (already taxed!)
Capital Gain = Sale Price - Cost Basis
Holding from VEST date (not grant!)

< 12 months → STCG @ 15%
≥ 12 months → LTCG @ 12.5% (above ₹1.25L exemption)
```

---

## 💰 Foreign Tax Credit (Form 67)

```
Credit = Lower of (Foreign Tax Paid, Indian Tax on Same Income)

Documents Required:
✅ Form W-2 (US salary)
✅ Form 1099-B (Broker statement)
✅ Payslips with US tax withheld

Must file BEFORE ITR!
```

---

## 🌍 DTAA (India-US Treaty)

```
Article 15: Employment income (perquisite at vest)
Article 13: Capital gains (sale)

Both taxed in India (if resident)
US tax → Claim FTC via Form 67
```

---

## 📋 API Endpoint

```http
POST /api/v1/esop/calculate
Authorization: Bearer <TOKEN>

{
  "vestingEvents": [...],
  "saleEvents": [...],
  "marginalTaxRate": 30,
  "financialYear": "2024-25"
}
```

---

## ⚠️ Common Mistakes

| Mistake | Correct |
|---------|---------|
| Cost basis = Grant price | Cost basis = FMV at vest |
| Holding from grant | Holding from vest |
| Forgot Form 67 | File before ITR |
| No advance tax | Pay quarterly |

---

## 💡 Quick Optimization

```
✅ Hold 12+ months for LTCG (12.5% vs 15%)
✅ Vest in low-income year (lower marginal rate)
✅ Tax-loss harvest to offset gains
✅ File Form 67 for foreign tax credit
✅ Pay advance tax quarterly
```

---

## 📄 ITR Reporting

```
Perquisite → Schedule S (Salary)
Capital Gains → Schedule CG (A1/A2)
Foreign Tax Credit → Schedule FSI + TR + Form 67
```

---

## 🚨 Critical Reminders

```
⚠️ Taxed TWICE (vest + sale)
⚠️ Cost basis is FMV at vest
⚠️ Holding from vest date
⚠️ Form 67 mandatory for FTC
⚠️ Plan advance tax (quarterly)
```

---

**Example:**
```
Vest: 100 RSUs @ $100 (₹8,300 @ 83)
Perquisite: ₹8,30,000
Tax @ 30%: ₹2,49,000

Sell after 14 months @ $120 (₹10,080 @ 84)
Cost: ₹8,30,000
Gain: ₹1,78,000
LTCG @ 12.5%: ₹6,625 (after ₹1.25L exemption)

Total Tax: ₹2,49,000 + ₹6,625 = ₹2,55,625
```

---

**For detailed guide, see `ESOP_RSU_TAXATION_GUIDE.md` 📖**

