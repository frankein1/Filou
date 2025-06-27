-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

CREATE TABLE IF NOT EXISTS answer_form
(
   id             bigserial,
   id_form        bigint        NOT NULL,
   child_id       bigint        NOT NULL,
   sent_date      timestamp     NOT NULL,
   started_date   timestamptz,
   ended_date     timestamptz,
   answer_status  varchar(50)   DEFAULT 0 NOT NULL,
   pro_id         bigint        NOT NULL,
   user_score     integer,
   max_score      integer
);

-- Column id is associated with sequence ase_backend.answer_form_id_seq

ALTER TABLE answer_form
   ADD CONSTRAINT answer_form_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS answers
(
   id                  bigserial,
   text                varchar     NOT NULL,
   score               integer,
   question_id         bigint      NOT NULL,
   form_link_id        bigint,
   questions_group_id  bigint,
   external_id         bigint
);

-- Column id is associated with sequence ase_backend.answers_id_seq

ALTER TABLE answers
   ADD CONSTRAINT answers_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS categories
(
   id                bigserial,
   categories_id     bigint         NOT NULL,
   categories_label  varchar(100)   NOT NULL,
   categories_type   varchar(100)
);

ALTER TABLE categories
   ADD CONSTRAINT event_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS child
(
   id_child                 bigserial,
   external_id              varchar(100)   NOT NULL,
   id_department            bigint         NOT NULL,
   exit_ase_date            date,
   entry_ase_date           date,
   number_of_siblings       integer,
   disability_notification  boolean        NOT NULL,
   disability_type          varchar(250),
   id_user                  bigint,
   nextcloud_group          varchar(500)   NOT NULL,
   source_department        boolean        NOT NULL,
   created_date             timestamp      NOT NULL,
   updated_date             timestamp,
   need_nextcloud_update    boolean        DEFAULT false NOT NULL,
   id_person                bigint         NOT NULL,
   need_nextcloud_folders   boolean        DEFAULT false NOT NULL
);

-- Column id_child is associated with sequence ase_backend.child_id_child_seq

ALTER TABLE child
   ADD CONSTRAINT child_pkey
   PRIMARY KEY (id_child);

CREATE UNIQUE INDEX idx_child_user ON ase_backend.child USING btree (id_user);
CREATE UNIQUE INDEX idx_child_nextcloud_group ON ase_backend.child USING btree (nextcloud_group);
CREATE UNIQUE INDEX idx_family_ext_id_dep ON ase_backend.child USING btree (id_department, external_id);
CREATE UNIQUE INDEX idx_child_person ON ase_backend.child USING btree (id_person);

CREATE TABLE IF NOT EXISTS child_family
(
   id_child_family       bigserial,
   id_child              bigint        NOT NULL,
   id_family             bigint        NOT NULL,
   source_department     boolean       NOT NULL,
   created_date          timestamp     NOT NULL,
   parental_authority    boolean       DEFAULT false NOT NULL,
   visitation_right      varchar(10)   NOT NULL,
   visitation_frequency  varchar(15),
   housing_right         boolean       NOT NULL,
   housing_frequency     varchar(15),
   outing_right          boolean,
   outing_frequency      varchar(15)
);

-- Column id_child_family is associated with sequence ase_backend.child_family_id_child_family_seq

ALTER TABLE child_family
   ADD CONSTRAINT child_parent_pkey
   PRIMARY KEY (id_child_family);

CREATE UNIQUE INDEX idx_child_parent_unique ON ase_backend.child_family USING btree (id_family, id_child);

CREATE TABLE IF NOT EXISTS child_professional
(
   id_child_professional  bigserial,
   id_child               bigint      NOT NULL,
   id_professional        bigint      NOT NULL,
   source_department      boolean     NOT NULL,
   created_date           timestamp   NOT NULL
);

-- Column id_child_professional is associated with sequence ase_backend.child_professional_id_child_professional_seq

ALTER TABLE child_professional
   ADD CONSTRAINT child_professional_pkey
   PRIMARY KEY (id_child_professional);

CREATE UNIQUE INDEX idx_child_pro_unique ON ase_backend.child_professional USING btree (id_professional, id_child);

CREATE TABLE IF NOT EXISTS child_structure
(
   id_child_structure  bigserial,
   id_child            bigint      NOT NULL,
   id_structure        bigint      NOT NULL,
   source_department   boolean     NOT NULL,
   created_date        timestamp   NOT NULL
);

-- Column id_child_structure is associated with sequence ase_backend.child_structure_id_child_structure_seq

ALTER TABLE child_structure
   ADD CONSTRAINT child_structure_pkey
   PRIMARY KEY (id_child_structure);

CREATE UNIQUE INDEX idx_child_structure_unique ON ase_backend.child_structure USING btree (id_structure, id_child);

CREATE TABLE IF NOT EXISTS commentary
(
   id                 bigserial,
   commentary         varchar     NOT NULL,
   thematic_sheet_id  bigint,
   answer_form_id     bigint      NOT NULL,
   type               bigint      NOT NULL
);

