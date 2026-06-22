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
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.Department;

public interface ChildProfessionalRepository extends JpaRepository<ChildProfessional, Long> {

    ChildProfessional findByChildIdAndProfessionalId(Long childId, Long professionalId);

    void deleteByProfessionalId(Long professionalId);

    void deleteByProfessionalIdAndSourceDepartment(Long professionalId, boolean sourceDepartment);

    List<ChildProfessional> findByProfessionalIdAndSourceDepartment(Long professionalId, boolean sourceDepartment);

    List<ChildProfessional> findByProfessionalId(Long professionalId);

    List<ChildProfessional> findByChildId(Long childId);

    ChildProfessional findByProfessionalIdAndChildId(Long proId, Long childId);

    List<ChildProfessional> findAllByChildId(Long childId);

    @Query("""
        SELECT c
        FROM ChildProfessional cp
        JOIN Child c ON cp.childId = c.childId
        WHERE cp.professionalId = :professionalId""")
    List<Child> findChildrenByProfessionalId(@Param("professionalId") Long professionalId);

    @Query("""
        SELECT cp
        FROM ChildProfessional cp
        JOIN Child c ON cp.childId = c.childId
        JOIN ChildStructure cs ON cs.childId = c.childId
        WHERE cp.professionalId = :professionalId
                and cs.structureId = :structureId
                """)
    List<ChildProfessional> findChildrenByProfessionalAndStructure(@Param("professionalId") Long professionalId,
                                                       @Param("structureId") Long structureId);

    void deleteAllByProfessionalId(Long proId);

    void deleteAllByChildId(Long childId);

    void deleteAllBySourceDepartmentAndChildDepartment(boolean b, Department department);

    List<ChildProfessional> findAllBySourceDepartmentAndChildDepartment(boolean sourceDepartment,
            Department department);

    List<ChildProfessional> findAllByChildDepartment(Department department);

    Optional<ChildProfessional> findByChildDepartmentAndChildExternalIdAndProfessionalExternalId(Department department,
            String childExternalId, String actorExternalId);

    @Query("""
            SELECT cp
            FROM ChildProfessional cp
            JOIN ProfessionalStructure ps on ps.professionalId=cp.professionalId
            WHERE
                ps.structureId = :structureId
                AND cp.childId = :childId
            """)
    List<ChildProfessional> findAllByChildAndStructure(@Param("childId") Long childId, @Param("structureId") Long structureId);

}
