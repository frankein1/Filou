// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.NotificationChannel;
import com.docaposte.ase.enums.NotificationSubType;
import com.docaposte.ase.enums.NotificationType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NotificationModelDto {

    private Long notificationModelId;

    private String message;

    private String emailTemplateName;

    private String emailSubject;

    private NotificationChannel channel;

    private NotificationType type;

    private String typeLabel;

    private NotificationSubType subType;

    private Boolean enabled;

}
