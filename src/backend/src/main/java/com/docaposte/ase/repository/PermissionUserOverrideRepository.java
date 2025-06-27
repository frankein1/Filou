// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.PermissionUserOverride;
import com.docaposte.ase.entity.User;

@Repository
public interface PermissionUserOverrideRepository extends JpaRepository<PermissionUserOverride, Long> {

    void deleteAllByChildChildId(Long childId);

    void deleteAllByUser(User user);

    PermissionUserOverride findByUserAndPermission(User user, Permission permission);

}
