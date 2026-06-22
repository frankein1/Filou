-- Remove the constraint that requires email to be NOT NULL for PROFESSIONAL type
ALTER TABLE person DROP CONSTRAINT IF EXISTS person_email;

-- Drop the unique index on email and recreate it as a partial unique index
-- (allows multiple NULL values while still enforcing uniqueness for non-null emails)
DROP INDEX IF EXISTS idx_person_email;
CREATE UNIQUE INDEX idx_person_email ON person (email) WHERE email IS NOT NULL;

