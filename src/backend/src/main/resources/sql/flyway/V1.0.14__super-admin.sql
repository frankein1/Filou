-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type) 
VALUES
  (-1,'Admin','ADMIN',NULL,'PROFESSIONAL');
 
INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order) 
VALUES
  ('CHANGE_DEPARTMENT','USER_CHILD',2,(select id_permission_group from permission_group where group_code='ADMIN'),100);

INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order) 
VALUES
  ('ASSOCIATE_WITH_CHILD','USER',2,(select id_permission_group from permission_group where group_code='ADMIN'),100);
  

INSERT INTO profile_permission
(
  id_department,
  id_permission,
  id_profile  
)

select (select id_department from department where code='00'),id_permission,(select id_profile from profile where profile_code='ADMIN') from permission
where code_permission not in ('STRUCTURE_EDIT');

alter table department add column enabled boolean default false;
update department set enabled = true where code='00';
update department set enabled = true where keycloak_client_id is not null;