alter table commentary
    add column id_professional bigint;

ALTER TABLE commentary
    ADD CONSTRAINT commentary_professional_fk
        FOREIGN KEY (id_professional) REFERENCES professional (id_professional);

alter table commentary
    add column created_date timestamp;


INSERT INTO permission (code_permission, type_permission, level_permission, id_permission_group)
VALUES ('AUTONOMY_EXPORT', 'USER_CHILD', '1', (SELECT id_permission_group FROM permission_group WHERE group_code = 'AUTONOMY')),
       ('PARENT_CREATE', 'USER_CHILD', '2', (SELECT id_permission_group FROM permission_group WHERE group_code = 'CHILD_LIST'));

