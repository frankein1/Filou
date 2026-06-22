// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Optional;

import com.docaposte.ase.dto.StructureDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Structure;


@Repository
public interface StructureRepository extends JpaRepository<Structure, Long> {


    Structure findByExternalIdAndDepartment(String id, Department department);

    Optional<Structure> findById(Long id);

    @Query("""
        SELECT  s  FROM Structure s
                JOIN  ProfessionalStructure ps ON ps.structureId = s.id
                JOIN Professional p ON ps.professionalId = p.id
                JOIN User u ON u = p.user
                WHERE u.idUser = :userId
                """)
    List<Structure> getByUserId(@Param("userId") Long userId);

    List<Structure> getByParentStructureId(Long id);

    List<Structure> findByDepartment(Department dep);
}
