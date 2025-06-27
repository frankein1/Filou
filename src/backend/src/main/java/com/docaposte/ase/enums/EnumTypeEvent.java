// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EnumTypeEvent {

    EVENT("Événement"),
    PROCEDURE("Démarche"),
    PLACEMENT("Lieu de vie"),
    EDUCATION("Scolarité");

    private String typeEvent;

}
