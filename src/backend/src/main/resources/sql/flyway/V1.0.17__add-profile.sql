-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table profile
add column children_display_type varchar(100);

INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type,profile_csv_column, children_display_type)
VALUES
    (13,'Responsable territoire','REGIONAL_MANAGER ',6,'PROFESSIONAL','Responsable_territoire', 'CARD_FAMILY'),
    (14,'Responsable adjoint territoire','ASSISTANT_REGIONAL_MANAGER',6,'PROFESSIONAL','Responsable_adjoint_territoire','CARD_FAMILY');


UPDATE profile SET children_display_type = 'CARD_PRO' WHERE profile_code = 'REFERENT';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'FAMILY_ASSISTANT';
UPDATE profile SET children_display_type = 'TABLE' WHERE profile_code = 'OFFICER';
UPDATE profile SET children_display_type = 'TABLE' WHERE profile_code = 'DEPARTMENT_MANAGER';
UPDATE profile SET children_display_type = 'TABLE' WHERE profile_code = 'ADMINISTRATIVE_MANAGER';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'EDUCATOR';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'SUPERVISOR';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'FAMILY';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'TRUSTED_THIRD_PARTY';
UPDATE profile SET children_display_type = 'CARD_FAMILY' WHERE profile_code = 'ADMIN';

