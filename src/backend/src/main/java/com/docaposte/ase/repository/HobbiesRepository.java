// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Hobbies;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HobbiesRepository extends JpaRepository<Hobbies, Long> {

    Hobbies findByChild(Child child);

    void deleteAllByChildChildId(Long childId);
}
