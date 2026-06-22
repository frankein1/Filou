
alter table document_category add column send_to_vault boolean not null default true;
update document_category set send_to_vault = false where category_code = 'LEGAL';

