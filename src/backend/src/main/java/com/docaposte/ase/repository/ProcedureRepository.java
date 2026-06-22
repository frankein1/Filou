// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProcedureRepository extends JpaRepository<Procedure, Long> {

    List<Procedure> findAllByChild(Child child);

    Optional<Procedure> findByProcedureId(Long procedureId);

    List<Procedure> findAllByChildAndStartDateGreaterThanEqual(Child child, LocalDate startDate);

    List<Procedure> findAllByChildAndEndDateLessThanEqual(Child child, LocalDate endDate);

    List<Procedure> findAllByChildAndStartDateGreaterThanEqualAndEndDateLessThanEqual(Child child,LocalDate startDate ,LocalDate endDate);

    void delete(Procedure procedure);

    void deleteByChild(Child child);
}
