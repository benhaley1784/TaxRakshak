-- =====================================================
-- TaxRakshak Tax Rules Data - V2
-- All tax slabs, deduction limits, and regime config
-- for AY 2025-26 (FY 2024-25) and AY 2026-27 (FY 2025-26)
-- =====================================================

-- =====================================================
-- 1. TAX SLABS - OLD REGIME
-- =====================================================

-- FY 2024-25 (AY 2025-26) - Old Regime
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description) VALUES
('OLD', '2024-25', 0, 250000, 0.00, 1, TRUE, 'Income up to ₹2.5 lakh - No tax'),
('OLD', '2024-25', 250000, 500000, 0.05, 2, TRUE, 'Income from ₹2.5L to ₹5L - 5%'),
('OLD', '2024-25', 500000, 1000000, 0.20, 3, TRUE, 'Income from ₹5L to ₹10L - 20%'),
('OLD', '2024-25', 1000000, 999999999, 0.30, 4, TRUE, 'Income above ₹10L - 30%');

-- FY 2025-26 (AY 2026-27) - Old Regime (same as 2024-25)
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description) VALUES
('OLD', '2025-26', 0, 250000, 0.00, 1, TRUE, 'Income up to ₹2.5 lakh - No tax'),
('OLD', '2025-26', 250000, 500000, 0.05, 2, TRUE, 'Income from ₹2.5L to ₹5L - 5%'),
('OLD', '2025-26', 500000, 1000000, 0.20, 3, TRUE, 'Income from ₹5L to ₹10L - 20%'),
('OLD', '2025-26', 1000000, 999999999, 0.30, 4, TRUE, 'Income above ₹10L - 30%');

-- =====================================================
-- 2. TAX SLABS - NEW REGIME
-- =====================================================

-- FY 2024-25 (AY 2025-26) - New Regime
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description) VALUES
('NEW', '2024-25', 0, 300000, 0.00, 1, TRUE, 'Income up to ₹3 lakh - No tax'),
('NEW', '2024-25', 300000, 700000, 0.05, 2, TRUE, 'Income from ₹3L to ₹7L - 5%'),
('NEW', '2024-25', 700000, 1000000, 0.10, 3, TRUE, 'Income from ₹7L to ₹10L - 10%'),
('NEW', '2024-25', 1000000, 1200000, 0.15, 4, TRUE, 'Income from ₹10L to ₹12L - 15%'),
('NEW', '2024-25', 1200000, 1500000, 0.20, 5, TRUE, 'Income from ₹12L to ₹15L - 20%'),
('NEW', '2024-25', 1500000, 999999999, 0.30, 6, TRUE, 'Income above ₹15L - 30%');

-- FY 2025-26 (AY 2026-27) - New Regime (same as 2024-25)
INSERT INTO tax_slabs (regime, financial_year, income_from, income_to, tax_rate, slab_order, active, description) VALUES
('NEW', '2025-26', 0, 300000, 0.00, 1, TRUE, 'Income up to ₹3 lakh - No tax'),
('NEW', '2025-26', 300000, 700000, 0.05, 2, TRUE, 'Income from ₹3L to ₹7L - 5%'),
('NEW', '2025-26', 700000, 1000000, 0.10, 3, TRUE, 'Income from ₹7L to ₹10L - 10%'),
('NEW', '2025-26', 1000000, 1200000, 0.15, 4, TRUE, 'Income from ₹10L to ₹12L - 15%'),
('NEW', '2025-26', 1200000, 1500000, 0.20, 5, TRUE, 'Income from ₹12L to ₹15L - 20%'),
('NEW', '2025-26', 1500000, 999999999, 0.30, 6, TRUE, 'Income above ₹15L - 30%');

-- =====================================================
-- 3. DEDUCTION LIMITS - CHAPTER VI-A
-- =====================================================

-- Section 80C - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, active, description, conditions) VALUES
('80C', 'Life Insurance, PPF, ELSS, NSC, etc.', '2024-25', 150000, NULL, TRUE, 
 'Deduction for life insurance premiums, PPF, ELSS, NSC, tuition fees, etc.',
 'Maximum deduction: ₹1.5 lakh. Available only in Old Regime. Not available in New Regime.'),
('80C', 'Life Insurance, PPF, ELSS, NSC, etc.', '2025-26', 150000, NULL, TRUE,
 'Deduction for life insurance premiums, PPF, ELSS, NSC, tuition fees, etc.',
 'Maximum deduction: ₹1.5 lakh. Available only in Old Regime. Not available in New Regime.');

