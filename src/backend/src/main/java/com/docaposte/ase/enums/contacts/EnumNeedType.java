// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums.contacts;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public enum EnumNeedType {
    REF_ASE(List.of("NEED_ID_CARD", "NEED_TRANSPORT_CARD")),
    SCHOOL_PRONOTE(List.of("NEED_PRONOTE", "NEED_TRANSCRIPTS")),
    CPE(List.of("NEED_SCHOOL_ATTESTATION")),
    MAIN_DOCTOR(List.of("NEED_DOCTOR_APPOINTMENT"));


    private List<String> needCodes;

    public List<String> getNeedCodes() {
        return needCodes;
    }
}
