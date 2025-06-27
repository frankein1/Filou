-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

UPDATE permission
set code_permission='FAMILY_PARENT_VIEW'
where code_permission = 'FAMILY_VIEW';
UPDATE permission
set code_permission='FAMILY_PARENT_EDIT'
where code_permission = 'FAMILY_EDIT';

INSERT INTO permission (code_permission, type_permission, level_permission, sort_order)
VALUES ('FAMILY_SIBLING_VIEW', 'CHILD', 1, 17),
       ('FAMILY_SIBLING_EDIT', 'CHILD', 2, 17),
       ('FAMILY_OTHER_VIEW', 'CHILD', 1, 17),
       ('FAMILY_OTHER_EDIT', 'CHILD', 2, 17);

UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_SIBLING_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_SIBLING_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_OTHER_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_OTHER_EDIT';

INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_SIBLING_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));

INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_OTHER_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
