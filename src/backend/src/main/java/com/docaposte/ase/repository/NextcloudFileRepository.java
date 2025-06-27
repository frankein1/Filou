// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.NextcloudFile;

@Repository
public interface NextcloudFileRepository extends JpaRepository<NextcloudFile, String> {

    NextcloudFile findByFileId(String id);

    List<NextcloudFile> findByFileIdIn(Set<String> set);

}
