-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

ALTER TABLE ase_backend.contacts
    ADD COLUMN denomination varchar(50);
ALTER TABLE ase_backend.contacts
    ADD COLUMN url varchar(255);

ALTER TABLE ase_backend.contacts
    DROP COLUMN need_entity_type;

ALTER TABLE ase_backend.contacts
    ALTER COLUMN first_name DROP NOT NULL;
ALTER TABLE ase_backend.contacts
    ALTER COLUMN last_name DROP NOT NULL;
ALTER TABLE ase_backend.contacts
    ALTER COLUMN function DROP NOT NULL;