// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;
import java.util.Optional;

import com.docaposte.ase.dto.ProfileDto;
import org.springframework.data.jpa.repository.JpaRepository;

import com.docaposte.ase.entity.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    Profile findByProfileIdExt(long id);

    Profile findByProfileCode(String profileCode);

    Profile findByProfileCsvColumnIsNotNullAndProfileCsvColumn(String profileCsvColumn);

    List<Profile> findAllByOrderBySortOrderAsc();

    List<Profile> findAllByProfileCodeIn(List<String> name);
}
