// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.NotificationModel;
import com.docaposte.ase.enums.NotificationChannel;
import com.docaposte.ase.enums.NotificationSubType;

import java.util.List;

@Repository
public interface NotificationModelRepository extends JpaRepository<NotificationModel, Long> {

    List<NotificationModel> findBySubType(NotificationSubType subType);

    NotificationModel findBySubTypeAndChannel(NotificationSubType subType, NotificationChannel channel);

}
