
ALTER TABLE ase_backend.professional_structure DROP CONSTRAINT professional_structure_key;
DROP INDEX ase_backend.professional_id_idx;
CREATE UNIQUE INDEX professional_id_idx ON ase_backend.professional_structure USING btree (professional_id, structure_id);

ALTER TABLE ase_backend.structure add column type varchar(50);
update ase_backend.structure set type='STRUCTURE_UNIT';
alter table ase_backend.structure alter column type set not null;

ALTER TABLE ase_backend.structure add column parent_structure_id bigint;
ALTER TABLE ase_backend.structure ADD CONSTRAINT fk_structure_parent FOREIGN KEY (parent_structure_id) REFERENCES structure(id);

alter table ase_backend.department add column structure_type varchar(50);
update ase_backend.department set structure_type='STRUCTURE_UNIT';
alter table ase_backend.department alter column structure_type set not null;

INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type,profile_csv_column, children_display_type)
VALUES
    (15,'Chef de service','UNIT_MANAGER',30,'PROFESSIONAL','Chef_de_service', 'CARD_FAMILY');

INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type,profile_csv_column, children_display_type)
VALUES
    (16,'Coordinateur','COORDINATOR',30,'PROFESSIONAL','Coordinateur', 'CARD_FAMILY');

INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type,profile_csv_column, children_display_type)
VALUES (17,'Santé','HEALTH',30,'PROFESSIONAL','Sante', 'CARD_FAMILY');

INSERT INTO school_classes (name) VALUES  ('IME');
INSERT INTO school_classes (name) VALUES  ('IMPro');
