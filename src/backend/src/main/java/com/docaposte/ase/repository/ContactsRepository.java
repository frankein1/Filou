// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.docaposte.ase.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.contacts.Contact;

public interface ContactsRepository extends JpaRepository<Contact, Long> {
    Collection<Contact> findByOwnerId(Long ownerId);

    List<Contact> findByDepartmentAndOwnerIdIsNull(Department department);

    Contact findByExternalIdAndDepartment(String externalId, Department department);
}
