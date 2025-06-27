-- SPDX-FileCopyrightText: 2025 La Manufacture
-- SPDX-FileContributor: La Manufacture
--
-- SPDX-License-Identifier: AGPL-3.0-only

alter table ase_backend.thematic_form
drop column score;

alter table ase_backend.answer_form
drop column user_score;

alter table ase_backend.answer_form
drop column max_score;