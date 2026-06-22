// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.User;

@Repository
public interface ChildRepository  extends JpaRepository<Child, Long>, JpaSpecificationExecutor<Child> {

    Child findByExternalIdAndPersonDepartment(String externalId, Department department);

    List<Child> findAllByPersonDepartment(Department department);

    Child findByChildId(Long childId);

    List<Child> findByNeedNextcloudUpdate(boolean needUpdate);

    List<Child> findByNeedNextcloudFolders(boolean needUpdate);

    Child findByUser(User user);

    @Query(value = """
            select distinct child.* from child, "user" u
            left join professional prof on u.id_user = prof.id_user
            left join child_professional cp on cp.id_professional=prof.id_professional
            left join family on u.id_user = family.id_user
            left join child_family cf on cf.id_family= family.id_family
            where u.id_user = :userId
            and (child.id_child = cp.id_child or
                 child.id_child = cf.id_child or
                 child.id_user = u.id_user)
            """, nativeQuery = true)
    Set<Child> getChildrenRelatedToUserId(@Param("userId") Long userId);

    List<Child> findByDepartmentId(Long id);

    Child findByPerson(Person person);

    List<Child> getByVaultTransferStatus(String status);

}
