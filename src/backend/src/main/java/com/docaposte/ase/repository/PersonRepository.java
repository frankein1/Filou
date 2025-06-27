// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Person;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long>{

    Person findByEmail(String email);

    List<Person> findByDepartmentId(Long depId);

}
