-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

update contacts
set contact_type = 'PERSON'
where url is null;

INSERT INTO contacts (id_owner, contact_type, first_name, last_name, function, reporting_structure, phone_number, email,
                      category, is_favorite, denomination, url, departmentid)
VALUES (null,
        'PERSON',
        null, null, null, null, '0800081111', null,
        'UTILS', false
           , 'Sexualité, contraception et IVG', null,
        (SELECT id_department
         FROM department
         WHERE code = '00'
            LIMIT 1) ),
(null,
    'PERSON',
    null, null, null, null, '0800231313', null,
    'UTILS', false
        , 'Drogue Info services', null,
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
    'UTILS',false
        , 'ACPE (agir contre la prostitution des enfants)', 'https://www.acpe-asso.org/',
        (
            SELECT id_department
            FROM department
            WHERE code = '00'
            LIMIT 1
        )
);