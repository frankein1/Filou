// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.ChildFamily;
import com.docaposte.ase.entity.Department;

public interface ChildFamilyRepository extends JpaRepository<ChildFamily, Long> {

    ChildFamily findByChildIdAndFamilyId(Long childId, Long familyId);

    List<ChildFamily> findByFamilyId(Long familyId);

    List<ChildFamily> findAllByChildId(Long childId);

    List<ChildFamily> findAllByFamilyIdAndParentalAuthority(Long familyId, Boolean parentalAuthority);

    List<ChildFamily> findAllByFamilyIdAndChildId(Long familyId, Long childID);

    void deleteAllByChildId(Long childId);

    void deleteByChildIdAndFamilyId(Long childId, Long familyId);

    void deleteAllBySourceDepartmentAndChildDepartment(boolean b, Department department);

    List<ChildFamily> findAllBySourceDepartmentAndChildDepartment(boolean sourceDepartment, Department department);

    List<ChildFamily> findAllByChildDepartment(Department department);

    Optional<ChildFamily> findByChildDepartmentAndChildExternalIdAndFamilyExternalId(Department department, String childExternalId,
            String actorExternalId);

    void deleteAllByFamilyId(Long familyId);
}
