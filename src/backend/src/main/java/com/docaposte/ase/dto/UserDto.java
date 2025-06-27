// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.time.Instant;
import java.util.List;

import com.docaposte.ase.enums.UserStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {

    private Long idUser;
    private String keycloakId;
    private String nextcloudId;
    private Long childId;
    private String nextcloudToken;
    private Long nextcloudTokenExpiresAt;
    private List<String> permissions;
    private List<String> permissionsGroups;
    private ProfileDto profile;
    private Boolean initNextcloudDone;
    private String actorType;
    private String structureType;
    private String structureName;
    private Long structureId;
    private ChildDto child;
    private PersonDto person;
    private Long permissionDepartementId;
    private boolean isFormToAnswer;
    private String departmentCode;
    private Instant dateFirstConnection;
    private Instant cguValidationDate;
    private UserStatus status;
    private DepartmentDto department;
}