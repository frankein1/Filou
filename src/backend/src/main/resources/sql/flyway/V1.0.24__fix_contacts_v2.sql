-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
WHERE denomination = 'Enfance maltraitée'
  AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );


UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Prévention suicide' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );


UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Urgence médicale (SAMU)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Urgence médicale (Européen)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Pompiers' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Police' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Stop harcèlement' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Cyber harcèlement' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'STOP Homophobie' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'STOP Homophobie' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Fil santé jeune' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Défenseur des droits' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Violence femmes infos' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'LICRA (Ligue Internationale Contre le Racisme et l''Antisémitisme)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Sexualité, contraception et IVG' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
SET url = null,
    contact_type = 'PERSON'
where denomination = 'Drogue Info services' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );