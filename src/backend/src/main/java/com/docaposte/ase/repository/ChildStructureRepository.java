// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildStructure;
import com.docaposte.ase.entity.Department;

public interface ChildStructureRepository extends JpaRepository<ChildStructure, Long> {

    ChildStructure findByChildIdAndStructureId(Long childId, Long structureId);

    List<ChildStructure> findByStructureId(Long structureId);

    List<ChildStructure> findByChildId(Long childId);

    List<ChildStructure> findAllBySourceDepartmentAndChildDepartment(boolean b, Department department);

    @Query("""
        SELECT c
        FROM ChildStructure cs
        JOIN Child c ON cs.childId = c.childId
        WHERE cs.structureId = :structureId""")
    List<Child> findChildrenByStructureId(@Param("structureId") Long structureId);

    void deleteAllByChildId(Long childId);

    void deleteAllBySourceDepartmentAndChildDepartment(boolean b, Department department);

    Optional<ChildStructure> findByChildDepartmentAndChildExternalIdAndStructureExternalId(Department department, String childExternalId,
            String actorExternalId);
}
