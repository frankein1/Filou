-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

INSERT INTO department (id_department, code,name) VALUES (0, '00','France');

INSERT INTO department (code,name) 
VALUES
  ('01','Ain'),
  ('02','Aisne'),
  ('03','Allier'),
  ('04','Alpes de Haute Provence'),
  ('05','Hautes-Alpes'),
  ('06','Alpes-Maritimes'),
  ('07','Ardèche'),
  ('08','Ardennes'),
  ('09','Ariège'),
  ('26','Drôme'),
  ('978','Saint-Martin'),
  ('10','Aube'),
  ('11','Aude'),
  ('12','Aveyron'),
  ('13','Bouches-du-Rhône'),
  ('14','Calvados'),
  ('15','Cantal'),
  ('16','Charente'),
  ('17','Charente-Maritime'),
  ('18','Cher'),
  ('19','Corrèze'),
  ('2A','Corse-du-Sud'),
  ('2B','Haute-Corse'),
  ('21','Côte-d''Or'),
  ('22','Côtes-d''Armor '),
  ('23','Creuse'),
  ('24','Dordogne'),
  ('25','Doubs'),
  ('27','Eure'),
  ('28','Eure-et-Loir'),
  ('29','Finistère'),
  ('30','Gard'),
  ('31','Haute-Garonne'),
  ('32','Gers'),
  ('33','Gironde'),
  ('34','Hérault'),
  ('35','Ille-et-Vilaine'),
  ('36','Indre'),
  ('37','Indre-et-Loire'),
  ('38','Isère'),
  ('39','Jura'),
  ('40','Landes'),
  ('41','Loir et Cher'),
  ('42','Loire'),
  ('43','Haute-Loire'),
  ('44','Loire-Atlantique'),
  ('45','Loiret'),
  ('46','Lot'),
  ('47','Lot-et-Garonne'),
  ('48','Lozère'),
  ('49','Maine-et-Loire'),
  ('50','Manche'),
  ('51','Marne'),
  ('52','Haute-Marne'),
  ('53','Mayenne'),
  ('54','Meurthe-et-Moselle'),
  ('55','Meuse'),
  ('56','Morbihan'),
  ('57','Moselle'),
  ('58','Nièvre'),
  ('59','Nord'),
  ('60','Oise'),
  ('61','Orne'),
  ('62','Pas-de-Calais '),
  ('63','Puy-de-Dôme '),
  ('64','Pyrénées-Atlantiques'),
  ('65','Hautes-Pyrénées'),
  ('66','Pyrénées-Orientales'),
  ('67','Bas-Rhin'),
  ('68','Haut-Rhin'),
  ('69','Rhône'),
  ('70','Haute-Saône'),
  ('71','Saône-et-Loire'),
  ('72','Sarthe'),
  ('73','Savoie'),
  ('74','Haute-Savoie'),
  ('75','Paris'),
  ('76','Seine-Maritime'),
  ('77','Seine-et-Marne'),
  ('78','Yvelines'),
  ('79','Deux-Sèvres '),
  ('80','Somme'),
  ('81','Tarn'),
  ('82','Tarn-et-Garonne'),
  ('84','Vaucluse'),
  ('85','Vendée'),
  ('86','Vienne'),
  ('87','Haute-Vienne'),
  ('88','Vosges'),
  ('89','Yonne'),
  ('90','Terr. de Belfort'),
  ('91','Essonne'),
  ('92','Hauts-de-Seine'),
  ('93','Seine-Saint-Denis'),
  ('94','Val-de-Marne'),
  ('95','Val-D''Oise'),
  ('971','Guadeloupe'),
  ('972','Martinique'),
  ('973','Guyane'),
  ('974','La Réunion'),
  ('976','Mayotte'),
  ('975','Saint-Pierre et Miquelon'),
  ('83','Var');

update department set permission_departement_id=(select id_department from department where code='00');

INSERT INTO relationship (relation_code,relationship_label) 
VALUES
  ('1','PARENT'),
  ('2','FRERE'),
  ('3','SOEUR'),
  ('4','GRAND-PARENT'),
  ('5','TUTEUR'),
  ('6','TANTE'),
  ('7','ONCLE'),
  ('8','TDC (Tier de confiance)'),
  ('9','AUTRES');


