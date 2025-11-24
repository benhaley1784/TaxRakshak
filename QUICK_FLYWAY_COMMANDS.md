# 🚀 Quick Flyway Commands Reference

## ⚡ **Essential Commands**

### Start Application (Auto-migrates)
```bash
mvn spring-boot:run
```

### Check Migration Status
```bash
mvn flyway:info
```

**Output**:
```
+-----------+---------+---------------------+----------+---------------------+
| Category  | Version | Description         | Type     | Installed On        |
+-----------+---------+---------------------+----------+---------------------+
| Pending   | 1       | initial schema      | SQL      |                     |
| Pending   | 2       | tax rules data      | SQL      |                     |
+-----------+---------+---------------------+----------+---------------------+
```

### Run Migrations
```bash
mvn flyway:migrate
```

### Validate Migrations
```bash
mvn flyway:validate
```

### View Migration History (SQL)
```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

---

## 📊 **Database Queries**

### View Tax Slabs
```sql
-- Old Regime FY 2024-25
SELECT * FROM tax_slabs
WHERE regime = 'OLD' AND financial_year = '2024-25'
ORDER BY slab_order;

-- New Regime FY 2024-25
SELECT * FROM tax_slabs
WHERE regime = 'NEW' AND financial_year = '2024-25'
ORDER BY slab_order;
```

### View Deduction Limits
```sql
-- All deductions for FY 2024-25
SELECT section_code, section_name, max_limit, sub_category
FROM deduction_limits
WHERE financial_year = '2024-25'
ORDER BY section_code;

-- 80C limit
SELECT * FROM deduction_limits
WHERE section_code = '80C' AND financial_year = '2024-25';

-- 80D limits (Regular vs Senior)
SELECT sub_category, max_limit
FROM deduction_limits
WHERE section_code = '80D' AND financial_year = '2024-25';
```

### View Regime Config
```sql
-- Standard deductions
SELECT regime, config_value
FROM regime_config
WHERE config_key = 'STANDARD_DEDUCTION' AND financial_year = '2024-25';

-- Rebate 87A
SELECT regime, config_key, config_value
FROM regime_config
WHERE config_key LIKE 'REBATE_87A%' AND financial_year = '2024-25';

-- All config for OLD regime
SELECT config_key, config_value, config_type
FROM regime_config
WHERE regime = 'OLD' AND financial_year = '2024-25'
ORDER BY config_key;
```

---

## 🔧 **Update Tax Rules**

### Add New Financial Year
```sql
-- Copy 2024-25 tax slabs to 2026-27
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description)
SELECT regime, '2026-27', income_from, income_to, tax_rate, slab_order, active, description
FROM tax_slabs
WHERE financial_year = '2024-25';

-- Copy deduction limits
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, age_from, age_to, active, description, conditions)
SELECT section_code, section_name, '2026-27', max_limit, sub_category, age_from, age_to, active, description, conditions
FROM deduction_limits
WHERE financial_year = '2024-25';

-- Copy regime config
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description)
SELECT regime, '2026-27', config_key, config_value, config_type, active, description
FROM regime_config
WHERE financial_year = '2024-25';
```

### Update Specific Values
```sql
-- Update standard deduction for NEW regime
UPDATE regime_config
SET config_value = 100000
WHERE regime = 'NEW' AND config_key = 'STANDARD_DEDUCTION' AND financial_year = '2026-27';

-- Update 80C limit
UPDATE deduction_limits
SET max_limit = 200000
WHERE section_code = '80C' AND financial_year = '2026-27';

-- Add new tax slab
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description)
VALUES ('NEW', '2026-27', 2000000, 999999999, 0.35, 7, TRUE, 'Income above ₹20L - 35%');
```

---

## 🗑️ **Clean & Reset**

### Clear All Data (DANGEROUS!)
```bash
# This drops ALL tables!
mvn flyway:clean
```

### Drop and Recreate
```bash
# Drop all
mvn flyway:clean

# Recreate
mvn flyway:migrate
```

### Reset Specific Migration
```sql
-- Delete migration history
DELETE FROM flyway_schema_history WHERE version = '2';

-- Restart app to rerun V2
```

---

## ⚡ **Cache Management**

### Clear Cache After DB Update
```bash
# Via Admin API
DELETE http://localhost:8080/api/v1/admin/cache/taxSlabs
DELETE http://localhost:8080/api/v1/admin/cache/deductionLimits
DELETE http://localhost:8080/api/v1/admin/cache/all

# Or restart application
mvn spring-boot:run
```

---

## 🧪 **Testing**

### Count Records
```sql
-- Tax slabs
SELECT regime, financial_year, COUNT(*)
FROM tax_slabs
GROUP BY regime, financial_year
ORDER BY regime, financial_year;

-- Deduction limits
SELECT financial_year, COUNT(*)
FROM deduction_limits
GROUP BY financial_year;

-- Regime config
SELECT regime, financial_year, COUNT(*)
FROM regime_config
GROUP BY regime, financial_year;
```

### Verify Data Integrity
```sql
-- Check for overlapping tax slabs
SELECT t1.*, t2.*
FROM tax_slabs t1
JOIN tax_slabs t2 ON t1.regime = t2.regime
    AND t1.financial_year = t2.financial_year
    AND t1.id != t2.id
    AND t1.income_from < t2.income_to
    AND t1.income_to > t2.income_from;

-- Should return 0 rows
```

---

**Made with ❤️ by TaxRakshak Team**

