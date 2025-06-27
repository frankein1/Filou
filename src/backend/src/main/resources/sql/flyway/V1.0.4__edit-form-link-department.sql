-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

-- Étape 1 : Ajouter la colonne sans contrainte NOT NULL
ALTER TABLE ase_backend.form_link
    ADD COLUMN id_department BIGINT;
-- Étape 2 : Vérifier que le département '00' existe (optionnel mais recommandé)
-- (à faire manuellement si besoin)
-- SELECT * FROM ase_backend.department WHERE code = '00';
-- Étape 3 : Mettre à jour toutes les lignes existantes avec l'ID du département '00'
UPDATE ase_backend.form_link
SET id_department = (
    SELECT id_department
    FROM ase_backend.department
    WHERE code = '00'
)
WHERE id_department IS NULL;

-- Étape 4 : Rendre la colonne NOT NULL
ALTER TABLE ase_backend.form_link
    ALTER COLUMN id_department SET NOT NULL;
-- Étape 5 : Ajouter la contrainte de clé étrangère
ALTER TABLE ase_backend.form_link
    ADD CONSTRAINT form_link_departement_id___fk
        FOREIGN KEY (id_department)
            REFERENCES ase_backend.department(id_department);

ALTER TABLE ase_backend.form_link
    ADD is_generic boolean;
UPDATE ase_backend.form_link
    SET is_generic=true;
ALTER TABLE ase_backend.form_link
    ALTER is_generic set not null;


ALTER TABLE ase_backend.permission_user_override
    ADD CONSTRAINT type_check CHECK (override_type in ('ALLOW', 'DENY'));