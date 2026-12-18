-- ============================================================================
-- MIGRATION SCRIPT: 04_add_probation_end_date.sql
-- PURPOSE: Add statutory probation period tracking column to employees table
-- ============================================================================

ALTER TABLE employees
ADD COLUMN probation_end_date DATE DEFAULT NULL;