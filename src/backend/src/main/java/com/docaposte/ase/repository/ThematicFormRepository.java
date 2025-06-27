// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.forms.ThematicForm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThematicFormRepository extends JpaRepository<ThematicForm, Long> {

    List<ThematicForm> getThematicFormsByFormId(Long formId);

    List<ThematicForm> findByFormId(Long formId);

    void deleteAllByFormId(Long id);
}