-- Column id is associated with sequence ase_backend.commentary_id_seq

ALTER TABLE commentary
   ADD CONSTRAINT commentary_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS department
(
   id_department              bigserial,
   code                       varchar(3)     NOT NULL,
   name                       varchar(100)   NOT NULL,
   keycloak_client_id         varchar(50),
   permission_departement_id  bigint
);

-- Column id_department is associated with sequence ase_backend.department_id_department_seq

ALTER TABLE department
   ADD CONSTRAINT department_pkey
   PRIMARY KEY (id_department);

CREATE UNIQUE INDEX department_code_key ON ase_backend.department USING btree (code);
CREATE UNIQUE INDEX department_name_key ON ase_backend.department USING btree (name);
CREATE UNIQUE INDEX department_client_id_idx ON ase_backend.department USING btree (keycloak_client_id);

CREATE TABLE IF NOT EXISTS document_category
(
   id               bigserial,
   category_label   varchar(100)   NOT NULL,
   document_name    varchar(100)   NOT NULL,
   visible          boolean        DEFAULT true NOT NULL,
   category_code    varchar(50)    NOT NULL,
   permission_code  varchar(100)
);

-- Column id is associated with sequence ase_backend.document_category_id_seq

ALTER TABLE document_category
   ADD CONSTRAINT document_category_pkey
   PRIMARY KEY (id);

CREATE UNIQUE INDEX document_category_unique ON ase_backend.document_category USING btree (category_label, document_name);

CREATE TABLE IF NOT EXISTS education
(
   id_education      bigserial,
   id_child          bigint      NOT NULL,
   education_data    jsonb       NOT NULL,
   last_modified_at  date        DEFAULT CURRENT_DATE
);

-- Column id_education is associated with sequence ase_backend.education_id_education_seq

ALTER TABLE education
   ADD CONSTRAINT education_pkey
   PRIMARY KEY (id_education);

CREATE TABLE IF NOT EXISTS event
(
   event_id     bigserial,
   child_id     bigint         NOT NULL,
   name         varchar(50)    NOT NULL,
   category_id  bigint         NOT NULL,
   start_date   date           NOT NULL,
   end_date     date,
   place        varchar(255),
   link_url     varchar(255),
   comment      text
);

-- Column event_id is associated with sequence ase_backend.event_event_id_seq

ALTER TABLE event
   ADD CONSTRAINT event_pkey1
   PRIMARY KEY (event_id);

CREATE TABLE IF NOT EXISTS family
(
   id_family              bigserial,
   external_id            varchar(100),
   relation_description   text,
   id_relation            bigint         NOT NULL,
   id_user                bigint,
   source_department      boolean        NOT NULL,
   created_date           timestamp      NOT NULL,
   updated_date           timestamp,
   id_department          bigint         NOT NULL,
   need_nextcloud_update  boolean        DEFAULT false NOT NULL,
   deceased_date          date,
   id_person              bigint         NOT NULL
);

-- Column id_family is associated with sequence ase_backend.family_id_family_seq

ALTER TABLE family
   ADD CONSTRAINT parent_pkey
   PRIMARY KEY (id_family);

CREATE UNIQUE INDEX idx_family_user ON ase_backend.family USING btree (id_user);
CREATE UNIQUE INDEX idx_child_ext_id_dep ON ase_backend.family USING btree (id_department, external_id);
CREATE UNIQUE INDEX idx_family_person ON ase_backend.family USING btree (id_person);


CREATE TABLE IF NOT EXISTS form
(
   id        bigserial,
   title     varchar     NOT NULL,
   deadline  timestamp,
   id_user   bigint
);

-- Column id is associated with sequence ase_backend.form_id_seq

ALTER TABLE form
   ADD CONSTRAINT form_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS form_link
(
   id        bigserial,
   category  varchar(255)   NOT NULL,
   url       varchar(255)   NOT NULL,
   age       integer        NOT NULL,
   title     varchar(255)   NOT NULL
);

ALTER TABLE form_link
   ADD CONSTRAINT tuto_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS form_link_activity
(
   id          bigserial,
   tuto_id     bigint      NOT NULL,
   click_date  timestamp   NOT NULL,
   child_id    bigint      NOT NULL
);

-- Column id is associated with sequence ase_backend.form_link_activity_id_seq

ALTER TABLE form_link_activity
   ADD CONSTRAINT form_link_activity_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS health
(
   id_health    bigserial,
   id_child     bigint      NOT NULL,
   health_data  jsonb       NOT NULL
);

-- Column id_health is associated with sequence ase_backend.health_id_health_seq

ALTER TABLE health
   ADD CONSTRAINT health_pkey
   PRIMARY KEY (id_health);

CREATE TABLE IF NOT EXISTS hobbies
(
   id_hobbies        bigserial,
   id_child          bigint      NOT NULL,
   hobbies_data      jsonb       NOT NULL,
   last_modified_at  date        DEFAULT CURRENT_DATE
);

