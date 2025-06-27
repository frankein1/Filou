// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import com.docaposte.ase.entity.forms.Form;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.forms.ThematicSheet;

public interface ThematicSheetRepository  extends JpaRepository<ThematicSheet, Long> {
    ThematicSheet findByTitle(String title);
    ThematicSheet findById(int id);
    List<ThematicSheet> findAllByDepartmentId(Long departmentId);

    List<ThematicSheet> getByDepartmentId(Long departmentId);

    void deleteAllByDepartmentId(Long departmentId);
}