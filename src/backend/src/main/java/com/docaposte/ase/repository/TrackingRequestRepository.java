// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.TrackingRequest;

@Repository
public interface TrackingRequestRepository extends JpaRepository<TrackingRequest, Long> {

    void deleteAllByUserId(Long idUser);

}