INSERT INTO categories (categories_id,categories_label,categories_type) 
VALUES
  (1,'Assistant familial','Placement'),
  (9,'Lycée','Scolarité'),
  (10,'Collège','Scolarité'),
  (11,'Crèche','Scolarité'),
  (12,'Ecole','Scolarité'),
  (13,'Autres','Autres'),
  (14,'prise en charge medicale et paramedicales','Soin'),
  (15,'Activités extrascolaires','Loisirs'),
  (16,'Administrative','Démarche'),
  (17,'Santé','Démarche'),
  (18,'Décès','Evènement'),
  (19,'Naissance','Evènement'),
  (20,'Anniversaire','Evènement'),
  (21,'Déménagement','Evènement'),
  (2,'En attente','Placement'),
  (3,'Structure Collective','Placement'),
  (4,'Famille','Mesure à domicile'),
  (5,'Internat (scolaire)','Placement'),
  (6,'Structure médico- sociale / Structure de Soin','Placement'),
  (7,'Service appartement ','Placement');


INSERT INTO profile (profile_id_ext,profile_label,profile_code,sort_order,profile_type) 
VALUES
  (1,'Référent ASE','REFERENT',6,'PROFESSIONAL'),
  (2,'Assistant familial','FAMILY_ASSISTANT',4,'PROFESSIONAL'),
  (3,'Délégué / Responsable ASE','OFFICER',8,'PROFESSIONAL'),
  (4,'Direction départementale','DEPARTMENT_MANAGER',9,'PROFESSIONAL'),
  (5,'Gestionnaire administratif','ADMINISTRATIVE_MANAGER',7,'PROFESSIONAL'),
  (6,'Educateur','EDUCATOR',5,'PROFESSIONAL'),
  (11,'Gestionnaire de structure','STRUCTURE_MANAGER',10,'PROFESSIONAL'),
  (7,'Jeune','YOUNG',0,'CHILD'),
  (8,'Jeune Majeur','YOUNG_ADULT',1,'CHILD'),
  (9,'Tuteur','SUPERVISOR',3,'FAMILY'),
  (10,'Famille','FAMILY',2,'FAMILY'),
  (12,'Tiers de confiance','TRUSTED_THIRD_PARTY',NULL,'FAMILY');

INSERT INTO permission_group (group_code,label,sort_order,navigation_code,visible) 
VALUES
  ('CHILD_PROFILE','Profil enfant',4,'CHILD_PROFILE',true),
  ('SOUVENIR','Souvenirs',6,'SOUVENIR',true),
  ('DOCUMENT_ASE','Documents (ASE)',1,'DOCUMENT',true),
  ('CONTACTS','Répertoire',5,'CONTACTS',true),
  ('AGENDA','Agenda',0,'AGENDA',true),
  ('PERMISSIONS','Droits',0,'PERMISSIONS',false),
  ('AUTONOMY','Autonomie',0,'AUTONOMY',false),
  ('SETTINGS','Paramètres',0,'SETTINGS',false),
  ('DOCUMENT_GENERAL','Documents (Scolaire/Administratif/Autres)',3,'DOCUMENT',true),
  ('DOCUMENT_SENSITIVE','Documents (Santé/Juridiques)',2,'DOCUMENT',true),
  ('CHILD_LIST','Enfants',0,'CHILD_LIST',false),
  ('CHILD_HOME','Accueil enfant',1,'CHILD_HOME',false),
  ('ADMIN','Résumé des droits',1,'ADMIN',false),
  ('STRUCTURE','Gestion des structures',1,'STRUCTURE',false),
  ('NOTIFICATIONS','Notification',0,'NOTIFICATIONS',true);

