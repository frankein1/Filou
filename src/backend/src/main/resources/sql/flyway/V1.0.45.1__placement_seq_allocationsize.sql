-- Increase placement_id_seq increment to match the allocationSize = 50 configured in the JPA entity.
-- This avoids repeated database round-trips when creating many placements during CSV import.
ALTER SEQUENCE placement_id_seq INCREMENT BY 100;

