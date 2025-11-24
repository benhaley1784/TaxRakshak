# 💰 Other Sources Income - Quick Reference

## 🎯 Income Categories

```
1. Interest (80TTA/80TTB)
2. Rental (30% deduction)
3. Freelance (Presumptive 50%)
4. Lottery (Flat 30%)
5. Dividends (Taxable)
6. Gifts (>₹50K taxable)
7. Family Pension (1/3 or ₹15K)
8. Miscellaneous
```

---

## 💡 Quick Calculations

### **Interest Income**
```
<60 years: 80TTA ₹10,000 (savings only)
≥60 years: 80TTB ₹50,000 (all interest)

TDS: 10% if >₹40K (or >₹50K for seniors)
```

### **Rental Income**
```
NAV = Rent - Municipal Tax
Standard Deduction = 30% of NAV (automatic!)
Net = NAV - 30% - Home Loan Interest

✅ Can be negative (loss set-off allowed)
```

### **Freelance (Section 44ADA)**
```
If receipts ≤ ₹50L:
→ Presumptive @ 50% (no books needed!)

If receipts > ₹50L:
→ Must maintain books + audit
```

### **Lottery/Winnings (Section 115BB)**
```
Tax: Flat 30% (+ surcharge + cess)
NO deductions allowed
TDS: 30% @ source
```

### **Dividends**
```
Post-2020: Fully taxable @ slab rate
TDS: 10% if >₹5,000 per company
```

### **Gifts**
```
From relatives: Always exempt ✅
From non-relatives:
  <₹50,000: Exempt
  ≥₹50,000: Fully taxable (entire amount!)
```

### **Family Pension**
```
Deduction = Lower of:
- 1/3rd of pension, OR
- ₹15,000
```

---

## 📋 API Endpoint

```http
POST /api/v1/other-sources/calculate
Authorization: Bearer <TOKEN>

{
  "interestIncome": {...},
  "rentalIncome": {...},
  "freelanceIncome": {...},
  "lotteryWinnings": {...},
  "otherIncome": {...}
}
```

---

## 💡 Quick Tips

```
✅ Senior citizen? Use 80TTB (₹50K vs ₹10K)
✅ Freelance <₹50L? Use presumptive (50%)
✅ Rental loss? Set off against salary
✅ Gift from relative? Always exempt
✅ Lottery? Flat 30%, no exemptions
```

---

## 🚨 Common Mistakes

| Mistake | Correct |
|---------|---------|
| No 30% on rent | Automatic! Always deduct 30% |
| 80TTA for seniors | Use 80TTB (₹50K, not ₹10K) |
| Presumptive for ₹60L | Only for receipts ≤₹50L |
| Lottery tax-free | Flat 30% tax, TDS ≠ final tax |
| Gift <₹50K taxable | Exempt if <₹50K OR from relative |

---

## 📊 Tax Treatment

| Income | Rate | Loss Set-off | Special |
|--------|------|--------------|---------|
| Interest | Slab | Yes | 80TTA/80TTB |
| Rental | Slab | Yes | Can be -ve |
| Freelance | Slab | Yes | Presumptive 50% |
| Lottery | **30%** | **NO** | Separate tax |
| Dividend | Slab | Yes | Post-2020 taxable |
| Gift | Slab | Yes | ₹50K limit |

---

**Example:**
```
Interest: ₹90K → 80TTA ₹10K → Taxable ₹80K
Rental: ₹3.6L → 30% ₹1.08L → Net ₹2.52L
Freelance: ₹20L → Presumptive 50% → ₹10L
Lottery: ₹10L → 30% → Tax ₹3L (separate)
```

---

**For detailed guide, see `OTHER_SOURCES_INCOME_GUIDE.md` 📖**

