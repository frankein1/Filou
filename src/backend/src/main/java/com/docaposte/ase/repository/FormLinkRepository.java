// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.forms.FormLink;
import com.docaposte.ase.entity.forms.FormLinkCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FormLinkRepository extends JpaRepository<FormLink, Long> {

    @Query("SELECT DISTINCT t.category FROM FormLink t WHERE t.department.id = :departmentId AND t.generic = :isGeneric")
    List<FormLinkCategory> getCategoriesForSpecificDepartment(@Param("departmentId") Long departmentId, @Param("isGeneric") boolean isGeneric);

    FormLink getFormLinkById(Long id);

    List<FormLink> getFormLinkByAgeLessThanEqualAndDepartmentAndGeneric(int ageIsLessThan, Department department, boolean generic);
}
