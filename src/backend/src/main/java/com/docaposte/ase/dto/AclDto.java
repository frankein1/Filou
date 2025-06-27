// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.EnumNextcloudAcl;
import com.docaposte.ase.enums.EnumNextcloudAclType;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AclDto {

    String groupOrUser;
    EnumNextcloudAclType type;
    EnumNextcloudAcl permission;
}
