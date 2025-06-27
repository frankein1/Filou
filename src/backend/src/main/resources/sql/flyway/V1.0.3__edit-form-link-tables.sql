-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table ase_backend.form_link_activity
    rename column tuto_id to form_link_id;

create table ase_backend.form_link_category
(
    id       bigserial not null
        constraint form_link_category_pk
            primary key,
    category varchar   not null
);

create index form_link_category_category_index
    on ase_backend.form_link_category (category);

INSERT INTO ase_backend.form_link_category (category)
VALUES ('ACTIVITES'),
        ('DEMARCHES'),
        ('FINANCIER'),
        ('LANGUES'),
        ('LOGEMENT');

-- create new temporary col
ALTER TABLE ase_backend.form_link
    ADD COLUMN new_category_id bigint;

-- update the new col with the new category logic
UPDATE ase_backend.form_link
SET new_category_id = (
    SELECT id
    FROM ase_backend.form_link_category
    WHERE form_link_category.category = form_link.category
);

-- delete the old one
ALTER TABLE ase_backend.form_link
DROP COLUMN category;

-- rename the new col
ALTER TABLE ase_backend.form_link
    RENAME COLUMN new_category_id TO category;

ALTER TABLE ase_backend.form_link
ALTER COLUMN category TYPE bigint USING category::bigint;

ALTER TABLE ase_backend.form_link
    ALTER COLUMN category SET NOT NULL;

ALTER TABLE ase_backend.form_link
    ADD CONSTRAINT fk_form_link_category
        FOREIGN KEY (category)
            REFERENCES ase_backend.form_link_category(id);

alter table ase_backend.form_link
    add constraint form_link_form_link_category_id_fk
        foreign key (category) references ase_backend.form_link_category;