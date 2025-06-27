-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--SCRIPT TO TRANSLATE CATEGORIES FROM GENERIC TO FR
ALTER TABLE ase_backend.form_link_category
    ADD COLUMN fr_category VARCHAR(255) DEFAULT NULL;

UPDATE ase_backend.form_link_category
SET fr_category = category
WHERE category IS NOT NULL;

--update category
UPDATE ase_backend.form_link_category
SET fr_category = 'ACTIVITES'
WHERE category LIKE 'ACTIVITIES';

UPDATE ase_backend.form_link_category
SET fr_category = 'DEMARCHES'
WHERE category LIKE 'PROCEDURES';

UPDATE ase_backend.form_link_category
SET fr_category = 'FINANCIER'
WHERE category LIKE 'FINANCIAL';

UPDATE ase_backend.form_link_category
SET fr_category = 'LANGUES'
WHERE category LIKE 'LANGUAGES';

UPDATE ase_backend.form_link_category
SET fr_category = 'LOGEMENT'
WHERE category LIKE 'HOUSING';

UPDATE ase_backend.form_link_category
SET fr_category = 'HANDICAP'
WHERE category LIKE 'DISABILITY';

UPDATE ase_backend.form_link_category
SET fr_category = 'VIE_QUOTIDIENNE'
WHERE category LIKE 'DAILY_LIFE';

UPDATE ase_backend.form_link_category
SET fr_category = 'TRANSPORT'
WHERE category LIKE 'TRANSPORT';

UPDATE ase_backend.form_link_category
SET fr_category = 'ETUDES'
WHERE category LIKE 'STUDIES';

UPDATE ase_backend.form_link_category
SET fr_category = 'ACCOMPAGNEMENT'
WHERE category LIKE 'SUPPORT';

UPDATE ase_backend.form_link_category
SET fr_category = 'MAJORITE'
WHERE category LIKE 'ADULTHOOD';

UPDATE ase_backend.form_link_category
SET fr_category = 'FORMATION'
WHERE category LIKE 'TRAINING';

UPDATE ase_backend.form_link_category
SET fr_category = 'TRAVAIL'
WHERE category LIKE 'WORK';

UPDATE ase_backend.form_link_category
SET fr_category = 'SANTE'
WHERE category LIKE 'HEALTH';

UPDATE ase_backend.form_link_category
SET fr_category = 'AUTRE'
WHERE category LIKE 'OTHER';

UPDATE ase_backend.form_link_category
SET fr_category = 'IMPOTS'
WHERE category LIKE 'TAXES';

UPDATE ase_backend.form_link_category
SET fr_category = 'PROJETS'
WHERE category LIKE 'PROJECTS';

--ADD FR LABEL COLUMN
ALTER TABLE ase_backend.form_link_category
    ADD COLUMN fr_label VARCHAR(255) DEFAULT NULL;

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour trouver des activités'
    WHERE fr_category LIKE 'ACTIVITES';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour faire des démarches'
    WHERE fr_category LIKE 'DEMARCHES';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour gérer mon budget'
    WHERE fr_category LIKE 'FINANCIER';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour apprendre une langue'
    WHERE fr_category LIKE 'LANGUES';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour trouver un logement'
    WHERE fr_category LIKE 'LOGEMENT';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour mon handicap'
    WHERE fr_category LIKE 'HANDICAP';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour mon quotidien'
    WHERE fr_category LIKE 'VIE_QUOTIDIENNE';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour me déplacer'
    WHERE fr_category LIKE 'TRANSPORT';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d''aide pour étudier/travailler'
    WHERE fr_category LIKE 'ETUDES';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d''un soutien'
    WHERE fr_category LIKE 'ACCOMPAGNEMENT';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai des questions sur la majorité'
    WHERE fr_category LIKE 'MAJORITE';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin de me former'
    WHERE fr_category LIKE 'FORMATION';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin de travailler'
    WHERE fr_category LIKE 'TRAVAIL';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin de me soigner'
    WHERE fr_category LIKE 'SANTE';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide'
    WHERE fr_category LIKE 'AUTRE';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour mes impôts'
    WHERE fr_category LIKE 'IMPOTS';

UPDATE ase_backend.form_link_category
    SET fr_label = 'J’ai besoin d’aide pour mes projets'
    WHERE fr_category LIKE 'PROJETS';

--set not null constraint
ALTER TABLE ase_backend.form_link_category
    ALTER COLUMN fr_label SET NOT NULL;
ALTER TABLE ase_backend.form_link_category
    ALTER COLUMN fr_category SET NOT NULL;

--rename column
ALTER TABLE ase_backend.form_link_category
    RENAME COLUMN category TO category_code;

ALTER TABLE ase_backend.form_link_category
    RENAME COLUMN fr_category TO category;

ALTER TABLE ase_backend.form_link_category
    RENAME COLUMN fr_label TO label;