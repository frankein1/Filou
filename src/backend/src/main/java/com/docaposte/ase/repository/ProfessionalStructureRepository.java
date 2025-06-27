// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.entity.ProfessionalStructure;


public interface ProfessionalStructureRepository extends JpaRepository<ProfessionalStructure, Long> {

    ProfessionalStructure findByStructureIdAndProfessionalId(Long structureId, Long professionalId);

    boolean existsByProfessionalIdAndStructureId(Long professionalId, Long structureId);

    ProfessionalStructure findByProfessionalId(Long professionalId);

    @Query("""
        SELECT new com.docaposte.ase.dto.ProfessionalStructureDTO(
                    p.id, person.firstName, person.lastName, person.email,
                    s.id, s.structureName, s.typeStructure,p.groupeVie,person.city,
                    ps.startDate, ps.endDate, p.user.idUser, ps.manageRight , p.sourceDepartment
                )
                FROM ProfessionalStructure ps
                JOIN Professional p ON ps.professionalId = p.id
                JOIN p.person person
                JOIN Structure s ON ps.structureId = s.id
                WHERE (:idStructure IS NULL OR ps.structureId = :idStructure)
                AND (:searchValue IS NULL OR\s
                    LOWER(CAST(person.firstName AS string)) LIKE LOWER(CONCAT('%', CAST(:searchValue AS string), '%'))
                    OR LOWER(CAST(person.lastName AS string)) LIKE LOWER(CONCAT('%', CAST(:searchValue AS string), '%')))""")
    Page<ProfessionalStructureDTO> findByTypeStructure(@Param("searchValue") String searchValue, @Param("idStructure") Long idStructure, Pageable pageable);

    void deleteAllByProfessionalIdAndStructureId(Long proId, Long structureId);

    void deleteAllByprofessionalId(Long id);

    List<ProfessionalStructure> findAllByStructureId(Long id);
}
