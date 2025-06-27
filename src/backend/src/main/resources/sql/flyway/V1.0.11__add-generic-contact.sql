-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--Add generic contacts

alter table ase_backend.contacts
alter column denomination type varchar(100) using denomination::varchar(100);

      --avoid to add multiple times same denomination
alter table ase_backend.contacts
    drop constraint if exists contacts_pk_2;
alter table ase_backend.contacts
    add constraint contacts_pk_2
        unique (denomination, departmentid);

INSERT INTO contacts (id_owner, contact_type, first_name, last_name, function, reporting_structure, phone_number, email, category, need_type, is_favorite, denomination, url, departmentid)
VALUES
    (null,
     'ENTITY',
     null, null, null, null, null, null,
     'OTHER',
     null, false
        , 'La B-ASE', 'https://www.la-base.org/',
     (
         SELECT id_department
         FROM department
         WHERE code = '00'
         LIMIT 1
    )
    ),
(null,
    'ENTITY',
    null, null, null, null, null, null,
    'OTHER',
    null, false
        , 'Refugies.info', 'https://refugies.info/',
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, null, null,
    'HEALTH',
    null, false
        , 'Ma CPAM (Ameli)', 'https://www.ameli.fr/',
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, 119, null,
    'UTILS',
    null, false
        , 'Enfance maltraitée', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '3114', null,
    'UTILS',
    null, false
        , 'Prévention suicide', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '15', null,
    'UTILS',
    null, false
        , 'Urgence médicale (SAMU)', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '112', null,
    'UTILS',
    null, false
        , 'Urgence médicale (Européen)', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '18', null,
    'UTILS',
    null, false
        , 'Pompiers', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '17', null,
    'UTILS',
    null, false
        , 'Police', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '3020', null,
    'UTILS',
    null, false
        , 'Stop harcèlement', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '3018', null,
    'UTILS',
    null, false
        , 'Cyber harcèlement', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '071800871', null,
    'UTILS',
    null, false
        , 'STOP Homophobie', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '0800235236', null,
    'UTILS',
    null, false
        , 'Fil santé jeune', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '3928', null,
    'UTILS',
    null, false
        , 'Défenseur des droits', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '3919', null,
    'UTILS',
    null, false
        , 'Violence femmes infos', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
),
(null,
    'ENTITY',
    null, null, null, null, '0145080808', null,
    'UTILS',
    null, false
        , 'LICRA (Ligue Internationale Contre le Racisme et l''Antisémitisme)', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
);