// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.forms.QuestionsGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionsGroupRepository extends JpaRepository<QuestionsGroup, Long> {
}
