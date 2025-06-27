// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.entity;

import com.docaposte.ase.dto.NotificationModelDto;
import com.docaposte.ase.enums.NotificationChannel;
import com.docaposte.ase.enums.NotificationSubType;
import com.docaposte.ase.enums.NotificationType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table
public class NotificationModel {

    @Id
    @Column(name = "id_notification_model")
    private Long notificationModelId;

    @Column(name = "message")
    private String message;

    @Column(name = "email_template_name")
    private String emailTemplateName;

    @Column(name = "email_subject")
    private String emailSubject;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    private NotificationSubType subType;

    private Boolean enabled;

    public NotificationModelDto toDto() {
        return NotificationModelDto.builder()
                .channel(channel)
                .emailTemplateName(emailTemplateName)
                .enabled(enabled)
                .message(message)
                .type(type)
                .typeLabel(type.getLabel())
                .subType(subType)
                .notificationModelId(notificationModelId)
                .build();
    }
}
