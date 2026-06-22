// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.contacts.NeedType;

public interface NeedTypeRepository extends JpaRepository<NeedType, Long> {
    NeedType getByNeedCode(String needCode);
}
