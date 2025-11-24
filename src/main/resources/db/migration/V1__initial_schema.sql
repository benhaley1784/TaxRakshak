-- =====================================================
-- TaxRakshak Initial Schema - V1
-- All entity tables for the application
-- =====================================================

-- Remove UUID extension (not needed for BIGSERIAL)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";  -- REMOVED

-- =====================================================
-- 1. Users Table
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    phone_number VARCHAR(20) UNIQUE NOT NULL,  -- CHANGED: from 'phone' to 'phone_number'
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    name VARCHAR(255),
    pan VARCHAR(10),
    aadhar VARCHAR(12),
    date_of_birth DATE,
    otp_code VARCHAR(10),
    otp_expiry TIMESTAMP,
    otp_attempts INTEGER DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    login_attempts INTEGER DEFAULT 0,
    account_locked_until TIMESTAMP,
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    last_modified_by VARCHAR(255)
);

CREATE INDEX idx_users_phone ON users(phone_number);  -- CHANGED: from 'phone' to 'phone_number'
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_pan ON users(pan);

-- =====================================================
-- 2. User Roles Table
-- =====================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

-- =====================================================
-- 3. Documents Table
-- =====================================================
CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    original_name VARCHAR(500) NOT NULL,
    stored_path VARCHAR(1000) NOT NULL,
    file_size BIGINT,
    content_type VARCHAR(100),
    type VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    processing_error TEXT,
    processed_at TIMESTAMP,
    email_forwarded BOOLEAN DEFAULT FALSE,
    sender_email VARCHAR(255),
    email_subject VARCHAR(500),
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    last_modified_by VARCHAR(255)
);

CREATE INDEX idx_documents_user_id ON documents(user_id);
CREATE INDEX idx_documents_type ON documents(type);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_documents_created ON documents(created_date);

