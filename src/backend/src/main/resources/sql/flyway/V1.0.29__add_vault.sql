-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

--ADD VAULT PERMISSIONS

--CREATE PERMISSION GROUP
INSERT INTO permission_group (group_code, label, sort_order, navigation_code) VALUES
('VAULT', 'Vault', 100, 'VAULT');

--CREATE SPECIFIC PERMISSIONS

INSERT INTO permission (code_permission, type_permission, level_permission, id_permission_group) VALUES
('VAULT_EDIT', 'USER_CHILD', '3', (SELECT id_permission_group FROM permission_group WHERE group_code = 'VAULT')),
('VAULT_VIEW', 'USER_CHILD', '1', (SELECT id_permission_group FROM permission_group WHERE group_code = 'VAULT'));

ALTER TABLE child
    ADD vault_creation_status varchar(20) default 'VAULT_NOT_CREATED' not null;

ALTER TABLE child
    ADD vault_transfer_status varchar(20) default 'NOT_INITIALIZED' not null;
