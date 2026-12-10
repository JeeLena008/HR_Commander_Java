-- ============================================================================
-- MIGRATION SCRIPT: 03_employee_documents_table.sql
-- PURPOSE: Create document lifecycle ledger storing file paths and signing statuses
-- SYSTEM: HR Commander Statutory Document Archive
-- ============================================================================

CREATE TABLE IF NOT EXISTS employee_documents (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    document_number VARCHAR(50) NULL,
    file_path VARCHAR(255) NOT NULL,
    status VARCHAR(30) DEFAULT 'CEKA_POTPIS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Referential integrity: Prevent orphan documents without an employee record
    CONSTRAINT fk_doc_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
    );