-- Section 80CCD(1B) - Additional NPS - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, active, description, conditions) VALUES
('80CCD1B', 'Additional NPS Contribution', '2024-25', 50000, NULL, TRUE,
 'Additional deduction for NPS (National Pension System) contribution',
 'Maximum deduction: ₹50,000. Over and above Section 80C limit. Available only in Old Regime.'),
('80CCD1B', 'Additional NPS Contribution', '2025-26', 50000, NULL, TRUE,
 'Additional deduction for NPS (National Pension System) contribution',
 'Maximum deduction: ₹50,000. Over and above Section 80C limit. Available only in Old Regime.');

-- Section 80D - Health Insurance - FY 2024-25
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, age_from, age_to, active, description, conditions) VALUES
('80D', 'Health Insurance Premium (Self/Family)', '2024-25', 25000, 'REGULAR', 0, 59, TRUE,
 'Deduction for health insurance premium for self, spouse, and children',
 'Max ₹25,000 for individuals below 60 years. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Self/Family)', '2024-25', 50000, 'SENIOR_CITIZEN', 60, 999, TRUE,
 'Deduction for health insurance premium for senior citizens',
 'Max ₹50,000 for individuals 60 years or above. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Parents)', '2024-25', 25000, 'PARENTS_REGULAR', 0, 59, TRUE,
 'Additional deduction for parents health insurance',
 'Additional ₹25,000 for parents below 60 years. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Parents)', '2024-25', 50000, 'PARENTS_SENIOR', 60, 999, TRUE,
 'Additional deduction for senior citizen parents',
 'Additional ₹50,000 for parents 60 years or above. Available only in Old Regime.');

-- Section 80D - FY 2025-26 (same as 2024-25)
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, age_from, age_to, active, description, conditions) VALUES
('80D', 'Health Insurance Premium (Self/Family)', '2025-26', 25000, 'REGULAR', 0, 59, TRUE,
 'Deduction for health insurance premium for self, spouse, and children',
 'Max ₹25,000 for individuals below 60 years. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Self/Family)', '2025-26', 50000, 'SENIOR_CITIZEN', 60, 999, TRUE,
 'Deduction for health insurance premium for senior citizens',
 'Max ₹50,000 for individuals 60 years or above. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Parents)', '2025-26', 25000, 'PARENTS_REGULAR', 0, 59, TRUE,
 'Additional deduction for parents health insurance',
 'Additional ₹25,000 for parents below 60 years. Available only in Old Regime.'),
('80D', 'Health Insurance Premium (Parents)', '2025-26', 50000, 'PARENTS_SENIOR', 60, 999, TRUE,
 'Additional deduction for senior citizen parents',
 'Additional ₹50,000 for parents 60 years or above. Available only in Old Regime.');

-- Section 80E - Education Loan Interest - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, active, description, conditions) VALUES
('80E', 'Interest on Education Loan', '2024-25', 999999999, NULL, TRUE,
 'Deduction for interest paid on education loan',
 'No upper limit. Available for 8 years from the year of loan commencement. Available only in Old Regime.'),
('80E', 'Interest on Education Loan', '2025-26', 999999999, NULL, TRUE,
 'Deduction for interest paid on education loan',
 'No upper limit. Available for 8 years from the year of loan commencement. Available only in Old Regime.');

-- Section 80G - Donations - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, active, description, conditions) VALUES
('80G', 'Donations (100% deduction)', '2024-25', 999999999, '100_PERCENT', TRUE,
 'Donation to PM Relief Fund, CM Relief Fund, etc.',
 '100% deduction without upper limit. Available only in Old Regime.'),
('80G', 'Donations (50% deduction)', '2024-25', 999999999, '50_PERCENT', TRUE,
 'Donation to other charitable trusts and institutions',
 '50% deduction without upper limit. Available only in Old Regime.'),
('80G', 'Donations (100% deduction)', '2025-26', 999999999, '100_PERCENT', TRUE,
 'Donation to PM Relief Fund, CM Relief Fund, etc.',
 '100% deduction without upper limit. Available only in Old Regime.'),
('80G', 'Donations (50% deduction)', '2025-26', 999999999, '50_PERCENT', TRUE,
 'Donation to other charitable trusts and institutions',
 '50% deduction without upper limit. Available only in Old Regime.');

