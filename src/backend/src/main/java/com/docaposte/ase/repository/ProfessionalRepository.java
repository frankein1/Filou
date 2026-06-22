// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.User;

@Repository
public interface ProfessionalRepository extends JpaRepository<Professional, Long> {

    Professional findByPersonEmail(String email);

    Professional findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(String id, Department department);

    List<Professional> findAllByExternalIdIsNotNullAndPersonDepartment(Department department);

    Optional<Professional> findByPersonEmailAndPersonDepartment(String email,  Department department);

    Professional findByUser(User user);

    Optional<Professional> findById(Long id);

    List<Professional> findByNeedNextcloudUpdate(boolean needUpdate);

    List<Professional> findAllByDepartmentId(Long id);

    Professional findByPerson(Person person);

    List<Professional> id(Long id);

    Professional findByUserIdUser(Long idUser);

    List<Professional> findAllByDepartment(Department department);
}
