// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Notification;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.NotificationChannel;
import com.docaposte.ase.enums.NotificationStatus;
import com.docaposte.ase.enums.NotificationSubType;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserRecipient(User user);

    int countByUserRecipientIdUserAndSeenFalseAndModelChannel(Long userId, NotificationChannel channel);

    List<Notification> findByUserRecipientIdUserAndModelChannelAndSeenFalse(Long userId, NotificationChannel channel);

    List<Notification> findAllByModelSubType(NotificationSubType subType);

    List<Notification> getByStatus(NotificationStatus status);

    void deleteByChild(Child child);

    void deleteByUserAuthor(User user);

    void deleteByAnswerFormId(Long id);

    void deleteAllByAnswerFormId(Long answerFormId);

    List<Notification> findByUserRecipientIdUserAndModelChannel(Long idUser, NotificationChannel push);

    @Query("""
            SELECT notif
            FROM Notification notif
            JOIN notif.userRecipient user
            JOIN user.person person
            JOIN person.department dep
            WHERE  dep.notificationEnabled =:notificationEnabled
                   AND notif.status =:status
            ORDER BY notif.createdDate
           """)
    List<Notification> getNotificationToSendByStatus(
            @Param("status") NotificationStatus status,
            @Param("notificationEnabled") Boolean notificationEnabled,
            Pageable pageable);
}
