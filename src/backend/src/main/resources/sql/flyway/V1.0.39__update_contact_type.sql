
update contacts set contact_type = 'ENTITY' where denomination is not null and first_name is null;
update contacts set contact_type = 'PERSON' where first_name is not null and denomination is null;
alter table child drop column vault_email;