// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Health;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthRepository extends JpaRepository<Health, Long>
{
    Health findByhealthId(Long healthId);

    Health findByChild(Child child);

    void deleteAllByChildChildId(Long childId);
}
