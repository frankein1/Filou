// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.NotificationDto;
import com.docaposte.ase.entity.Notification;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/notifications", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDto>> getNotificationsByUser(@PathVariable Long userId) {
        User user = new User();
        user.setIdUser(userId);
        List<NotificationDto> notifications = notificationService.getNotificationsByUser(user);
        return ResponseEntity.ok(notifications);
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @GetMapping("/{id}")
    public ResponseEntity<Notification> getNotificationById(@PathVariable Long id) {
        Optional<Notification> notification = notificationService.getNotificationById(id);
        return notification.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @PutMapping("/{id}/seen")
    public ResponseEntity<Void> markAsSeen(@PathVariable Long id) {
        notificationService.markAsSeen(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @PutMapping("/{userId}/mark-all-seen")
    public ResponseEntity<Void> markAllNotificationsAsSeen(@PathVariable Long userId) {
        notificationService.markAllAsSeen(userId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<Integer> getUnreadNotificationCount(@PathVariable Long userId) {
        int unreadCount = notificationService.countUnreadNotificationsByUser(userId);
        return ResponseEntity.ok(unreadCount);
    }
}

