// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Structure;


@Repository
public interface StructureRepository extends JpaRepository<Structure, Long> {


    Structure findByExternalIdAndDepartment(String id, Department department);

    Optional<Structure> findById(Long id);

}
