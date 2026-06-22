// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.entity.contacts.ContactsNeedType;
import com.docaposte.ase.entity.contacts.NeedType;

public interface ContactsNeedTypeRepository extends JpaRepository<ContactsNeedType, Long> {
    List<ContactsNeedType> findByContact(Contact contact);

    ContactsNeedType findByContactAndNeedType(Contact contact, NeedType needType);
}
