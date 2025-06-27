-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order) 
VALUES
  ('LINK_WITH_CHILD','USER_CHILD',2,(select id_permission_group from permission_group where group_code='ADMIN'),100);
  

INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order) 
VALUES
  ('DEPARTMENT_CHILD_SEARCH','USER_CHILD',2,(select id_permission_group from permission_group where group_code='ADMIN'),100);


INSERT INTO profile_permission
(
  id_department,
  id_permission,
  id_profile  
)
select (select id_department from department where code='00'),id_permission,(select id_profile from profile where profile_code='ADMIN') from permission
where code_permission in ('DEPARTMENT_CHILD_SEARCH', 'LINK_WITH_CHILD');


alter table permission alter column level_permission set not null;
alter table permission add column display boolean not null default true;
update permission set display=false where id_permission_group=(select id_permission_group from permission_group where group_code='ADMIN');

delete from profile_permission where id_permission=(select id_permission from permission where code_permission='ASSOCIATE_WITH_CHILD');
delete from permission where code_permission='ASSOCIATE_WITH_CHILD';
