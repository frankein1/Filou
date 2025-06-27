-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

ALTER TABLE ase_backend.contacts
    ADD CONSTRAINT contacts_pkey PRIMARY KEY (id);

alter table ase_backend.contacts
    drop column need_type;

-- create needtypoe table
CREATE TABLE IF NOT EXISTS ase_backend.contacts_needtype (
    need_code  VARCHAR(255) PRIMARY KEY,
    need_label VARCHAR(255) NOT NULL
    );

-- association table between contacts and needTypes
CREATE TABLE IF NOT EXISTS ase_backend.contacts_contact_needtypes (
        contact_id       BIGINT NOT NULL
        CONSTRAINT contacts_contact_needtypes_contacts_id_fk
        REFERENCES ase_backend.contacts (id)
        ON DELETE CASCADE,

        need_code        VARCHAR(255) NOT NULL
        CONSTRAINT contacts_contact_needtypes_needtype_code_fk
        REFERENCES ase_backend.contacts_needtype (need_code)
        ON DELETE CASCADE,

        PRIMARY KEY (contact_id, need_code)
);

-- insert values
INSERT INTO ase_backend.contacts_needtype (need_code, need_label) VALUES
    ('NEED_HELP_BASE', 'De trouver de l''aide sur ...'),
    ('NEED_SITUATION_INFO', 'D''avoir des infos sur ma situation'),
    ('NEED_SEXUALITY_ADVICE', 'De conseil sur la sexualité'),
    ('NEED_BULLYING_HELP', 'D''aide sur le harcèlement'),
    ('NEED_PROTECTION', 'D''être protégé'),
    ('NEED_SUPPORT', 'De soutien'),
    ('NEED_EMERGENCY_DOCTOR', 'D''appeler un médecin en urgence'),
    ('NEED_EMERGENCY', 'De secours'),
    ('NEED_POLICE', 'De la police'),
    ('NEED_BULLYING_HOTLINE', 'D''aide sur le harcèlement'),
    ('NEED_VOTER_REGISTRATION', 'De m''inscrire sur les listes électorales'),
    ('NEED_RESIDENCE_PERMIT', 'De demander un titre de séjour'),
    ('NEED_RIGHTS_DEFENSE', 'Dé défendre mes droits'),
    ('NEED_VIOLENCE_HELP', 'D''aide pour sortir d’une situation de violences conjugales'),
    ('NEED_DISCRIMINATION_DEFENSE', 'D''être défendu du fait de mon origine ou confession religieuse'),
    ('NEED_PRONOTE', 'D''accéder à Pronote/Ecole Directe'),
    ('NEED_TRANSCRIPTS', 'D''avoir mes bulletins'),
    ('NEED_DOCTOR_APPOINTMENT', 'D''avoir un RDV avec mon médecin'),
    ('NEED_SCHOOL_ATTESTATION', 'D''avoir une attestation de scolarité ou un EXEA'),
    ('NEED_ID_CARD', 'De faire/refaire ma Carte Identité'),
    ('NEED_TRANSPORT_CARD', 'De faire / refaire ma carte de transport'),
    ('NEED_GENERAL_INFO', 'D’avoir des infos'),
    ('NEED_RESIDENCE_PERMIT_REQUEST', 'Demander un titre de séjour'),
    ('NEED_HEALTH_INSURANCE_ATTESTATION', 'Attestation Sécu Sociale');


-- Lien entre contacts et besoins (need_code)
INSERT INTO ase_backend.contacts_contact_needtypes (contact_id, need_code) VALUES
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'La B-ASE'), 'NEED_GENERAL_INFO'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'La B-ASE'), 'NEED_HELP_BASE'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Refugies.info'), 'NEED_RESIDENCE_PERMIT_REQUEST'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Ma CPAM (Ameli)'), 'NEED_HEALTH_INSURANCE_ATTESTATION'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Fil santé jeune'), 'NEED_SEXUALITY_ADVICE'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'STOP Homophobie'), 'NEED_BULLYING_HELP'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Enfance maltraitée'), 'NEED_PROTECTION'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Prévention suicide'), 'NEED_SUPPORT'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Urgence médicale (SAMU)'), 'NEED_EMERGENCY_DOCTOR'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Pompiers'), 'NEED_EMERGENCY'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Police'), 'NEED_POLICE'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Stop harcèlement'), 'NEED_BULLYING_HOTLINE'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Défenseur des droits'), 'NEED_RIGHTS_DEFENSE'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'Violence femmes infos'), 'NEED_VIOLENCE_HELP'),
    ((SELECT id FROM ase_backend.contacts WHERE denomination = 'LICRA (Ligue Internationale Contre le Racisme et l''Antisémitisme)'), 'NEED_DISCRIMINATION_DEFENSE');
