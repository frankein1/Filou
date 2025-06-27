-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--Remove not null ownerId
ALTER TABLE ase_backend.contacts
    ALTER COLUMN id_owner DROP NOT NULL;

--add departmentId
ALTER TABLE ase_backend.contacts
    ADD departmentId bigint;
ALTER TABLE ase_backend.contacts
    ADD CONSTRAINT contacts_department_id_department_fk
        FOREIGN KEY (departmentid) REFERENCES ase_backend.department;