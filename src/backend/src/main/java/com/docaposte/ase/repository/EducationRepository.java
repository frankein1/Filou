// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Education;

public interface EducationRepository extends JpaRepository<Education, Long> {

    Education findByChild(Child child);

    List<Education> findAllByChild(Child child);

    void deleteAllByChildChildId(Long childId);

}
