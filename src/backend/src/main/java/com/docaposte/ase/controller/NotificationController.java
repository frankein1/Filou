// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.NotificationDto;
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
    @GetMapping("/user")
    public ResponseEntity<List<NotificationDto>> getNotificationsByUser() {
        List<NotificationDto> notifications = notificationService.getNotificationsByUser(SecurityContext.getUser());
        return ResponseEntity.ok(notifications);
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @PutMapping("/{id}/seen")
    public ResponseEntity<Void> markAsSeen(@PathVariable Long id) {
        notificationService.markAsSeen(id, SecurityContext.getUser());
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @PutMapping("/mark-all-seen")
    public ResponseEntity<Void> markAllNotificationsAsSeen() {
        notificationService.markAllAsSeen(SecurityContext.getUser());
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyAuthority('NOTIFICATION_VIEW')")
    @GetMapping("/user/unread/count")
    public ResponseEntity<Integer> getUnreadNotificationCount() {
        int unreadCount = notificationService.countUnreadNotificationsByUser(SecurityContext.getUser());
        return ResponseEntity.ok(unreadCount);
    }
}

