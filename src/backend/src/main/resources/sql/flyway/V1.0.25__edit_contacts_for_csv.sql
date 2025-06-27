-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table ase_backend.contacts
    add external_id VARCHAR(255);

create unique index contacts_external_id_departmentid_uindex
    on ase_backend.contacts (external_id, departmentid);