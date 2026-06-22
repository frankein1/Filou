INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order,display)
VALUES
    ('FAMILY_CONTACT_VIEW','CHILD',1,(select id_permission_group from permission_group where group_code='CHILD_PROFILE'),19,true);


INSERT INTO permission (code_permission,type_permission,level_permission,id_permission_group,sort_order,display)
VALUES
    ('CHILD_CONTACT_VIEW','CHILD',1,(select id_permission_group from permission_group where group_code='CHILD_PROFILE'),19,true);