-- Column id_hobbies is associated with sequence ase_backend.hobbies_id_hobbies_seq

ALTER TABLE hobbies
   ADD CONSTRAINT hobbies_pkey
   PRIMARY KEY (id_hobbies);

CREATE TABLE IF NOT EXISTS life_habits
(
   id_life_habits  bigserial,
   id_child        bigint      NOT NULL,
   habits_data     jsonb
);

-- Column id_life_habits is associated with sequence ase_backend.life_habits_id_life_habits_seq

ALTER TABLE life_habits
   ADD CONSTRAINT life_habits_pkey
   PRIMARY KEY (id_life_habits);

CREATE TABLE IF NOT EXISTS medical_professions
(
   id_medical_professions  bigserial,
   name                    varchar(255)   NOT NULL
);

-- Column id_medical_professions is associated with sequence ase_backend.medical_professions_id_medical_professions_seq

ALTER TABLE medical_professions
   ADD CONSTRAINT medical_professions_pkey
   PRIMARY KEY (id_medical_professions);

CREATE TABLE IF NOT EXISTS nextcloud_file
(
   file_id   varchar   NOT NULL,
   metadata  jsonb     NOT NULL
);

ALTER TABLE nextcloud_file
   ADD CONSTRAINT nextcloud_file_pkey
   PRIMARY KEY (file_id);

CREATE TABLE IF NOT EXISTS notification
(
   id_notification        bigserial,
   id_user_recipient      bigint         NOT NULL,
   id_child               bigint,
   message                text,
   seen                   boolean        DEFAULT false,
   created_date           timestamp      NOT NULL,
   updated_date           timestamp      NOT NULL,
   answer_form_id         bigint,
   id_notification_model  bigint         NOT NULL,
   status                 varchar(50)    NOT NULL,
   id_user_sender         bigint,
   subject                varchar(500)
);

ALTER TABLE notification
   ADD CONSTRAINT notification_pkey
   PRIMARY KEY (id_notification);

CREATE INDEX IF NOT EXISTS idx_notification_user ON ase_backend.notification USING btree (id_user_recipient);
CREATE INDEX IF NOT EXISTS idx_notification_seen ON ase_backend.notification USING btree (seen);

CREATE TABLE IF NOT EXISTS notification_model
(
   id_notification_model  bigserial,
   message                text,
   email_template_name    varchar(100),
   email_subject          varchar(500),
   channel                varchar(50)    NOT NULL,
   type                   varchar(50)    NOT NULL,
   sub_type               varchar(50)    NOT NULL,
   enabled                boolean        NOT NULL,
   CONSTRAINT check_notification_channel CHECK (((channel) = ANY ((ARRAY['EMAIL', 'PUSH', 'SMS']))))
);

-- Column id_notification_model is associated with sequence ase_backend.notification_model_id_notification_model_seq

ALTER TABLE notification_model
   ADD CONSTRAINT notification_model_pkey
   PRIMARY KEY (id_notification_model);

CREATE UNIQUE INDEX idx_notification_model ON ase_backend.notification_model USING btree (channel, type, sub_type);

CREATE TABLE IF NOT EXISTS permission
(
   id_permission        bigserial,
   code_permission      varchar       NOT NULL,
   type_permission      varchar(20)   NOT NULL,
   level_permission     integer,
   id_permission_group  bigint,
   sort_order           integer       DEFAULT 100 NOT NULL,
   CONSTRAINT type_permission_check CHECK (((type_permission) = ANY ((ARRAY['USER', 'CHILD', 'USER_CHILD']))))
);

-- Column id_permission is associated with sequence ase_backend.permission_id_permission_seq

ALTER TABLE permission
   ADD CONSTRAINT permission_pkey
   PRIMARY KEY (id_permission);

CREATE UNIQUE INDEX idx_permission ON ase_backend.permission USING btree (code_permission);

CREATE TABLE IF NOT EXISTS permission_group
(
   id_permission_group  bigserial,
   group_code           varchar(50)    NOT NULL,
   label                varchar(100)   NOT NULL,
   sort_order           integer        NOT NULL,
   navigation_code      varchar(50),
   visible              boolean        DEFAULT false NOT NULL
);

-- Column id_permission_group is associated with sequence ase_backend.permission_group_id_permission_group_seq

ALTER TABLE permission_group
   ADD CONSTRAINT permission_group_pkey
   PRIMARY KEY (id_permission_group);

CREATE UNIQUE INDEX idx_group_code ON ase_backend.permission_group USING btree (group_code);

CREATE TABLE IF NOT EXISTS permission_user_override
(
   id_permission_override  bigserial,
   id_user                 bigint        NOT NULL,
   id_permission           bigint        NOT NULL,
   id_child                bigint,
   override_type           varchar(20)   NOT NULL
);

-- Column id_permission_override is associated with sequence ase_backend.permission_user_override_id_permission_override_seq

