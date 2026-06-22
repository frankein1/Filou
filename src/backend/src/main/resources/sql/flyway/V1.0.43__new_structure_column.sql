ALTER TABLE ase_backend.professional_structure add column source_department boolean;
update ase_backend.professional_structure set source_department=true;
alter table ase_backend.professional_structure alter column source_department set not null;