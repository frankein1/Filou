// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.entity.contacts.NeedType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface NeedTypeRepository extends JpaRepository<NeedType, Long> {
    NeedType getByNeedCode(String needCode);
}