INSERT INTO permission (code_permission,type_permission,level_permission,sort_order) 
VALUES
  ('NOTIFICATION_VIEW','USER',1,93),
  ('STRUCTURE_EDIT','USER',2,11),
  ('AUTONOMY_MANAGE_VIEW','USER_CHILD',1,100),
  ('AUTONOMY_MANAGE_EDIT','USER',2,100),
  ('AUTONOMY_ANSWER_COMMENT_EDIT','USER',2,100),
  ('AUTONOMY_LIST_VIEW','CHILD',1,100),
  ('AUTONOMY_ANSWER_VIEW','USER_CHILD',1,100),
  ('AUTONOMY_ANSWER_EDIT','CHILD',2,100),
  ('TIMELINE_EDIT','CHILD',2,24),
  ('DOC_ADMINISTRATIVE_DELETE','CHILD',3,0),
  ('DOC_ADMINISTRATIVE_EDIT','CHILD',2,0),
  ('DOC_EDUCATION_DELETE','CHILD',3,3),
  ('DOC_EDUCATION_EDIT','CHILD',2,3),
  ('DOC_EDUCATION_VIEW','CHILD',1,3),
  ('CONTACTS_EDIT','CHILD',2,7),
  ('CONTACTS_VIEW','CHILD',1,7),
  ('CHILD_LIST_VIEW','USER',1,10),
  ('CHILD_HOME_VIEW','CHILD',1,99),
  ('HOBBIES_VIEW','CHILD',1,16),
  ('HYGIENE_EDIT','CHILD',2,22),
  ('HYGIENE_VIEW','CHILD',1,22),
  ('IDENTITY_EDIT','CHILD',2,13),
  ('IDENTITY_VIEW','CHILD',1,13),
  ('INTEREST_EDIT','CHILD',2,20),
  ('INTEREST_VIEW','CHILD',1,20),
  ('MEAL_EDIT','CHILD',2,23),
  ('MEAL_VIEW','CHILD',1,23),
  ('SLEEP_EDIT','CHILD',2,21),
  ('SLEEP_VIEW','CHILD',1,21),
  ('DOC_ADMINISTRATIVE_VIEW','CHILD',1,0),
  ('DOC_ASE_DELETE','CHILD',3,5),
  ('DOC_ASE_EDIT','CHILD',2,5),
  ('DOC_ASE_VIEW','CHILD',1,5),
  ('DOC_HEALTH_DELETE','CHILD',3,2),
  ('DOC_HEALTH_EDIT','CHILD',2,2),
  ('DOC_HEALTH_VIEW','CHILD',1,2),
  ('DOC_LEGAL_DELETE','CHILD',3,4),
  ('DOC_LEGAL_EDIT','CHILD',2,4),
  ('DOC_LEGAL_VIEW','CHILD',1,4),
  ('DOC_OTHER_DELETE','CHILD',3,1),
  ('DOC_OTHER_EDIT','CHILD',2,1),
  ('DOC_OTHER_VIEW','CHILD',1,1),
  ('AGENDA_EDIT','CHILD',2,8),
  ('AGENDA_VIEW','CHILD',1,8),
  ('SOUVENIR_DELETE','CHILD',3,6),
  ('SOUVENIR_EDIT','CHILD',2,6),
  ('SOUVENIR_VIEW','CHILD',1,6),
  ('RIGHTS_MANAGEMENT_EDIT','USER',2,9),
  ('RIGHTS_MANAGEMENT_VIEW','USER',1,9),
  ('ADMIN_RIGHTS_SUMMMARY','USER',1,30),
  ('ADULT_CHARACTER_EDIT','CHILD',2,19),
  ('ADULT_CHARACTER_VIEW','CHILD',1,19),
  ('CHARACTER_EDIT','CHILD',2,18),
  ('CHARACTER_VIEW','CHILD',1,18),
  ('EDUCATION_EDIT','CHILD',2,15),
  ('EDUCATION_VIEW','CHILD',1,15),
  ('FAMILY_EDIT','CHILD',2,17),
  ('FAMILY_VIEW','CHILD',1,17),
  ('HEALTH_EDIT','CHILD',2,14),
  ('HEALTH_VIEW','CHILD',1,14),
  ('HOBBIES_EDIT','CHILD',2,16),
  ('TIMELINE_VIEW','CHILD',1,24),
  ('CHILD_CREATE','USER',NULL,100);

