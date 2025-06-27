// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.ProfilePermission;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProfilePermissionRepository extends JpaRepository<ProfilePermission, Long> {

    List<ProfilePermission> findAllByProfile(Profile profile);

    List<ProfilePermission> findAllByProfileAndDepartment(Profile profile, Department department);

    List<ProfilePermission> findAllByProfileAndDepartmentId(Profile adminProfil, Long departmentId);

    List<ProfilePermission> findAllByDepartment(Department department);

    @Modifying
    @Query("DELETE FROM ProfilePermission pp WHERE pp.department = :department")
    void deleteAllByDepartment(@Param("department") Department department);


}
