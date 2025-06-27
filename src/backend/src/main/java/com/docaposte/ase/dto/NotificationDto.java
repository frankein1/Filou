// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;

import com.docaposte.ase.enums.NotificationSubType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDto {

    private Long notificationId;
    private String message;
    private Boolean seen;
    private NotificationModelDto model;
    private Long childId;
    private Instant createdDate;
    private NotificationSubType subType;
    private Long answerFormId;
    private UserDto userRecipient;
    private UserDto userAuthor;
    private String subject;

}
