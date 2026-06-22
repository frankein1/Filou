-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table child
    add vault_id bigint;

alter table contacts
    add vault_processed boolean not null default false;

alter table nextcloud_file
    add vault_processed boolean not null default false;

-- Set vault quota size for department : Default -> 600Mo / 629145600 bytes in binary
alter table department
    add vault_quota_size bigint not null default 629145600;