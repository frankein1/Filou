// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Family;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.User;

@Repository
public interface FamilyRepository extends JpaRepository<Family, Long> {

    Family findByExternalId(String familyId);

    List<Family> findAllByExternalId(String familyId);

    Family findByFamilyId(Long familyId);

    Family findByUser(User user);

    List<Family> findByNeedNextcloudUpdate(boolean needUpdate);

    List<Family> findByDepartmentId(Long id);

    Family findByPerson(Person person);

    Family findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(String externalId, Department department);

    List<Family> findAllByExternalIdIsNotNullAndPersonDepartment(Department department);
}