-- Section 80TTA - Interest on Savings (Regular) - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, age_from, age_to, active, description, conditions) VALUES
('80TTA', 'Interest on Savings Account', '2024-25', 10000, 'REGULAR', 0, 59, TRUE,
 'Deduction for interest earned on savings bank account',
 'Max ₹10,000 for individuals below 60 years. Available only in Old Regime.'),
('80TTA', 'Interest on Savings Account', '2025-26', 10000, 'REGULAR', 0, 59, TRUE,
 'Deduction for interest earned on savings bank account',
 'Max ₹10,000 for individuals below 60 years. Available only in Old Regime.');

-- Section 80TTB - Interest on Deposits (Senior Citizens) - FY 2024-25 & 2025-26
INSERT INTO deduction_limits (section_code, section_name, financial_year, max_limit, sub_category, age_from, age_to, active, description, conditions) VALUES
('80TTB', 'Interest on Deposits (Senior Citizens)', '2024-25', 50000, 'SENIOR_CITIZEN', 60, 999, TRUE,
 'Deduction for interest on bank/post office deposits for senior citizens',
 'Max ₹50,000 for individuals 60 years or above. Available only in Old Regime.'),
('80TTB', 'Interest on Deposits (Senior Citizens)', '2025-26', 50000, 'SENIOR_CITIZEN', 60, 999, TRUE,
 'Deduction for interest on bank/post office deposits for senior citizens',
 'Max ₹50,000 for individuals 60 years or above. Available only in Old Regime.');

-- =====================================================
-- 4. REGIME CONFIG - STANDARD DEDUCTION
-- =====================================================

-- Old Regime Standard Deduction - FY 2024-25 & 2025-26
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'STANDARD_DEDUCTION', 50000, 'AMOUNT', TRUE, 
 'Standard deduction for salaried employees in Old Regime: ₹50,000'),
('OLD', '2025-26', 'STANDARD_DEDUCTION', 50000, 'AMOUNT', TRUE,
 'Standard deduction for salaried employees in Old Regime: ₹50,000');

-- New Regime Standard Deduction - FY 2024-25 & 2025-26
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('NEW', '2024-25', 'STANDARD_DEDUCTION', 75000, 'AMOUNT', TRUE,
 'Standard deduction for salaried employees in New Regime: ₹75,000'),
('NEW', '2025-26', 'STANDARD_DEDUCTION', 75000, 'AMOUNT', TRUE,
 'Standard deduction for salaried employees in New Regime: ₹75,000');

-- =====================================================
-- 5. REGIME CONFIG - REBATE U/S 87A
-- =====================================================

-- Old Regime Rebate 87A - FY 2024-25 & 2025-26
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'REBATE_87A_LIMIT', 500000, 'LIMIT', TRUE,
 'Rebate u/s 87A available if total income is up to ₹5 lakh in Old Regime'),
('OLD', '2024-25', 'REBATE_87A_AMOUNT', 12500, 'AMOUNT', TRUE,
 'Maximum rebate amount under Section 87A in Old Regime: ₹12,500'),
('OLD', '2025-26', 'REBATE_87A_LIMIT', 500000, 'LIMIT', TRUE,
 'Rebate u/s 87A available if total income is up to ₹5 lakh in Old Regime'),
('OLD', '2025-26', 'REBATE_87A_AMOUNT', 12500, 'AMOUNT', TRUE,
 'Maximum rebate amount under Section 87A in Old Regime: ₹12,500');

-- New Regime Rebate 87A - FY 2024-25 & 2025-26
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('NEW', '2024-25', 'REBATE_87A_LIMIT', 700000, 'LIMIT', TRUE,
 'Rebate u/s 87A available if total income is up to ₹7 lakh in New Regime'),
('NEW', '2024-25', 'REBATE_87A_AMOUNT', 25000, 'AMOUNT', TRUE,
 'Maximum rebate amount under Section 87A in New Regime: ₹25,000'),
('NEW', '2025-26', 'REBATE_87A_LIMIT', 700000, 'LIMIT', TRUE,
 'Rebate u/s 87A available if total income is up to ₹7 lakh in New Regime'),
('NEW', '2025-26', 'REBATE_87A_AMOUNT', 25000, 'AMOUNT', TRUE,
 'Maximum rebate amount under Section 87A in New Regime: ₹25,000');

-- =====================================================
-- 6. REGIME CONFIG - SURCHARGE RATES
-- =====================================================

