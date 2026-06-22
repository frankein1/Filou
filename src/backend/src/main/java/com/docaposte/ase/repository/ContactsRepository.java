// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.contacts.Contact;

public interface ContactsRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByPersonId(Long ownerId);

    List<Contact> findByDepartmentAndPersonIdIsNull(Department department);

    Contact findByExternalIdAndDepartment(String externalId, Department department);

    void deleteAllByPersonId(Long id);
}