ALTER TABLE permission_user_override
   ADD CONSTRAINT permission_user_override_pkey
   PRIMARY KEY (id_permission_override);

CREATE UNIQUE INDEX idx_perm_override ON ase_backend.permission_user_override USING btree (id_child, id_permission, id_user);
CREATE UNIQUE INDEX idx_perm_override_user ON ase_backend.permission_user_override USING btree (id_user, id_permission) WHERE (id_child IS NULL);

CREATE TABLE IF NOT EXISTS person
(
   id_person                     bigserial,
   last_name                     varchar(100)   NOT NULL,
   first_name                    varchar(100)   NOT NULL,
   all_first_names               varchar(100),
   date_of_birth                 date,
   place_of_birth                varchar(100),
   email                         varchar(200),
   created_date                  timestamp      NOT NULL,
   type                          varchar(20)    NOT NULL,
   id_department                 bigint         NOT NULL,
   phone                         varchar(15),
   mobile_phone                  varchar(15),
   work_phone                    varchar(15),
   city                          varchar(100),
   postal_code                   varchar(5),
   address                       varchar(150),
   address_additional_details    varchar(150),
   address_additional_details_2  varchar(150),
   additional_recipient_details  varchar(150),
   updated_date                  timestamp,
   CONSTRAINT person_type CHECK (((type) = ANY ((ARRAY['CHILD', 'FAMILY', 'PROFESSIONAL'])))),
   CONSTRAINT person_email CHECK ((((type) = ANY ((ARRAY['CHILD', 'FAMILY']))) OR (email IS NOT NULL))),
   CONSTRAINT person_date_of_birth CHECK ((((type) = ANY ((ARRAY['PROFESSIONAL', 'FAMILY']))) OR (date_of_birth IS NOT NULL))),
   CONSTRAINT profile_type CHECK (((type) = ANY ((ARRAY['CHILD', 'FAMILY', 'PROFESSIONAL']))))
);

-- Column id_person is associated with sequence ase_backend.person_id_person_seq

ALTER TABLE person
   ADD CONSTRAINT person_pkey
   PRIMARY KEY (id_person);

CREATE UNIQUE INDEX idx_person_email ON ase_backend.person USING btree (email);

CREATE TABLE IF NOT EXISTS placement
(
   id                     bigserial,
   child_id               bigint         NOT NULL,
   categories_id          bigint         NOT NULL,
   placement_detail       varchar(100)   NOT NULL,
   placement_description  text,
   placement_start_date   date           NOT NULL,
   placement_end_date     date,
   id_professional        bigint,
   source_department      boolean        NOT NULL,
   created_date           timestamp      NOT NULL,
   updated_date           timestamp,
   placement_name         varchar(50)    NOT NULL,
   type_of_support        varchar(15),
   structure_id           bigint,
   id_placement           varchar(100)   NOT NULL,
   id_department          bigint         NOT NULL
);

ALTER TABLE placement
   ADD CONSTRAINT event_child_pkey
   PRIMARY KEY (id);

CREATE UNIQUE INDEX idx_placement_ex ON ase_backend.placement USING btree (id_placement, id_department);

CREATE TABLE IF NOT EXISTS portrait
(
   id_portrait    bigserial,
   id_child       bigint      NOT NULL,
   portrait_data  jsonb       NOT NULL
);

-- Column id_portrait is associated with sequence ase_backend.portrait_id_portrait_seq

ALTER TABLE portrait
   ADD CONSTRAINT portrait_pkey
   PRIMARY KEY (id_portrait);

CREATE TABLE IF NOT EXISTS procedure
(
   procedure_id       bigserial,
   child_id           bigint         NOT NULL,
   category_id        bigint,
   procedure_title    varchar(50)    NOT NULL,
   is_required        boolean        DEFAULT false,
   event_description  text,
   event_start_date   date,
   event_end_date     date,
   link               varchar(500)
);

-- Column procedure_id is associated with sequence ase_backend.procedure_procedure_id_seq

ALTER TABLE procedure
   ADD CONSTRAINT procedure_pkey
   PRIMARY KEY (procedure_id);

CREATE TABLE IF NOT EXISTS professional
(
   id_professional        bigserial,
   actor_type             varchar(50),
   short_description      varchar(100),
   external_id            varchar(100),
   id_user                bigint         NOT NULL,
   source_department      boolean        NOT NULL,
   created_date           timestamp      NOT NULL,
   updated_date           timestamp,
   need_nextcloud_update  boolean        DEFAULT false NOT NULL,
   id_department          bigint         NOT NULL,
   groupe_vie             varchar(25),
   id_person              bigint         NOT NULL
);

-- Column id_professional is associated with sequence ase_backend.professional_id_professional_seq

ALTER TABLE professional
   ADD CONSTRAINT professional_pkey
   PRIMARY KEY (id_professional);

