// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

public enum RightType {
    VISITATION("visitation", "Aucun droit de visite", "Un droit de visite est accordé"),
    HOUSING("housing", "Aucun droit d’hébergement", "Un droit d’hébergement est accordé"),
    OUTING("outing", "Aucun droit de sortie", "Un droit de sortie est accordé");

    private final String code;
    private final String noRightMessage;
    private final String defaultRightMessage;

    RightType(String code, String noRightMessage, String defaultRightMessage) {
        this.code = code;
        this.noRightMessage = noRightMessage;
        this.defaultRightMessage = defaultRightMessage;
    }

    public String getCode() {
        return code;
    }

    public String getNoRightMessage() {
        return noRightMessage;
    }

    public String getDefaultRightMessage() {
        return defaultRightMessage;
    }
}
