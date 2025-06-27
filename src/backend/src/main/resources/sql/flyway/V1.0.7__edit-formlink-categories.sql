-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--add temporary col
ALTER TABLE ase_backend.form_link_category
ADD COLUMN temp_category_text VARCHAR(255) DEFAULT NULL;

--update temp col
UPDATE ase_backend.form_link_category
SET temp_category_text = category
WHERE category IS NOT NULL;

--update category
UPDATE ase_backend.form_link_category
SET category = 'ACTIVITIES'
WHERE temp_category_text LIKE 'ACTIVITES';

UPDATE ase_backend.form_link_category
SET category = 'PROCEDURES'
WHERE temp_category_text LIKE 'DEMARCHES';

UPDATE ase_backend.form_link_category
SET category = 'FINANCIAL'
WHERE temp_category_text LIKE 'FINANCIER';

UPDATE ase_backend.form_link_category
SET category = 'LANGUAGES'
WHERE temp_category_text LIKE 'LANGUES';

UPDATE ase_backend.form_link_category
SET category = 'HOUSING'
WHERE temp_category_text LIKE 'LOGEMENT';

--delete temp col
ALTER TABLE ase_backend.form_link_category
DROP COLUMN temp_category_text;

--insert new values
INSERT INTO ase_backend.form_link_category (category)
VALUES ('DISABILITY'),
       ('DAILY_LIFE'),
       ('TRANSPORT'),
       ('STUDIES'),
       ('SUPPORT'),
       ('ADULTHOOD'),
       ('TRAINING'),
       ('WORK'),
       ('HEALTH'),
       ('OTHER'),
       ('TAXES'),
       ('PROJECTS');