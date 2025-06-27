-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

create table ase_backend.contacts
(
    id                  bigserial  not null,
    id_owner            bigint  not null
        constraint contacts_person_id_person_fk
            references ase_backend.person,
    contact_type        varchar(50) not null,
    first_name          varchar(50) not null,
    last_name           varchar(50) not null,
    function            varchar(50) not null,
    reporting_structure varchar(50),
    phone_number        varchar(50),
    email               varchar(50),
    category            varchar(50) not null,
    need_type           varchar(50),
    is_favorite         boolean not null
);

alter table ase_backend.contacts
    owner to ase;
