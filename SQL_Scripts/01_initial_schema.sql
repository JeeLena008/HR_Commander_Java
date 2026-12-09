-- ============================================================================
-- MIGRATION SCRIPT: 01_initial_schema.sql
-- PURPOSE: Baseline normalized relational schema for HR Commander ERP
-- COMPLIANCE: Serbian Labor Law (Zakon o radu) Statutory Requirements
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Table: company_profile (Employer Legal Identity)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS company_profile (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    director_name VARCHAR(150) NOT NULL,
    pib VARCHAR(20) NOT NULL,
    mb VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ----------------------------------------------------------------------------
-- 2. Table: job_positions (Workplace Systematization Catalog - Baseline)
-- Note: Hierarchy and descriptions are added in subsequent migration scripts (02 & 03)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_positions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    position_name VARCHAR(100) NOT NULL,
    base_salary DECIMAL(10, 2) NOT NULL
    );

-- ----------------------------------------------------------------------------
-- 3. Table: employees (Master Personnel Register - Statutory Attributes)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employees (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    personal_id VARCHAR(13) NULL UNIQUE, -- National Identification Number (JMBG)
    address VARCHAR(255) NULL,
    city VARCHAR(100) NULL,
    municipality VARCHAR(100) NULL,
    phone_number VARCHAR(50) NULL,
    profession VARCHAR(255) NULL, -- Diploma qualification
    temp_job_title VARCHAR(255) NULL,
    education_level VARCHAR(20) NULL,
    job_id INT NULL,
    individual_salary DECIMAL(10, 2) NULL,
    bank_account VARCHAR(50) NULL,
    contract_status VARCHAR(50) NULL,
    contract_number VARCHAR(50) NULL,
    annex_number INT DEFAULT 0,
    extension_count INT DEFAULT 0,
    hire_date DATE NULL,
    first_hire_date DATE NULL,
    contract_date DATE NULL,
    contract_start_date DATE NULL,
    contract_end_date DATE NULL,
    probation_end_date DATE NULL,
    is_active TINYINT(1) DEFAULT 1,
    wears_glasses TINYINT(1) DEFAULT 0,
    medical_expiry DATE NULL,
    bzr_passed DATE NULL, -- Occupational Safety and Health (BZR Form 6)
    bzr_admin_expiry DATE NULL, -- 3-year executive BZR cycle
    id_card_expiry DATE NULL,
    driving_license_expiry DATE NULL,
    tachograph_card_expiry DATE NULL, -- Digital Tachograph Driver Card (CPC)
    old_vacation INT DEFAULT 0,
    new_vacation INT DEFAULT 20,
    days_of_vacation_used INT DEFAULT 0,
    manager_id INT NULL,
    is_legal_Signatory TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employee_job FOREIGN KEY (job_id) REFERENCES job_positions(id) ON DELETE SET NULL,
    CONSTRAINT fk_employee_manager FOREIGN KEY (manager_id) REFERENCES employees(id) ON DELETE SET NULL
    );

-- ----------------------------------------------------------------------------
-- 4. Table: vacation_records (Statutory Annual Leave Tracking Ledger)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vacation_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    working_days_used INT NOT NULL,
    vacation_type VARCHAR(20) NOT NULL,
    decision_date DATE NULL,
    return_to_work_date DATE NULL,
    note VARCHAR(255) NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vacation_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
    );

-- ----------------------------------------------------------------------------
-- 5. View: active_stuff (Operational View for currently active workforce)
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW active_stuff AS
SELECT
    full_name,
    job_id,
    contract_status,
    phone_number
FROM employees
WHERE is_active = 1;