-- Surcharge rates (same for both regimes and years)
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'SURCHARGE_50L_TO_1CR', 10.00, 'PERCENTAGE', TRUE, 'Surcharge: 10% if income between ₹50L and ₹1Cr'),
('OLD', '2024-25', 'SURCHARGE_1CR_TO_2CR', 15.00, 'PERCENTAGE', TRUE, 'Surcharge: 15% if income between ₹1Cr and ₹2Cr'),
('OLD', '2024-25', 'SURCHARGE_2CR_TO_5CR', 25.00, 'PERCENTAGE', TRUE, 'Surcharge: 25% if income between ₹2Cr and ₹5Cr'),
('OLD', '2024-25', 'SURCHARGE_ABOVE_5CR', 37.00, 'PERCENTAGE', TRUE, 'Surcharge: 37% if income above ₹5Cr'),
('OLD', '2025-26', 'SURCHARGE_50L_TO_1CR', 10.00, 'PERCENTAGE', TRUE, 'Surcharge: 10% if income between ₹50L and ₹1Cr'),
('OLD', '2025-26', 'SURCHARGE_1CR_TO_2CR', 15.00, 'PERCENTAGE', TRUE, 'Surcharge: 15% if income between ₹1Cr and ₹2Cr'),
('OLD', '2025-26', 'SURCHARGE_2CR_TO_5CR', 25.00, 'PERCENTAGE', TRUE, 'Surcharge: 25% if income between ₹2Cr and ₹5Cr'),
('OLD', '2025-26', 'SURCHARGE_ABOVE_5CR', 37.00, 'PERCENTAGE', TRUE, 'Surcharge: 37% if income above ₹5Cr'),
('NEW', '2024-25', 'SURCHARGE_50L_TO_1CR', 10.00, 'PERCENTAGE', TRUE, 'Surcharge: 10% if income between ₹50L and ₹1Cr'),
('NEW', '2024-25', 'SURCHARGE_1CR_TO_2CR', 15.00, 'PERCENTAGE', TRUE, 'Surcharge: 15% if income between ₹1Cr and ₹2Cr'),
('NEW', '2024-25', 'SURCHARGE_2CR_TO_5CR', 25.00, 'PERCENTAGE', TRUE, 'Surcharge: 25% if income between ₹2Cr and ₹5Cr'),
('NEW', '2024-25', 'SURCHARGE_ABOVE_5CR', 37.00, 'PERCENTAGE', TRUE, 'Surcharge: 37% if income above ₹5Cr'),
('NEW', '2025-26', 'SURCHARGE_50L_TO_1CR', 10.00, 'PERCENTAGE', TRUE, 'Surcharge: 10% if income between ₹50L and ₹1Cr'),
('NEW', '2025-26', 'SURCHARGE_1CR_TO_2CR', 15.00, 'PERCENTAGE', TRUE, 'Surcharge: 15% if income between ₹1Cr and ₹2Cr'),
('NEW', '2025-26', 'SURCHARGE_2CR_TO_5CR', 25.00, 'PERCENTAGE', TRUE, 'Surcharge: 25% if income between ₹2Cr and ₹5Cr'),
('NEW', '2025-26', 'SURCHARGE_ABOVE_5CR', 37.00, 'PERCENTAGE', TRUE, 'Surcharge: 37% if income above ₹5Cr');

-- =====================================================
-- 7. REGIME CONFIG - EDUCATION CESS
-- =====================================================

-- Education Cess (Health & Education Cess)
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'EDUCATION_CESS', 4.00, 'PERCENTAGE', TRUE, 'Health and Education Cess: 4% on (Income Tax + Surcharge)'),
('OLD', '2025-26', 'EDUCATION_CESS', 4.00, 'PERCENTAGE', TRUE, 'Health and Education Cess: 4% on (Income Tax + Surcharge)'),
('NEW', '2024-25', 'EDUCATION_CESS', 4.00, 'PERCENTAGE', TRUE, 'Health and Education Cess: 4% on (Income Tax + Surcharge)'),
('NEW', '2025-26', 'EDUCATION_CESS', 4.00, 'PERCENTAGE', TRUE, 'Health and Education Cess: 4% on (Income Tax + Surcharge)');

-- =====================================================
-- 8. REGIME CONFIG - CAPITAL GAINS & VDA RATES
-- =====================================================

