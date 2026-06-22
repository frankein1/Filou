// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.DocumentCategory;

@Repository
public interface DocumentCategoryRepository extends JpaRepository<DocumentCategory, Long> {

    @Query(value = "SELECT category_label FROM document_category where visible is true "
            + " GROUP BY category_label ORDER BY MIN(id)", nativeQuery = true)
    List<String> listVisibleCategories();

    DocumentCategory getFirstByCategoryLabel(String category);

    List<DocumentCategory> findBySendToVaultIsTrue();
}
