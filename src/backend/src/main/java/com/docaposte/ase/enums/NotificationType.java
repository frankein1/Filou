// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationType {

    AGENDA("Agenda"),
    AUTONOMY("Autonomie"),
    ACCOUNT("Mon compte"),
    VAULT("Coffre-Fort");

    private String label;
}

