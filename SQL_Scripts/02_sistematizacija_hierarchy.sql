-- ============================================================================
-- MIGRATION SCRIPT: 02_sistematizacija_hierarchy.sql
-- PURPOSE: Establish enterprise statutory hierarchy in 'job_positions' table.
-- SYSTEM: HR Commander Statutory Architecture
-- ============================================================================

-- Step 1: Add parent position reference to model organizational systematization
ALTER TABLE job_positions
    ADD COLUMN reports_to_position_id INT DEFAULT NULL;

-- Step 2: Route operational roles (Drivers, Machinery Operators) to Fleet Manager (ID: 7)
UPDATE job_positions
SET reports_to_position_id = 7
WHERE id IN (1, 2);

-- Step 3: Route Fleet Manager, Engineers, and Admin to Project Manager / Director (ID: 5)
UPDATE job_positions
SET reports_to_position_id = 5
WHERE id IN (3, 4, 6, 7, 8);