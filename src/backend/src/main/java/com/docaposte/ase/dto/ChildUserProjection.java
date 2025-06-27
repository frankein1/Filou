// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

public interface ChildUserProjection {

    Long getChildId();
    Long getUserId();
    Long getUserProfileId();
    String getUserProfileCode();
    String getNextcloudId();
    String getUserFirstName();
    String getUserFamilyName();
    String getUserProfileLabel();

}
