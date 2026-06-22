// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Categories;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Placement;
import com.docaposte.ase.entity.Professional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PlacementRepository extends JpaRepository<Placement, Long> {

    Placement findByChildAndCategoriesAndPlacementStartDate(Child child, Categories category, LocalDate placementStartDate);

    List<Placement> findAllByChild(Child child);

    List<Placement> findAllByChildAndPlacementStartDateGreaterThanEqual(Child child, LocalDate startDate);

    List<Placement> findAllByChildAndPlacementEndDateLessThanEqual(Child child, LocalDate endDate);

    List<Placement> findAllByChildAndPlacementStartDateGreaterThanEqualAndPlacementEndDateLessThanEqual(Child child, LocalDate startDate, LocalDate endDate);

    Placement findByIdPlacementAndDepartment(String idPlacement, Department department);

    List<Placement> findAllByDepartment(Department department);

    void deleteAllByChildChildId(Long childId);

    void deleteAllByProfessional(Professional pro);
}