-- =====================================================
-- 4. Form16 Data Table
-- =====================================================
CREATE TABLE IF NOT EXISTS form16_data (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    financial_year VARCHAR(10),
    employer_name VARCHAR(500),
    employer_tan VARCHAR(20),
    employer_pan VARCHAR(10),
    employee_pan VARCHAR(10),
    employee_name VARCHAR(255),
    gross_salary DECIMAL(15,2),
    exemptions_u10 DECIMAL(15,2),
    standard_deduction DECIMAL(15,2),
    professional_tax DECIMAL(15,2),
    total_deductions_chapter_via DECIMAL(15,2),
    deduction_80c DECIMAL(15,2),
    deduction_80ccd1 DECIMAL(15,2),
    deduction_80ccd1b DECIMAL(15,2),
    deduction_80ccd2 DECIMAL(15,2),
    deduction_80d DECIMAL(15,2),
    deduction_80e DECIMAL(15,2),
    deduction_80g DECIMAL(15,2),
    deduction_80tta DECIMAL(15,2),
    other_deductions DECIMAL(15,2),
    taxable_income DECIMAL(15,2),
    tds_deducted DECIMAL(15,2),
    surcharge DECIMAL(15,2),
    education_cess DECIMAL(15,2),
    total_tax DECIMAL(15,2),
    parsing_confidence DECIMAL(5,2),
    parsing_method VARCHAR(50),
    parsing_logs TEXT,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_form16_document_id ON form16_data(document_id);
CREATE INDEX idx_form16_user_id ON form16_data(user_id);
CREATE INDEX idx_form16_fy ON form16_data(financial_year);

-- =====================================================
-- 5. Monthly Salary Slips Table
-- =====================================================
CREATE TABLE IF NOT EXISTS monthly_salary_slips (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    template VARCHAR(50),
    basic_salary DECIMAL(15,2),
    hra DECIMAL(15,2),
    special_allowance DECIMAL(15,2),
    transport_allowance DECIMAL(15,2),
    medical_allowance DECIMAL(15,2),
    bonus DECIMAL(15,2),
    other_earnings DECIMAL(15,2),
    gross_earnings DECIMAL(15,2),
    pf_employee DECIMAL(15,2),
    pf_employer DECIMAL(15,2),
    professional_tax DECIMAL(15,2),
    tds DECIMAL(15,2),
    esi DECIMAL(15,2),
    other_deductions DECIMAL(15,2),
    total_deductions DECIMAL(15,2),
    net_pay DECIMAL(15,2),
    field_confidence_scores JSONB,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_salary_slips_document_id ON monthly_salary_slips(document_id);
CREATE INDEX idx_salary_slips_user_id ON monthly_salary_slips(user_id);
CREATE INDEX idx_salary_slips_month_year ON monthly_salary_slips(month, year);

-- =====================================================
-- 6. AIS Data Table
-- =====================================================
CREATE TABLE IF NOT EXISTS ais_data (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    financial_year VARCHAR(10),
    pan VARCHAR(10),
    source_type VARCHAR(20),
    tds_entries JSONB,
    tcs_entries JSONB,
    sft_entries JSONB,
    capital_gains JSONB,
    interest_income JSONB,
    dividend_income JSONB,
    vda_entries JSONB,
    parsing_source VARCHAR(10),
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ais_document_id ON ais_data(document_id);
CREATE INDEX idx_ais_user_id ON ais_data(user_id);
CREATE INDEX idx_ais_fy ON ais_data(financial_year);

-- =====================================================
-- 7. Payments Table
-- =====================================================
CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    razorpay_order_id VARCHAR(100),
    razorpay_payment_id VARCHAR(100),
    razorpay_signature VARCHAR(500),
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'INR',
    status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    payment_type VARCHAR(20) NOT NULL,
    subscription_plan VARCHAR(20),
    receipt VARCHAR(100),
    notes JSONB,
    payment_method VARCHAR(50),
    email VARCHAR(255),
    contact VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payments_user_id ON payments(user_id);
CREATE INDEX idx_payments_razorpay_order_id ON payments(razorpay_order_id);
CREATE INDEX idx_payments_status ON payments(status);

-- =====================================================
-- 8. Subscriptions Table
-- =====================================================
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    payment_id BIGINT REFERENCES payments(id),
    plan VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    auto_renew BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_subscriptions_user_id ON subscriptions(user_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_end_date ON subscriptions(end_date);

-- =====================================================
-- 9. Notices Table
-- =====================================================
CREATE TABLE IF NOT EXISTS notices (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    document_id BIGINT REFERENCES documents(id),
    notice_type VARCHAR(50) NOT NULL,
    section VARCHAR(20),
    din VARCHAR(50),
    issue_date DATE,
    due_date DATE,
    subject VARCHAR(1000),
    extracted_text TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    suggested_response TEXT,
    user_response TEXT,
    submitted_at TIMESTAMP,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_notices_user_id ON notices(user_id);
CREATE INDEX idx_notices_type ON notices(notice_type);
CREATE INDEX idx_notices_status ON notices(status);
CREATE INDEX idx_notices_due_date ON notices(due_date);

-- =====================================================
-- 10. Investment Tracker Table
-- =====================================================
CREATE TABLE IF NOT EXISTS investment_tracker (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    financial_year VARCHAR(10) NOT NULL,
    section_80c_invested DECIMAL(15,2) DEFAULT 0,
    nps_invested DECIMAL(15,2) DEFAULT 0,
    ppf_invested DECIMAL(15,2) DEFAULT 0,
    section_80d_invested DECIMAL(15,2) DEFAULT 0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_investment_tracker_user_id ON investment_tracker(user_id);
CREATE INDEX idx_investment_tracker_fy ON investment_tracker(financial_year);
CREATE UNIQUE INDEX idx_investment_tracker_user_fy ON investment_tracker(user_id, financial_year);

-- =====================================================
-- 11. Tax Slabs Table (NEW)
-- =====================================================
CREATE TABLE IF NOT EXISTS tax_slabs (
    id BIGSERIAL PRIMARY KEY,
    regime VARCHAR(10) NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    income_from DECIMAL(15,2) NOT NULL,
    income_to DECIMAL(15,2) NOT NULL,
    tax_rate DECIMAL(5,2) NOT NULL,
    slab_order INTEGER NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    description VARCHAR(500)
);

CREATE INDEX idx_tax_slab_regime_fy ON tax_slabs(regime, financial_year);
CREATE INDEX idx_tax_slab_active ON tax_slabs(active);

-- =====================================================
-- 12. Deduction Limits Table (NEW)
-- =====================================================
CREATE TABLE IF NOT EXISTS deduction_limits (
    id BIGSERIAL PRIMARY KEY,
    section_code VARCHAR(20) NOT NULL,
    section_name VARCHAR(100) NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    max_limit DECIMAL(15,2) NOT NULL,
    sub_category VARCHAR(50),
    age_from INTEGER,
    age_to INTEGER,
    active BOOLEAN DEFAULT TRUE,
    description VARCHAR(1000),
    conditions VARCHAR(2000)
);

CREATE INDEX idx_deduction_section_fy ON deduction_limits(section_code, financial_year);
CREATE INDEX idx_deduction_active ON deduction_limits(active);

-- =====================================================
-- 13. Regime Config Table (NEW)
-- =====================================================
CREATE TABLE IF NOT EXISTS regime_config (
    id BIGSERIAL PRIMARY KEY,
    regime VARCHAR(10) NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    config_key VARCHAR(50) NOT NULL,
    config_value DECIMAL(15,2) NOT NULL,
    config_type VARCHAR(20) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    description VARCHAR(1000)
);

CREATE INDEX idx_regime_config_key ON regime_config(regime, config_key, financial_year);
CREATE INDEX idx_regime_config_active ON regime_config(active);

-- =====================================================
-- Audit Triggers (Optional - for automatic updated_at)
-- =====================================================
CREATE OR REPLACE FUNCTION update_modified_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_modified_date = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_users_modtime
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_column();

CREATE TRIGGER update_documents_modtime
    BEFORE UPDATE ON documents
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_column();