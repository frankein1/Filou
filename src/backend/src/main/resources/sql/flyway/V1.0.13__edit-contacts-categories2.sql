-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--update category

--Todo
UPDATE ase_backend.form_link_category
SET category = 'DEPLACEMENTS'
WHERE category_code LIKE 'TRANSPORT';

--Todo
UPDATE ase_backend.form_link_category
SET category = 'SOUTIEN'
WHERE category_code LIKE 'SUPPORT';

--Todo
UPDATE ase_backend.form_link_category
SET category = 'FORMATIONS'
WHERE category_code LIKE 'TRAINING';

--Todo
UPDATE ase_backend.form_link_category
SET category = 'SOINS'
WHERE category_code LIKE 'HEALTH';

--Todo
UPDATE ase_backend.form_link_category
SET category = 'DIVERS'
WHERE category_code LIKE 'OTHER';

UPDATE ase_backend.form_link_category
SET category = 'QUOTIDIEN'
WHERE category_code LIKE 'DAILY_LIFE';