CREATE UNIQUE INDEX idx_pro_ext_id_dep ON ase_backend.professional USING btree (id_department, external_id);
CREATE UNIQUE INDEX idx_professional_user ON ase_backend.professional USING btree (id_user);
CREATE UNIQUE INDEX idx_professional_person ON ase_backend.professional USING btree (id_person);

CREATE TABLE IF NOT EXISTS professional_structure
(
   id               bigserial,
   structure_id     bigint      NOT NULL,
   professional_id  bigint      NOT NULL,
   start_date       date,
   end_date         date,
   manage_right     boolean     DEFAULT false
);

-- Column id is associated with sequence ase_backend.professional_structure_id_seq

ALTER TABLE professional_structure
   ADD CONSTRAINT professional_structure_pkey
   PRIMARY KEY (id);

ALTER TABLE professional_structure
   ADD CONSTRAINT professional_structure_key UNIQUE (professional_id);

CREATE UNIQUE INDEX professional_id_idx ON ase_backend.professional_structure USING btree (professional_id);

CREATE TABLE IF NOT EXISTS profile
(
   id_profile      bigserial,
   profile_id_ext  integer       NOT NULL,
   profile_label   varchar(30)   NOT NULL,
   profile_code    varchar(50),
   sort_order      integer,
   profile_type    varchar(50)   NOT NULL
);

-- Column id_profile is associated with sequence ase_backend.profile_id_profile_seq

ALTER TABLE profile
   ADD CONSTRAINT profile_pkey
   PRIMARY KEY (id_profile);

CREATE UNIQUE INDEX profile_profile_id_key ON ase_backend.profile USING btree (profile_id_ext);
CREATE UNIQUE INDEX profile_profile_label_key ON ase_backend.profile USING btree (profile_label);

CREATE TABLE IF NOT EXISTS profile_permission
(
   id_profile_permission  bigserial,
   id_permission          bigint      NOT NULL,
   id_profile             bigint      NOT NULL,
   id_department          bigint      DEFAULT 0 NOT NULL
);

-- Column id_profile_permission is associated with sequence ase_backend.profile_permission_id_profile_permission_seq

ALTER TABLE profile_permission
   ADD CONSTRAINT profile_permission_pkey
   PRIMARY KEY (id_profile_permission);

CREATE UNIQUE INDEX profile_permission_idx ON ase_backend.profile_permission USING btree (id_profile, id_permission, id_department);

CREATE TABLE IF NOT EXISTS question
(
   id                 bigserial,
   question           varchar     NOT NULL,
   question_type      varchar     NOT NULL,
   thematic_sheet_id  bigint,
   mandatory          boolean     DEFAULT false NOT NULL,
   question_group_id  bigint,
   external_id        bigint      NOT NULL
);

-- Column id is associated with sequence ase_backend.question_id_seq

ALTER TABLE question
   ADD CONSTRAINT question_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS question_answers
(
   id              bigserial,
   id_question     bigint      NOT NULL,
   id_answer       bigint      NOT NULL,
   id_answer_form  bigint      NOT NULL
);

-- Column id is associated with sequence ase_backend.question_answers_id_seq

ALTER TABLE question_answers
   ADD CONSTRAINT question_answers_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS questions_group
(
   group_id  bigserial   NOT NULL
);

ALTER TABLE questions_group
   ADD CONSTRAINT questions_group_pk
   PRIMARY KEY (group_id);

CREATE TABLE IF NOT EXISTS relationship
(
   id_relationship     bigserial,
   relation_code       varchar(10)   NOT NULL,
   relationship_label  varchar(30)   NOT NULL
);

-- Column id_relationship is associated with sequence ase_backend.relationship_id_relationship_seq

ALTER TABLE relationship
   ADD CONSTRAINT relationship_pkey
   PRIMARY KEY (id_relationship);

CREATE UNIQUE INDEX relationship_relationship_label_key ON ase_backend.relationship USING btree (relationship_label);
CREATE UNIQUE INDEX relationship_relation_id_key ON ase_backend.relationship USING btree (relation_code);

CREATE TABLE IF NOT EXISTS school_classes
(
   id_school_classes  bigserial,
   name               varchar(255)   NOT NULL
);

-- Column id_school_classes is associated with sequence ase_backend.school_classes_id_school_classes_seq

ALTER TABLE school_classes
   ADD CONSTRAINT school_classes_pkey
   PRIMARY KEY (id_school_classes);

CREATE TABLE IF NOT EXISTS school_professions
(
   id_school_professions  bigserial,
   name                   varchar(255)   NOT NULL
);

-- Column id_school_professions is associated with sequence ase_backend.school_professions_id_school_professions_seq

ALTER TABLE school_professions
   ADD CONSTRAINT school_professions_pkey
   PRIMARY KEY (id_school_professions);

CREATE TABLE IF NOT EXISTS shedlock
(
   name        varchar(64)    NOT NULL,
   lock_until  timestamp      NOT NULL,
   locked_at   timestamp      NOT NULL,
   locked_by   varchar(255)   NOT NULL
);

