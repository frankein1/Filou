// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.LifeHabits;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LifeHabitsRepository extends JpaRepository<LifeHabits, Long> {

    LifeHabits findByChildId(Long childId);

    void deleteAllByChildId(Long childId);
}
