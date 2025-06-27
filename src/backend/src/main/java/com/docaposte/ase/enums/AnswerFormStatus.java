// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AnswerFormStatus {
    NOT_STARTED("Non commencé"),
    STARTED("En cours"),
    FINISHED("Finalisé"),
    NONE("Pas_de_questionnaire");

    private String status;
}
