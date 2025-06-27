// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

public interface ProfilePermissionLevelDto {

    Long getProfileId();
    String getPermissionGroupCode();
    Integer getPermissionMaxLevel();

}