ALTER TABLE shedlock
   ADD CONSTRAINT shedlock_pkey
   PRIMARY KEY (name);

CREATE TABLE IF NOT EXISTS structure
(
   id                    bigserial,
   external_id           varchar(100)   NOT NULL,
   structure_name        varchar(100)   NOT NULL,
   short_description     varchar(250),
   long_description      text,
   location_details      varchar(500),
   available_places      integer,
   project_type          varchar(100),
   recipient_complement  varchar(100),
   address               varchar(150),
   address_complement    varchar(100),
   address_complement_2  varchar(100),
   postal_code           varchar(5),
   city                  varchar(100),
   source_department     boolean        NOT NULL,
   created_date          timestamp      NOT NULL,
   updated_date          timestamp,
   id_department         bigint         NOT NULL,
   last_name             varchar(64),
   first_name            varchar(50),
   email                 varchar(64),
   type_structure        varchar(10),
   CONSTRAINT check_type_structure CHECK ((((type_structure) = ANY ((ARRAY['SERVICE', 'STRUCTURE']))) OR (type_structure IS NULL)))
);

-- Column id is associated with sequence ase_backend.structure_id_seq

ALTER TABLE structure
   ADD CONSTRAINT structure_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS thematic_form
(
   thematic_form_id   bigserial,
   form_id            bigint,
   thematic_sheet_id  bigint,
   score              integer
);

-- Column thematic_form_id is associated with sequence ase_backend.thematic_form_thematic_form_id_seq

ALTER TABLE thematic_form
   ADD CONSTRAINT thematic_form_pkey
   PRIMARY KEY (thematic_form_id);

CREATE TABLE IF NOT EXISTS thematic_sheet
(
   id             bigserial,
   title          varchar     NOT NULL,
   id_department  bigint      NOT NULL,
   external_id    bigint      NOT NULL
);

-- Column id is associated with sequence ase_backend.thematic_sheet_id_seq

ALTER TABLE thematic_sheet
   ADD CONSTRAINT thematic_sheet_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS tracking_change
(
   id            bigserial,
   code          text,
   created_date  timestamp   NOT NULL,
   id_user       bigint,
   id_child      bigint
);

-- Column id is associated with sequence ase_backend.tracking_change_id_seq

ALTER TABLE tracking_change
   ADD CONSTRAINT tracking_change_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS tracking_csv_content
(
   id                  bigserial,
   file_name           varchar(255)   NOT NULL,
   id_department       bigint,
   content             bytea          NOT NULL,
   report              jsonb,
   created_date        timestamp      NOT NULL,
   file_size           bigint         NOT NULL,
   processing_time_ms  bigint         NOT NULL
);

-- Column id is associated with sequence ase_backend.tracking_csv_content_id_seq

ALTER TABLE tracking_csv_content
   ADD CONSTRAINT csv_file_content_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS tracking_error
(
   id            bigserial,
   type          varchar(100)   NOT NULL,
   code          text,
   error         text,
   created_date  timestamp      NOT NULL,
   id_user       bigint,
   id_child      bigint
);

-- Column id is associated with sequence ase_backend.tracking_error_id_seq

ALTER TABLE tracking_error
   ADD CONSTRAINT tracking_error_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS tracking_request
(
   id                               bigserial,
   creation_date                    timestamptz    NOT NULL,
   duration_ms                      bigint         NOT NULL,
   uri                              text           NOT NULL,
   response_code                    integer        NOT NULL,
   ui_version                       varchar(100),
   user_time                        timestamptz,
   access_token_expiration_date     timestamptz,
   refresh_token_expiration_date    timestamptz,
   nextcloud_token_expiration_date  timestamptz,
   user_id                          bigint
);

-- Column id is associated with sequence ase_backend.tracking_request_id_seq

ALTER TABLE tracking_request
   ADD CONSTRAINT request_info_pkey
   PRIMARY KEY (id);

CREATE TABLE IF NOT EXISTS "user"
(
   id_user                bigserial,
   creation_date          timestamp,
   keycloak_id            varchar(100),
   nextcloud_id           varchar(200),
   id_profile             bigint         NOT NULL,
   init_nextcloud_done    boolean        DEFAULT false,
   status                 varchar(100)   NOT NULL,
   last_login_date        timestamp,
   id_person              bigint         NOT NULL,
   date_first_connection  timestamp,
   cgu_validation_date    timestamp,
   CONSTRAINT check_status CHECK (((status) = ANY ((ARRAY['ACTIVE', 'TO_LOCK', 'LOCKED']))))
);

-- Column id_user is associated with sequence ase_backend.user_id_user_seq

ALTER TABLE "user"
   ADD CONSTRAINT user_pkey
   PRIMARY KEY (id_user);


