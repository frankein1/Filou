// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

public enum RightType {
    VISITATION("visitation", "Aucun droit de visite", "Un droit de visite est accordé","Non renseigné"),
    HOUSING("housing", "Aucun droit d’hébergement", "Un droit d’hébergement est accordé","Non renseigné"),
    OUTING("outing", "Aucun droit de sortie", "Un droit de sortie est accordé","Non renseigné");

    private final String code;
    private final String noRightMessage;
    private final String defaultRightMessage;
    private final String notProvided;

    RightType(String code, String noRightMessage, String defaultRightMessage, String notProvided) {
        this.code = code;
        this.noRightMessage = noRightMessage;
        this.defaultRightMessage = defaultRightMessage;
        this.notProvided = notProvided;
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

    public String getNotProvided() {
        return notProvided;
    }

}