-- Capital Gains Rates
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'STCG_EQUITY_RATE', 15.00, 'PERCENTAGE', TRUE, 'Short Term Capital Gains on listed equity: 15%'),
('OLD', '2024-25', 'LTCG_EQUITY_RATE', 12.50, 'PERCENTAGE', TRUE, 'Long Term Capital Gains on listed equity: 12.5%'),
('OLD', '2024-25', 'LTCG_EXEMPTION_LIMIT', 125000, 'AMOUNT', TRUE, 'LTCG exemption limit: ₹1.25 lakh per year'),
('OLD', '2024-25', 'VDA_TAX_RATE', 30.00, 'PERCENTAGE', TRUE, 'Virtual Digital Asset (Crypto) tax rate: 30% flat'),
('OLD', '2024-25', 'VDA_TDS_RATE', 1.00, 'PERCENTAGE', TRUE, 'VDA TDS rate: 1% on transfer'),
('OLD', '2025-26', 'STCG_EQUITY_RATE', 15.00, 'PERCENTAGE', TRUE, 'Short Term Capital Gains on listed equity: 15%'),
('OLD', '2025-26', 'LTCG_EQUITY_RATE', 12.50, 'PERCENTAGE', TRUE, 'Long Term Capital Gains on listed equity: 12.5%'),
('OLD', '2025-26', 'LTCG_EXEMPTION_LIMIT', 125000, 'AMOUNT', TRUE, 'LTCG exemption limit: ₹1.25 lakh per year'),
('OLD', '2025-26', 'VDA_TAX_RATE', 30.00, 'PERCENTAGE', TRUE, 'Virtual Digital Asset (Crypto) tax rate: 30% flat'),
('OLD', '2025-26', 'VDA_TDS_RATE', 1.00, 'PERCENTAGE', TRUE, 'VDA TDS rate: 1% on transfer'),
('NEW', '2024-25', 'STCG_EQUITY_RATE', 15.00, 'PERCENTAGE', TRUE, 'Short Term Capital Gains on listed equity: 15%'),
('NEW', '2024-25', 'LTCG_EQUITY_RATE', 12.50, 'PERCENTAGE', TRUE, 'Long Term Capital Gains on listed equity: 12.5%'),
('NEW', '2024-25', 'LTCG_EXEMPTION_LIMIT', 125000, 'AMOUNT', TRUE, 'LTCG exemption limit: ₹1.25 lakh per year'),
('NEW', '2024-25', 'VDA_TAX_RATE', 30.00, 'PERCENTAGE', TRUE, 'Virtual Digital Asset (Crypto) tax rate: 30% flat'),
('NEW', '2024-25', 'VDA_TDS_RATE', 1.00, 'PERCENTAGE', TRUE, 'VDA TDS rate: 1% on transfer'),
('NEW', '2025-26', 'STCG_EQUITY_RATE', 15.00, 'PERCENTAGE', TRUE, 'Short Term Capital Gains on listed equity: 15%'),
('NEW', '2025-26', 'LTCG_EQUITY_RATE', 12.50, 'PERCENTAGE', TRUE, 'Long Term Capital Gains on listed equity: 12.5%'),
('NEW', '2025-26', 'LTCG_EXEMPTION_LIMIT', 125000, 'AMOUNT', TRUE, 'LTCG exemption limit: ₹1.25 lakh per year'),
('NEW', '2025-26', 'VDA_TAX_RATE', 30.00, 'PERCENTAGE', TRUE, 'Virtual Digital Asset (Crypto) tax rate: 30% flat'),
('NEW', '2025-26', 'VDA_TDS_RATE', 1.00, 'PERCENTAGE', TRUE, 'VDA TDS rate: 1% on transfer');

-- =====================================================
-- 9. REGIME CONFIG - HRA & OTHER ALLOWANCES
-- =====================================================

-- HRA Metro City Rent Percentage
INSERT INTO regime_config (regime, financial_year, config_key, config_value, config_type, active, description) VALUES
('OLD', '2024-25', 'HRA_METRO_RENT_PERCENT', 50.00, 'PERCENTAGE', TRUE, 'HRA exemption: 50% of basic salary for metro cities'),
('OLD', '2024-25', 'HRA_NON_METRO_RENT_PERCENT', 40.00, 'PERCENTAGE', TRUE, 'HRA exemption: 40% of basic salary for non-metro cities'),
('OLD', '2025-26', 'HRA_METRO_RENT_PERCENT', 50.00, 'PERCENTAGE', TRUE, 'HRA exemption: 50% of basic salary for metro cities'),
('OLD', '2025-26', 'HRA_NON_METRO_RENT_PERCENT', 40.00, 'PERCENTAGE', TRUE, 'HRA exemption: 40% of basic salary for non-metro cities');

-- =====================================================
-- END OF TAX RULES DATA
-- =====================================================