INSERT INTO school_professions (name) 
VALUES
  ('Chef d''établissement'),
  ('Adjoints'),
  ('CPE'),
  ('Assistant d''éducation'),
  ('Enseignants'),
  ('Personnel administratif'),
  ('Assistant(e) social(e) (SSE)'),
  ('Infirmière'),
  ('Agents de service et techniciens'),
  ('Personnel de santé'),
  ('Psychologue'),
  ('Personnes référentes'),
  ('Autres');

INSERT INTO medical_professions (name) 
VALUES
  ('Allergologie'),
  ('Anesthésie-Réanimation'),
  ('Cardiologie'),
  ('Chirurgie générale'),
  ('Chirurgie orthopédique'),
  ('Chirurgie plastique et esthétique'),
  ('Chirurgie pédiatrique'),
  ('Chirurgie vasculaire'),
  ('Dentiste'),
  ('Dermatologie'),
  ('Endocrinologie'),
  ('Gastro-entérologie'),
  ('Gynécologie'),
  ('Hématologie'),
  ('Infectiologie'),
  ('Kinésithérapie'),
  ('Médecine générale'),
  ('Médecine du sport'),
  ('Néphrologie'),
  ('Neurologie'),
  ('Oncologie'),
  ('Ophtalmologie'),
  ('Orthophonie'),
  ('Orthodoncie'),
  ('Oto-rhino-laryngologie (ORL)'),
  ('Pédiatrie'),
  ('Pneumologie'),
  ('Pédopsychiatrie'),
  ('Psychiatrie'),
  ('Psychologie'),
  ('Psychomotricité'),
  ('Radiologie'),
  ('Rhumatologie'),
  ('Stomatologie'),
  ('Traumatologie'),
  ('Urologie'),
  ('Autres');


INSERT INTO school_classes (name) 
VALUES
  ('Petite Section'),
  ('Moyenne Section'),
  ('Grande Section'),
  ('CP'),
  ('CE1'),
  ('CE2'),
  ('CM1'),
  ('CM2'),
  ('6e'),
  ('5e'),
  ('4e'),
  ('3e'),
  ('2nde'),
  ('1ère'),
  ('Terminale'),
  ('CAP'),
  ('BEP'),
  ('SEGPA'),
  ('6e SEGPA'),
  ('5e SEGPA'),
  ('4e SEGPA'),
  ('3e SEGPA'),
  ('ULIS'),
  ('UPE2A'),
  ('Autres');

UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='NOTIFICATIONS') where code_permission='NOTIFICATION_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='STRUCTURE') where code_permission='STRUCTURE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_MANAGE_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_MANAGE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_ANSWER_COMMENT_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_LIST_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_ANSWER_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AUTONOMY') where code_permission='AUTONOMY_ANSWER_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='TIMELINE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_ADMINISTRATIVE_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_ADMINISTRATIVE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_EDUCATION_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_EDUCATION_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_EDUCATION_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CONTACTS') where code_permission='CONTACTS_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CONTACTS') where code_permission='CONTACTS_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_LIST') where code_permission='CHILD_LIST_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_HOME') where code_permission='CHILD_HOME_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HOBBIES_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HYGIENE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HYGIENE_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='IDENTITY_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='IDENTITY_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='INTEREST_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='INTEREST_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='MEAL_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='MEAL_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='SLEEP_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='SLEEP_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_ADMINISTRATIVE_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_ASE') where code_permission='DOC_ASE_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_ASE') where code_permission='DOC_ASE_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_ASE') where code_permission='DOC_ASE_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_HEALTH_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_HEALTH_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_HEALTH_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_LEGAL_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_LEGAL_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_SENSITIVE') where code_permission='DOC_LEGAL_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_OTHER_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_OTHER_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='DOCUMENT_GENERAL') where code_permission='DOC_OTHER_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AGENDA') where code_permission='AGENDA_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='AGENDA') where code_permission='AGENDA_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='SOUVENIR') where code_permission='SOUVENIR_DELETE';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='SOUVENIR') where code_permission='SOUVENIR_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='SOUVENIR') where code_permission='SOUVENIR_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='PERMISSIONS') where code_permission='RIGHTS_MANAGEMENT_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='PERMISSIONS') where code_permission='RIGHTS_MANAGEMENT_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='ADMIN') where code_permission='ADMIN_RIGHTS_SUMMMARY';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='ADULT_CHARACTER_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='ADULT_CHARACTER_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='CHARACTER_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='CHARACTER_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='EDUCATION_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='EDUCATION_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='FAMILY_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HEALTH_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HEALTH_VIEW';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='HOBBIES_EDIT';
UPDATE permission set id_permission_group=(select id_permission_group from permission_group where group_code='CHILD_PROFILE') where code_permission='TIMELINE_VIEW';

