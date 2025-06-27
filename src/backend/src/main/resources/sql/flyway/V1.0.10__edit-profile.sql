-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--SCRIPT TO ADD NEW COLUMNS TO THE PROFILE TABLE

alter table profile
add column if not exists profile_csv_column varchar(255);

UPDATE profile SET profile_csv_column = 'Referent_ase' WHERE profile_code = 'REFERENT';
UPDATE profile SET profile_csv_column = 'Assistant_familial' WHERE profile_code = 'FAMILY_ASSISTANT';
UPDATE profile SET profile_csv_column = 'Delegue_ASE' WHERE profile_code = 'OFFICER';
UPDATE profile SET profile_csv_column = 'Direction_departementale' WHERE profile_code = 'DEPARTMENT_MANAGER';
UPDATE profile SET profile_csv_column = 'Gestionnaire_administratif' WHERE profile_code = 'ADMINISTRATIVE_MANAGER';
UPDATE profile SET profile_csv_column = 'Educateur' WHERE profile_code = 'EDUCATOR';
UPDATE profile SET profile_csv_column = 'Jeune' WHERE profile_code = 'YOUNG';
UPDATE profile SET profile_csv_column = 'Jeune_Majeur' WHERE profile_code = 'YOUNG_ADULT';
UPDATE profile SET profile_csv_column = 'Tuteur' WHERE profile_code = 'SUPERVISOR';
UPDATE profile SET profile_csv_column = 'Famille' WHERE profile_code = 'FAMILY';
UPDATE profile SET profile_csv_column = 'Tiers_de_confiance' WHERE profile_code = 'TRUSTED_THIRD_PARTY';
UPDATE profile SET profile_csv_column = 'Gestionnaire_de_structure' WHERE profile_code = 'STRUCTURE_MANAGER';