ALTER SEQUENCE person_id_person_seq INCREMENT BY 100;
ALTER SEQUENCE child_id_child_seq INCREMENT BY 100;
ALTER SEQUENCE TRACKING_ERROR_ID_SEQ INCREMENT BY 100;
ALTER SEQUENCE TRACKING_CHANGE_ID_SEQ INCREMENT BY 100;
ALTER SEQUENCE TRACKING_REQUEST_ID_SEQ INCREMENT BY 100;

--Foreign keys constraints

ALTER TABLE answer_form
  ADD CONSTRAINT fk_answer_form_child
  FOREIGN KEY (child_id) REFERENCES child(id_child);
ALTER TABLE answer_form
  ADD CONSTRAINT answer_form_form_id_fk
  FOREIGN KEY (id_form) REFERENCES form(id) ON UPDATE CASCADE ON DELETE CASCADE;
ALTER TABLE answer_form
  ADD CONSTRAINT answer_form_professional_id_professional_fk
  FOREIGN KEY (pro_id) REFERENCES professional(id_professional) ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE answers
  ADD CONSTRAINT fk_tuto
  FOREIGN KEY (form_link_id) REFERENCES form_link(id);
ALTER TABLE answers
  ADD CONSTRAINT fk_question_id
  FOREIGN KEY (question_id) REFERENCES question(id) ON UPDATE CASCADE ON DELETE CASCADE;
ALTER TABLE answers
  ADD CONSTRAINT answers_questions_group_group_id_fk
  FOREIGN KEY (questions_group_id) REFERENCES questions_group(group_id) ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE child
  ADD CONSTRAINT fk_child_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);
ALTER TABLE child
  ADD CONSTRAINT fk_child_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE child
  ADD CONSTRAINT fk_child_person
  FOREIGN KEY (id_person) REFERENCES person(id_person);

ALTER TABLE child_family
  ADD CONSTRAINT fk_child_parent_parent
  FOREIGN KEY (id_family) REFERENCES family(id_family);
ALTER TABLE child_family
  ADD CONSTRAINT fk_child_parent_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE child_professional
  ADD CONSTRAINT fk_child_pro_pro
  FOREIGN KEY (id_professional) REFERENCES professional(id_professional);
ALTER TABLE child_professional
  ADD CONSTRAINT fk_child_pro_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE child_structure
  ADD CONSTRAINT fk_child_structure_structure
  FOREIGN KEY (id_structure) REFERENCES structure(id);
ALTER TABLE child_structure
  ADD CONSTRAINT fk_child_structure_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE commentary
  ADD CONSTRAINT fk_commentary_form
  FOREIGN KEY (answer_form_id) REFERENCES answer_form(id);
ALTER TABLE commentary
  ADD CONSTRAINT fk_commentary_thematic
  FOREIGN KEY (thematic_sheet_id) REFERENCES thematic_sheet(id);

ALTER TABLE department
  ADD CONSTRAINT fk_department_permission
  FOREIGN KEY (permission_departement_id) REFERENCES department(id_department);

ALTER TABLE education
  ADD CONSTRAINT fk_education_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE event
  ADD CONSTRAINT fk_event_child
  FOREIGN KEY (child_id) REFERENCES child(id_child);
ALTER TABLE event
  ADD CONSTRAINT fk_event_category
  FOREIGN KEY (category_id) REFERENCES categories(id);

ALTER TABLE family
  ADD CONSTRAINT fk_parent_relation_label
  FOREIGN KEY (id_relation) REFERENCES relationship(id_relationship);
ALTER TABLE family
  ADD CONSTRAINT fk_family_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE family
  ADD CONSTRAINT fk_family_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);
ALTER TABLE family
  ADD CONSTRAINT fk_family_person
  FOREIGN KEY (id_person) REFERENCES person(id_person);

ALTER TABLE form
  ADD CONSTRAINT fk_form_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);

ALTER TABLE health
  ADD CONSTRAINT fk_health_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE hobbies
  ADD CONSTRAINT fk_hobbies_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE life_habits
  ADD CONSTRAINT fk_life_habits_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE notification
  ADD CONSTRAINT fk_notification_child
  FOREIGN KEY (id_child) REFERENCES child(id_child) ON DELETE SET NULL;
ALTER TABLE notification
  ADD CONSTRAINT fk_notification_user
  FOREIGN KEY (id_user_recipient) REFERENCES "user"(id_user) ON DELETE CASCADE;
ALTER TABLE notification
  ADD CONSTRAINT fk_notification_model
  FOREIGN KEY (id_notification_model) REFERENCES notification_model(id_notification_model);
ALTER TABLE notification
  ADD CONSTRAINT fk_answer_form
  FOREIGN KEY (answer_form_id) REFERENCES answer_form(id);
ALTER TABLE notification
  ADD CONSTRAINT fk_notification_user_sender
  FOREIGN KEY (id_user_sender) REFERENCES "user"(id_user);

ALTER TABLE permission
  ADD CONSTRAINT fk_permission_group
  FOREIGN KEY (id_permission_group) REFERENCES permission_group(id_permission_group);

