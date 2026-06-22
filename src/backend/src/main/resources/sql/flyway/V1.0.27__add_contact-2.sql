-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

INSERT INTO contacts (id_owner, contact_type, first_name, last_name, function, reporting_structure, phone_number, email,
                      category, is_favorite, denomination, url, departmentid)
VALUES (null,
        'PERSON',
        null, null, null, null, null, 'paroledenfant@cotedor.fr',
        'UTILS', false
           , 'Parole d''enfants', null,
        (SELECT id_department
         FROM department
         WHERE code = '21'
            LIMIT 1) ),
(null,
    'PERSON',
    null, null, null, null, '0744418700', 'adosexo@acpe-asso.org',
    'UTILS',false
        , 'ACPE (agir contre la prostitution des enfants)', null,
        (
            SELECT id_department
            FROM department
            WHERE code = '78'
            LIMIT 1
        )
);