INSERT INTO document_category (category_label,document_name,visible,category_code,permission_code) 
VALUES
  ('Administratif','Acte de naissance',true,'ADMINISTRATIVE','DOC_ADMINISTRATIVE'),
  ('Administratif','Attestation CAF',true,'ADMINISTRATIVE','DOC_ADMINISTRATIVE'),
  ('Administratif','Attestation de responsabilité civile',true,'ADMINISTRATIVE','DOC_ADMINISTRATIVE'),
  ('Administratif','Livret de famille',true,'ADMINISTRATIVE','DOC_ADMINISTRATIVE'),
  ('Administratif','Pièces d''identité (CNI ou passeport)',true,'ADMINISTRATIVE','DOC_ADMINISTRATIVE'),
  ('ASE','16 ans',true,'ASE','DOC_ASE'),
  ('ASE','17 ans',true,'ASE','DOC_ASE'),
  ('ASE','18 ans',true,'ASE','DOC_ASE'),
  ('ASE','Attestation de suivi ASE',true,'ASE','DOC_ASE'),
  ('ASE','Autorisation de type 1',true,'ASE','DOC_ASE'),
  ('ASE','Contrat Jeune Majeur',true,'ASE','DOC_ASE'),
  ('ASE','Projet Pour l''Enfant',true,'ASE','DOC_ASE'),
  ('Scolarité','ASSR, ASSR2',true,'EDUCATION','DOC_EDUCATION'),
  ('Scolarité','Attestation de sorties scolaires',true,'EDUCATION','DOC_EDUCATION'),
  ('Scolarité','Autorisation du droit à l''image',true,'EDUCATION','DOC_EDUCATION'),
  ('Scolarité','Diplômes',true,'EDUCATION','DOC_EDUCATION'),
  ('Scolarité','Lien avec Pronote',true,'EDUCATION','DOC_EDUCATION'),
  ('Santé','Attestation Complémentaire Santé (CMU)',true,'HEALTH','DOC_HEALTH'),
  ('Santé','Attestation de Droits à la Sécurité sociale',true,'HEALTH','DOC_HEALTH'),
  ('Santé','Carnet et autorisation de vaccinations',true,'HEALTH','DOC_HEALTH'),
  ('Santé','Carte vitale',true,'HEALTH','DOC_HEALTH'),
  ('Santé','Certificat de santé',true,'HEALTH','DOC_HEALTH'),
  ('Santé','Dossier médical',true,'HEALTH','DOC_HEALTH'),
  ('Documents juridiques','Dernier rapport éducatif',true,'LEGAL','DOC_LEGAL'),
  ('Documents juridiques','Ordre de placement',true,'LEGAL','DOC_LEGAL'),
  ('Autres','Attestation CROUS',true,'OTHER','DOC_OTHER'),
  ('Autres','Attestation de recensement',true,'OTHER','DOC_OTHER'),
  ('Autres','Impôts, taxes foncières',true,'OTHER','DOC_OTHER'),
  ('Autres','Justificatif de domicile',true,'OTHER','DOC_OTHER'),
  ('Autres','RIB',true,'OTHER','DOC_OTHER'),
  ('Souvenirs','Tous',false,'SOUVENIR','SOUVENIR');


INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='STRUCTURE_EDIT'),  (select id_profile from profile where profile_code='STRUCTURE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_EDIT'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='RIGHTS_MANAGEMENT_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='RIGHTS_MANAGEMENT_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='RIGHTS_MANAGEMENT_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='RIGHTS_MANAGEMENT_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AGENDA_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_DELETE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_DELETE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_DELETE'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_DELETE'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_CREATE'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_CREATE'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_DELETE'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_DELETE'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_EDUCATION_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CONTACTS_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_LIST_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HYGIENE_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='IDENTITY_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='INTEREST_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='MEAL_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SLEEP_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ADMINISTRATIVE_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_ASE_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_DELETE'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_HEALTH_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_LEGAL_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_DELETE'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='DOC_OTHER_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='ADULT_CHARACTER_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='TIMELINE_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_DELETE'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='SOUVENIR_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='EDUCATION_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='FAMILY_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HEALTH_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='HOBBIES_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='CHILD_HOME_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='DEPARTMENT_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='STRUCTURE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='NOTIFICATION_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_LIST_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_LIST_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_EDIT'),  (select id_profile from profile where profile_code='YOUNG' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_EDIT'),  (select id_profile from profile where profile_code='YOUNG_ADULT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='FAMILY_ASSISTANT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='OFFICER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='ADMINISTRATIVE_MANAGER' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='EDUCATOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='SUPERVISOR' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='FAMILY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='TRUSTED_THIRD_PARTY' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_MANAGE_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_COMMENT_EDIT'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));
INSERT INTO profile_permission (id_permission,  id_profile,  id_department ) VALUES ( (select id_permission from permission where code_permission='AUTONOMY_ANSWER_VIEW'),  (select id_profile from profile where profile_code='REFERENT' ),  (select id_department from department where code='00'));



INSERT INTO notification_model (message,email_template_name,email_subject,channel,type,sub_type,enabled) 
VALUES
  (NULL,'mail_createInvitation.html','Le Fil - Nouveau questionnaire à remplir','EMAIL','AUTONOMY','AUTONOMY_INVITATION',true),
  (NULL,'mail_createAccount.html','Première connexion sur votre espace ASE','EMAIL','ACCOUNT','ACCOUNT_CREATION',true),
  (NULL,'mail_createEvent.html','%EVENT_NAME%','EMAIL','AGENDA','AGENDA_NEW_EVENT',true),
  (NULL,'mail_cancelEvent.html','%EVENT_NAME% a été supprimé','EMAIL','AGENDA','AGENDA_CANCEL_EVENT',true),
  (NULL,'mail_formComplete.html','Le Fil - Finalisation d''un questionnaire','EMAIL','AUTONOMY','AUTONOMY_FINISHED',true),
  (NULL,'mail_remindNotStart.html','RAPPEL- Le Fil - Nouveau questionnaire à remplir','EMAIL','AUTONOMY','AUTONOMY_REMINDER_TO_START',true),
  (NULL,'mail_remindNotFinish.html','Le Fil - Questionnaire à finaliser ou à valider','EMAIL','AUTONOMY','AUTONOMY_REMINDER_TO_FINISH',true),
  ('%NAME_PRO% t’a envoyé(e) un nouveau questionnaire. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_INVITATION',true),
  ('Bonjour, %NAME_PRO% t’a envoyé(e) un questionnaire sur ton Fil. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.

Le Fil',NULL,NULL,'SMS','AUTONOMY','AUTONOMY_INVITATION',true),
  ('Vous avez un nouveau rendez-vous %EVENT_NAME% avec %NAME_PRO%',NULL,NULL,'PUSH','AGENDA','AGENDA_NEW_EVENT',true),
  ('Bonjour, %NAME_PRO% t''a envoyé(e) un questionnaire sur ton Fil. Il est accessible dans le menu autonomie, nous te rappelons que tu es invité(e) à y répondre.

Le Fil',NULL,NULL,'SMS','AUTONOMY','AUTONOMY_REMINDER_TO_START',true),
  ('Tu as commencé ton questionnaire le %START_DATE%, %NAME_PRO% est pressé de te voir pour faire le point, merci de te connecter pour finaliser ou valider ton questionnaire.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_REMINDER_TO_FINISH',true),
  ('Bonjour, Tu as commencé ton questionnaire le %START_DATE%, %NAME_PRO% est pressé de te voir pour faire le point, merci de te connecter pour finaliser ton questionnaire

Le Fil',NULL,NULL,'SMS','AUTONOMY','AUTONOMY_REMINDER_TO_FINISH',true),
  ('%NAME_CHILD% n''a pas commencé à répondre à son questionnaire – un email, un sms et une notification lui sont envoyés.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_REMINDER_TO_START_PRO',true),
  ('%NAME_CHILD% a commencé son questionnaire, mais ne l''a pas finalisé / validé - un email, un sms et une notification lui sont envoyés.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_REMINDER_TO_FINISH_PRO',true),
  ('Votre rendez vous %EVENT_NAME% avec %NAME_PRO% a été supprimé.',NULL,NULL,'PUSH','AGENDA','AGENDA_CANCEL_EVENT',true),
  ('Rappel : %NAME_PRO% t''a envoyé(e) un nouveau questionnaire. Il est accessible dans le menu autonomie, tu es invité(e) à y répondre.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_REMINDER_TO_START',true),
  ('%NAME_CHILD% a validé son questionnaire d’auto-évaluation.',NULL,NULL,'PUSH','AUTONOMY','AUTONOMY_FINISHED',true);

INSERT INTO form_link (category,url,age,title) 
VALUES
  ('DEMARCHES','https://www.la-base.org/fiches/affiner/clo8df3e09m1w0buqq9hbg5oo',16,'Démarches - BASE'),
  ('ACTIVITES','https://www.la-base.org/fiches/affiner/clq2dvuu00xn90bw1cw5hzj9h',15,'Se divertir - BASE'),
  ('FINANCIER','https://www.la-base.org/fiches/affiner/clo8dg7ln9hur0bw3xlubaay6',17,'FINANCES - BASE'),
  ('DEMARCHES','https://www.la-base.org/fiches/thematique/clq2ezh0n24wl0bw15vuxqdho',12,'DEVENIR MAJEUR - BASE'),
  ('LANGUES','https://www.etsglobal.org/fr/fr',12,'ETS TOEIC'),
  ('ACTIVITES','https://www.experiencecotedazur.com/activites',15,'EXPERIENCE-COTE-DAZUR'),
  ('ACTIVITES','https://recreanice.fr/',15,'RECREANICE'),
  ('ACTIVITES','https://www.hitachiclimat.fr/actualites/50-activites-a-faire-chez-soi',15,'Hitachi Activitées'),
  ('LANGUES','https://fr.duolingo.com/',0,'Duolingo'),
  ('LANGUES','https://www.cned.fr/langues',0,'CNED'),
  ('LANGUES','https://www.busuu.com/fr/hp',0,'Bussu'),
  ('LANGUES','https://www.bpi.fr/notre-selection-de-sites-pour-se-former-aux-langues/',0,'BPI'),
  ('DEMARCHES','https://www.service-public.fr/P10015',15,'Service Publique'),
  ('DEMARCHES','https://www.demarches-simplifiees.fr/',15,'Demarches Simplifiées'),
  ('DEMARCHES','https://www.service-public.fr/particuliers/vosdroits/demarches-et-outils',15,'Service Publique - Conseils'),
  ('DEMARCHES','https://demarchesadministratives.fr/',15,'Demarche Administratives'),
  ('FINANCIER','https://fr.wikipedia.org/wiki/Finance',16,'Definition Finance'),
  ('FINANCIER','https://www.lafinancepourtous.com/',16,'Finance Pour Tous'),
  ('FINANCIER','https://www.economie.gouv.fr/',16,'Economie.gouv'),
  ('FINANCIER','https://www.impots.gouv.fr/accueil',16,'Impot Gouv'),
  ('LOGEMENT','https://www.la-base.org/fiches/affiner/clo8d9h299gfp0bw3d0idlv56',11,'Se Loger - BASE'),
  ('LOGEMENT','https://www.service-public.fr/particuliers/vosdroits/N20360',11,'Service Publique - Logement'),
  ('LOGEMENT','https://www.caf.fr/allocataires/aides-et-demarches/droits-et-prestations/logement/les-aides-personnelles-au-logement',11,'CAF - Aides Logement'),
  ('LOGEMENT','https://www.actionlogement.fr/',11,'Action Logement'),
  ('ACTIVITES','https://www.la-base.org/fiches/affiner/clq2ewnyu211i0bw1x1mdsyct',15,'Se déplacer - BASE');

