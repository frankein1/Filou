-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table nextcloud_file
    add created_date timestamp;

alter table nextcloud_file
    add child_id bigint
        constraint nextcloud_file_child_id_child_fk
            references child
            on delete cascade;

alter table nextcloud_file
    add vault_proceeded boolean not null default false;