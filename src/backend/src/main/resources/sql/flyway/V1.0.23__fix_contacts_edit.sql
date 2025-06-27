-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

UPDATE ase_backend.contacts
SET url = 'https://www.allo119.gouv.fr/',
    contact_type = 'ENTITY'
WHERE denomination = 'Enfance maltraitée'
  AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );


UPDATE ase_backend.contacts
set url = 'https://3114.fr/',
    contact_type = 'ENTITY'
where denomination = 'Prévention suicide' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );


UPDATE ase_backend.contacts
set url = 'https://www.samu-urgences-de-france.fr/fr/',
    contact_type = 'ENTITY'
where denomination = 'Urgence médicale (SAMU)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://digital-strategy.ec.europa.eu/fr/policies/112',
    contact_type = 'ENTITY'
where denomination = 'Urgence médicale (Européen)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.pompiers.fr/',
    contact_type = 'ENTITY'
where denomination = 'Pompiers' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.police-nationale.interieur.gouv.fr/',
    contact_type = 'ENTITY'
where denomination = 'Police' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.education.gouv.fr/non-au-harcelement/politique-de-lutte-contre-le-harcelement-l-ecole-289530',
    contact_type = 'ENTITY'
where denomination = 'Stop harcèlement' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.service-public.fr/particuliers/actualites/A17444',
    contact_type = 'ENTITY'
where denomination = 'Cyber harcèlement' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.sos-homophobie.org/',
    contact_type = 'ENTITY'
where denomination = 'STOP Homophobie' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set phone_number = 0148064241,
    contact_type = 'ENTITY'
where denomination = 'STOP Homophobie' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.filsantejeunes.com/',
    contact_type = 'ENTITY'
where denomination = 'Fil santé jeune' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.defenseurdesdroits.fr/',
    contact_type = 'ENTITY'
where denomination = 'Défenseur des droits' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://solidaritefemmes.org/appeler-le-3919/',
    contact_type = 'ENTITY'
where denomination = 'Violence femmes infos' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.licra.org/',
    contact_type = 'ENTITY'
where denomination = 'LICRA (Ligue Internationale Contre le Racisme et l''Antisémitisme)' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://ivg-contraception-sexualites.org/',
    contact_type = 'ENTITY'
where denomination = 'Sexualité, contraception et IVG' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );

UPDATE ase_backend.contacts
set url = 'https://www.drogues-info-service.fr/',
    contact_type = 'ENTITY'
where denomination = 'Drogue Info services' AND departmentid = (
    SELECT id_department
    FROM department
    WHERE code = '00'
    LIMIT 1
    );