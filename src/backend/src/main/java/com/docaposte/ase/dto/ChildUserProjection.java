// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.enums.EnumProfileType;

public interface ChildUserProjection {

    Long getChildId();
    Long getUserId();
    Long getUserProfileId();
    String getUserProfileCode();
    String getNextcloudId();
    String getUserFirstName();
    String getUserFamilyName();
    String getUserProfileLabel();
    EnumProfileType getUserProfileType();

}