ALTER TABLE permission_user_override
  ADD CONSTRAINT fk_permission_user_override_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE permission_user_override
  ADD CONSTRAINT fk_permission_user_override_permission
  FOREIGN KEY (id_permission) REFERENCES permission(id_permission);
ALTER TABLE permission_user_override
  ADD CONSTRAINT fk_permission_user_override_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE person
  ADD CONSTRAINT fk_person_department
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE placement
  ADD CONSTRAINT fk_event_event_child
  FOREIGN KEY (categories_id) REFERENCES categories(id);
ALTER TABLE placement
  ADD CONSTRAINT fk_categories_child_id
  FOREIGN KEY (child_id) REFERENCES child(id_child);
ALTER TABLE placement
  ADD CONSTRAINT fk_categories_id_pro
  FOREIGN KEY (id_professional) REFERENCES professional(id_professional);
ALTER TABLE placement
  ADD CONSTRAINT fk_categories_structure_id
  FOREIGN KEY (structure_id) REFERENCES structure(id);
ALTER TABLE placement
  ADD CONSTRAINT fk_placement_dept
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE portrait
  ADD CONSTRAINT fk_portrait_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE procedure
  ADD CONSTRAINT fk_procedure_child
  FOREIGN KEY (child_id) REFERENCES child(id_child);
ALTER TABLE procedure
  ADD CONSTRAINT fk_procedure_category_id
  FOREIGN KEY (category_id) REFERENCES categories(id);

ALTER TABLE professional
  ADD CONSTRAINT fk_professional_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE professional
  ADD CONSTRAINT fk_pro_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);
ALTER TABLE professional
  ADD CONSTRAINT fk_professional_person
  FOREIGN KEY (id_person) REFERENCES person(id_person);

ALTER TABLE professional_structure
  ADD CONSTRAINT fk_professional_structure_professional
  FOREIGN KEY (professional_id) REFERENCES professional(id_professional);
ALTER TABLE professional_structure
  ADD CONSTRAINT fk_professional_structure_structure
  FOREIGN KEY (structure_id) REFERENCES structure(id);

ALTER TABLE profile_permission
  ADD CONSTRAINT fk_profile_perm_profile
  FOREIGN KEY (id_profile) REFERENCES profile(id_profile);
ALTER TABLE profile_permission
  ADD CONSTRAINT fk_profile_perm_perm
  FOREIGN KEY (id_permission) REFERENCES permission(id_permission);
ALTER TABLE profile_permission
  ADD CONSTRAINT fk_profile_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE question
  ADD CONSTRAINT question_questions_group_group_id_fk
  FOREIGN KEY (question_group_id) REFERENCES questions_group(group_id) ON UPDATE CASCADE ON DELETE CASCADE;
ALTER TABLE question
  ADD CONSTRAINT fk_question_thematic_sheet
  FOREIGN KEY (thematic_sheet_id) REFERENCES thematic_sheet(id);

ALTER TABLE question_answers
  ADD CONSTRAINT fk_question_answers_question
  FOREIGN KEY (id_question) REFERENCES question(id);
ALTER TABLE question_answers
  ADD CONSTRAINT fk_question_answers_answer
  FOREIGN KEY (id_answer) REFERENCES answers(id);
ALTER TABLE question_answers
  ADD CONSTRAINT fk_question_answers_form
  FOREIGN KEY (id_answer_form) REFERENCES answer_form(id);

ALTER TABLE structure
  ADD CONSTRAINT fk_struct_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE thematic_form
  ADD CONSTRAINT fk_thematic_form_form
  FOREIGN KEY (form_id) REFERENCES form(id);
ALTER TABLE thematic_form
  ADD CONSTRAINT fk_thematic_form_thematic_sheet
  FOREIGN KEY (thematic_sheet_id) REFERENCES thematic_sheet(id);

ALTER TABLE thematic_sheet
  ADD CONSTRAINT fk_thematic_sheet_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE tracking_change
  ADD CONSTRAINT fk_tracking_id_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE tracking_change
  ADD CONSTRAINT fk_tracking_id_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE tracking_csv_content
  ADD CONSTRAINT fk_csv_file_dep
  FOREIGN KEY (id_department) REFERENCES department(id_department);

ALTER TABLE tracking_error
  ADD CONSTRAINT fk_tracking_id_user
  FOREIGN KEY (id_user) REFERENCES "user"(id_user);
ALTER TABLE tracking_error
  ADD CONSTRAINT fk_tracking_id_child
  FOREIGN KEY (id_child) REFERENCES child(id_child);

ALTER TABLE tracking_request
  ADD CONSTRAINT fk_tracking_request_user
  FOREIGN KEY (user_id) REFERENCES "user"(id_user);

ALTER TABLE "user"
  ADD CONSTRAINT fk_user_profile
  FOREIGN KEY (id_profile) REFERENCES profile(id_profile);
ALTER TABLE "user"
  ADD CONSTRAINT fk_user_person
  FOREIGN KEY (id_person) REFERENCES person(id_person);

